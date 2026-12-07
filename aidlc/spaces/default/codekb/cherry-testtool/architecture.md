# Architecture

## Architecture Analysis

### System Overview

単一の Gradle マルチプロジェクト(`:lib`, `:demo`, `:client:webconsole`, `:client:cli`)と、npm 管理の SPA(`client/webconsole/frontend`)・E2E(`e2e`)で構成される。中核は `lib` で、Spring Boot 自動構成(`TesttoolAutoConfiguration`)として対象アプリに組み込まれ、`/testtool/**` の REST API とスタブ解決機構を提供する。`webconsole` と `cli` は lib に直接依存せず、HTTP で `/testtool/**` を呼ぶクライアントである。

### Architectural Style

- **組込みライブラリ + 外部クライアント型**。lib は対象アプリのプロセス内で動き、クライアント(webconsole、cli)は別プロセスとして HTTP で操作する。
- webconsole は **BFF/リバースプロキシ**(Spring Cloud Gateway Server MVC の `RouterFunction`)として SPA を配信し、`/testtool/**` を `backend.uri` へ転送する。前段に Spring Security の `SecurityFilterChain`(任意の Basic 認証)がある。
- cli は **Spring Boot 非Webアプリ + Picocli**。`CliApplication`(`CommandLineRunner` / `ExitCodeGenerator`)→ `RootCommand` → サブコマンド → サービス → 宣言的 HTTP クライアント(`@HttpExchange`)の層構成。
- 各モジュール内はレイヤ構成(controller/command → service → resolver/repository/client)。DB は持たず、スタブ設定は `StubRepository` のメモリ上(`HashMap`)にのみ保持する。

### Component Relationships

```mermaid
flowchart LR
    Browser["ブラウザ (React SPA)"] -->|"HTTP /testtool/**"| Sec["client/webconsole<br/>WebSecurityConfig"]
    Sec --> WC["GatewayRouteConfig"]
    Sec --> Spa["WebConfig + SpaFallbackResourceResolver"]
    WC -->|"プロキシ + APIキー付与"| Demo["demo (対象アプリ)"]
    CLI["client/cli<br/>Command → Service → TesttoolApiClient"] -->|"HTTP POST /testtool/**"| Demo
    subgraph DemoProc["demo プロセス"]
        Demo --> Lib["lib<br/>TesttoolController"]
        Lib --> Inv["InvokerService"]
        Lib --> Repo["StubRepository"]
        Inv --> Ref["ReflectionResolver"]
        Inv --> Script["ScriptProcessor (GraalVM JS)"]
        Aspect["StubAspect (demo)"] --> Resolver["StubResolver"]
        Resolver --> Repo
        Resolver --> Script
        Aspect -.->|"横取り"| Svc["SampleService"]
    end
```

テキスト代替: ブラウザの要求はまず webconsole の `WebSecurityConfig`(認証ユーザー設定時のみ Basic 認証)を通り、`/testtool/**` は `GatewayRouteConfig` が demo へプロキシし(API キー設定時は自動付与)、それ以外は `WebConfig` + `SpaFallbackResourceResolver` が SPA を返す。cli はコマンド → サービス → `TesttoolApiClient` の順で demo の `/testtool/**` を直接呼ぶ。demo プロセス内では lib の `TesttoolController` が `InvokerService`(→ `ReflectionResolver`、`ScriptProcessor`)と `StubRepository` を使う。demo の `StubAspect` は `SampleService` の呼出しを横取りし、`StubResolver`(→ `StubRepository`、`ScriptProcessor`)でスタブ実行に切り替える。

### Data Flow

- **入力**: パラメータ(`@RequestParam`。cli はクエリパラメータ、SPA はフォーム)でクラス名・メソッド名・`methodIndex`・スクリプト・エンジンを受け取る。
- **変換**: スクリプトは `ScriptProcessor` が GraalVM JS で評価し(Bindings に `appctx`, `args`, `arg0..` を設定)、`InvokerService` が Spring `ConversionService` でメソッド引数型へ変換する。
- **出力**: 戻り値・例外情報は Jackson 3 の YAML(`YAMLFactory`)で文字列化して返す。スタブ取得は `[script, engine, 評価結果]` の JSON 配列。
- **cli の集計**: ファイルごとの結果を `FileProcessingResult` にし、`BatchResult#failureCount()` から各コマンドが終了コードを決め、`CliApplication` が `ExitCodeGenerator` として返す。
- **状態**: スタブ設定はプロセス内メモリのみ。再起動で消える(demo は任意で起動時に `stub-samples/` から再ロード)。

### Key Design Decisions

- lib は `@AutoConfiguration` + `META-INF/spring/...AutoConfiguration.imports` で組み込み、Web 部品は `@ConditionalOnWebApplication(SERVLET)` と `cherry.testtool.web.enabled`(既定 true)で切替える。
- スタブの横取りポイント(アスペクトのポイントカット)は利用側アプリが定義する(demo `aspect/StubAspect`)。lib は `StubResolver#getStubInvocation(ProceedingJoinPoint | MethodInvocation | Method)` を提供するのみ。
- API キーは `ApiKeyFilter` で `MessageDigest.isEqual` による定数時間比較。webconsole のパスワード照合も同様(`PlainTextPasswordEncoder`、`{bcrypt}` 付きは `DelegatingPasswordEncoder` が BCrypt 照合)。
- テストツールの性質上、呼出し先の例外も握りつぶさず結果 YAML に含めて HTTP 200 で返す(`InvokerService` に明記された意図的仕様)。
- cli の `TesttoolApiClient` は接続先 URL を引数に取る prototype Bean(`ApiClientConfig`)で、`ApiClientFactory` が `ApplicationContext#getBean(Class, args)` で取得する。テストでは `ApiClientFactory` をモックし、`MockRestServiceServer` に結び付けた実体を返す構成を取っている。

### Improvement Opportunities

- `StubRepository` が非スレッドセーフな `HashMap`。並行アクセスを考慮するなら `ConcurrentHashMap` 等が候補。
- `TesttoolController` が HTTP メソッド未限定かつ失敗も 200。クライアント側(cli の終了コード)で失敗を判別できない。
- `StubConfigLoader` と cli `ScriptFileScanner` でファイル名規約違反の扱いが異なる(例外中断 vs -1 で継続)。
- cli `InvokeService` と `StubConfigService` の走査・1件処理が重複している(共通化の余地)。
- 結合点(APIキーのヘッダ名変更、オーバーロード順序)が複数モジュールにまたがり、単体テストでは整合が保証されない。

## Interaction Diagrams

### 1. Webコンソールからのメソッド呼出し

```mermaid
sequenceDiagram
    participant U as ブラウザ(InvokerPage)
    participant S as webconsole WebSecurityConfig
    participant W as webconsole GatewayRouteConfig
    participant C as lib TesttoolController
    participant I as InvokerService
    participant R as ReflectionResolver
    participant P as ScriptProcessor
    participant B as 対象Bean
    U->>S: POST /testtool/invoker/invoke
    S->>W: 認証通過(認証ユーザー未設定なら素通し)
    W->>C: プロキシ転送(APIキー付与)
    C->>I: invoke(beanName, className, methodName, methodIndex, script, engine)
    I->>R: resolveMethod(class, methodName)
    R-->>I: オーバーロード一覧(並び順固定)
    I->>P: eval(script, engine)
    P-->>I: 引数リスト
    I->>B: Method.invoke(変換済み引数)
    B-->>I: 戻り値 / 例外
    I-->>C: YAML文字列(例外時は type/message/stackTrace/cause)
    C-->>W: 200 text
    W-->>U: 200 + セキュリティヘッダ(Vary は重複排除)
```

テキスト代替: SPA が webconsole へ POST し、認証(設定時のみ)を通った要求を webconsole が demo の lib へ転送する。`TesttoolController` → `InvokerService` がメソッドを解決し、スクリプトを評価して引数を作り、Bean のメソッドを呼ぶ。結果または例外情報を YAML で返し、webconsole がセキュリティヘッダを付けて SPA へ返す。

### 2. CLIによるスタブ一括登録と終了コード、スタブの適用

```mermaid
sequenceDiagram
    participant M as CliApplication
    participant CMD as StubConfigRegisterCommand
    participant SVC as StubConfigService
    participant SC as ScriptFileScanner
    participant API as lib TesttoolController
    participant REP as StubRepository
    M->>CMD: CommandLine.execute(args)
    CMD->>SVC: registerAll(baseUrl, dirs, basicAuth, effectiveHeaders)
    SVC->>SVC: ディレクトリ存在確認(無ければ IllegalArgumentException)
    SVC->>SC: scan(dir)
    SC-->>SVC: ScriptFileEntry一覧(パス順)
    loop 各ファイル
        alt methodIndex が -1
            SVC->>SVC: API を呼ばず失敗として記録
        else
            SVC->>API: POST /testtool/stubconfig/put
            API->>REP: put(method, StubConfig)
            API-->>SVC: "true" / "false" / 例外メッセージ(いずれも200)
        end
    end
    SVC-->>CMD: BatchResult
    CMD-->>M: failureCount==0 なら 0、それ以外は 1
    M-->>M: ExitCodeGenerator として終了コードを返す
```

テキスト代替: `CliApplication` が Picocli を実行し、`StubConfigRegisterCommand` が `StubConfigService#registerAll` を呼ぶ。サービスはディレクトリの存在を確認してから走査し、ファイルごとに `/testtool/stubconfig/put` を呼ぶ(インデックス不正のファイルは呼ばずに失敗)。HTTP エラーや接続エラーは失敗、200 は応答本文に関係なく成功として数える。`BatchResult` の失敗件数が0なら終了コード0、それ以外は1。以後、対象メソッドの呼出しは demo の `StubAspect` が横取りし、`StubResolver` がスタブ登録があればスクリプト評価値を返す。

### 3. 起動時スタブ自動ロード(demo)

```mermaid
flowchart TD
    A["demo起動 (demo.stub-loader.enabled=true)"] --> B["StubAutoLoadRunner.run"]
    B --> C["StubConfigLoader.load(directory, ext)"]
    C --> D{"各 *.js ファイル"}
    D --> E["親ディレクトリ名=クラス名, ファイル名=メソッド名.インデックス"]
    E --> F{"クラス解決できる?"}
    F -- "はい" --> G["StubRepository.put(method, StubConfig)"]
    F -- "いいえ" --> H["WARNログを出してスキップ"]
```

テキスト代替: demo の起動時に `StubAutoLoadRunner` が `StubConfigLoader.load` を呼ぶ。ファイルごとにディレクトリ名とファイル名から対象メソッドを特定し、解決できれば `StubRepository` に登録、クラスが見つからなければ警告ログを出してスキップする(数値でないインデックスは `NumberFormatException` で全体が止まる。`StubConfigLoaderTest` で固定済み)。

### 4. webconsole の要求振り分け

```mermaid
flowchart TD
    A["HTTP 要求"] --> B{"auth.users が1件以上?"}
    B -- "はい" --> C{"Basic 認証 OK?"}
    C -- "いいえ" --> D["401(backend へは転送しない)"]
    C -- "はい" --> E{"パスが /testtool/** ?"}
    B -- "いいえ" --> E
    E -- "はい" --> F["GatewayRouteConfig: backend.uri へ転送、APIキー付与(設定時)、セキュリティヘッダ付与"]
    E -- "いいえ" --> G{"static/ にリソースがある?"}
    G -- "はい" --> H["そのリソースを返す"]
    G -- "いいえ" --> I["index.html を返す(SPA フォールバック)"]
```

テキスト代替: 認証ユーザーが設定されていれば Basic 認証を求め、失敗は401で backend へ転送しない。`/testtool/**` は `GatewayRouteConfig` が backend へ転送してヘッダを付与する。それ以外は `static/` のリソースを返し、無ければ `index.html` を返す。backend が停止しているときの応答は定義されていない(PCL の要確認事項)。
