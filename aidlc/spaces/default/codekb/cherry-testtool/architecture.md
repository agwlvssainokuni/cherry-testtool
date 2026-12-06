# Architecture

## Architecture Analysis

### System Overview

単一の Gradle マルチプロジェクト(`:lib`, `:demo`, `:client:webconsole`, `:client:cli`)と、npm 管理の SPA(`client/webconsole/frontend`)・E2E(`e2e`)で構成される。中核は `lib` で、Spring Boot 自動構成(`TesttoolAutoConfiguration`)として対象アプリに組み込まれ、`/testtool/**` の REST API とスタブ解決機構を提供する。`webconsole` と `cli` は lib に直接依存せず、HTTP で `/testtool/**` を呼ぶクライアントである。

### Architectural Style

- **組込みライブラリ + 外部クライアント型**。lib は対象アプリのプロセス内で動き、クライアント(webconsole、cli)は別プロセスとして HTTP で操作する。
- webconsole は **BFF/リバースプロキシ**(Spring Cloud Gateway Server MVC の `RouterFunction`)として SPA を配信し、`/testtool/**` を `backend.uri` へ転送する。
- 各モジュール内はレイヤ構成(controller → service → resolver/repository)。DB は持たず、スタブ設定は `StubRepository` のメモリ上(`HashMap`)にのみ保持する。

### Component Relationships

```mermaid
flowchart LR
    Browser["ブラウザ (React SPA)"] -->|"HTTP /testtool/**"| WC["client/webconsole<br/>GatewayRouteConfig"]
    WC -->|"プロキシ + APIキー付与"| Demo["demo (対象アプリ)"]
    CLI["client/cli<br/>TesttoolApiClient"] -->|"HTTP POST /testtool/**"| Demo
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

テキスト代替: ブラウザの SPA は webconsole の `/testtool/**` を呼び、webconsole はそれを demo へプロキシする(API キー設定時は自動付与)。cli は demo の `/testtool/**` を直接呼ぶ。demo プロセス内では lib の `TesttoolController` が `InvokerService`(→ `ReflectionResolver`、`ScriptProcessor`)と `StubRepository` を使う。demo の `StubAspect` は `SampleService` の呼出しを横取りし、`StubResolver`(→ `StubRepository`、`ScriptProcessor`)でスタブ実行に切り替える。

### Data Flow

- **入力**: フォームパラメータ(`application/x-www-form-urlencoded`)でクラス名・メソッド名・`methodIndex`・スクリプト・エンジンを受け取る。
- **変換**: スクリプトは `ScriptProcessor` が GraalVM JS で評価し(Bindings に `appctx`, `args`, `arg0..` を設定)、`InvokerService` が Spring `ConversionService` でメソッド引数型へ変換する。
- **出力**: 戻り値・例外情報は Jackson 3 の YAML(`YAMLFactory`)で文字列化して返す。スタブ取得は `[script, engine, 評価結果]` の JSON 配列。
- **状態**: スタブ設定はプロセス内メモリのみ。再起動で消える(demo は任意で起動時に `stub-samples/` から再ロード)。

### Key Design Decisions

- lib は `@AutoConfiguration` + `META-INF/spring/...AutoConfiguration.imports` で組み込み、Web 部品は `@ConditionalOnWebApplication(SERVLET)` と `cherry.testtool.web.enabled`(既定 true)で切替える。
- スタブの横取りポイント(アスペクトのポイントカット)は利用側アプリが定義する(demo `aspect/StubAspect`)。lib は `StubResolver#getStubInvocation(ProceedingJoinPoint | MethodInvocation | Method)` を提供するのみ。
- API キーは `ApiKeyFilter` で `MessageDigest.isEqual` による定数時間比較。webconsole のパスワード照合も同様(`PlainTextPasswordEncoder`)。
- テストツールの性質上、呼出し先の例外も握りつぶさず結果 YAML に含めて HTTP 200 で返す(`InvokerService` に明記された意図的仕様)。

### Improvement Opportunities

- `StubRepository` が非スレッドセーフな `HashMap`。並行アクセスを考慮するなら `ConcurrentHashMap` 等が候補。
- `TesttoolController` が HTTP メソッド未限定かつ失敗も 200。クライアント側(cli の終了コード)で失敗を判別できない。
- `StubConfigLoader` と cli `ScriptFileScanner` でファイル名規約違反の扱いが異なる(例外中断 vs -1 で継続)。
- 結合点(APIキーのヘッダ名変更、オーバーロード順序)が複数モジュールにまたがり、単体テストでは整合が保証されない。

## Interaction Diagrams

### 1. Webコンソールからのメソッド呼出し

```mermaid
sequenceDiagram
    participant U as ブラウザ(InvokerPage)
    participant W as webconsole(GatewayRouteConfig)
    participant C as lib TesttoolController
    participant I as InvokerService
    participant R as ReflectionResolver
    participant S as ScriptProcessor
    participant B as 対象Bean
    U->>W: POST /testtool/invoker/invoke
    W->>C: プロキシ転送(APIキー付与)
    C->>I: invoke(beanName, className, methodName, methodIndex, script, engine)
    I->>R: resolveMethod(class, methodName)
    R-->>I: オーバーロード一覧(並び順固定)
    I->>S: eval(script, engine)
    S-->>I: 引数リスト
    I->>B: Method.invoke(変換済み引数)
    B-->>I: 戻り値 / 例外
    I-->>C: YAML文字列(例外時は type/message/stackTrace)
    C-->>W: 200 text
    W-->>U: 200 + セキュリティヘッダ
```

テキスト代替: SPA が webconsole へ POST し、webconsole が demo の lib へ転送する。`TesttoolController` → `InvokerService` がメソッドを解決し、スクリプトを評価して引数を作り、Bean のメソッドを呼ぶ。結果または例外情報を YAML で返し、webconsole がセキュリティヘッダを付けて SPA へ返す。

### 2. CLIによるスタブ一括登録と、スタブの適用

```mermaid
sequenceDiagram
    participant CLI as cli StubConfigRegisterCommand
    participant SVC as StubConfigService
    participant SC as ScriptFileScanner
    participant API as lib TesttoolController
    participant REP as StubRepository
    participant CL as 呼出し元(SampleController)
    participant ASP as StubAspect
    participant RES as StubResolver
    CLI->>SVC: registerAll(baseUrl, dirs, basicAuth, headers)
    SVC->>SC: scan(dir)
    SC-->>SVC: ScriptFileEntry一覧(パス順)
    loop 各ファイル
        SVC->>API: POST /testtool/stubconfig/put
        API->>REP: put(method, StubConfig)
        API-->>SVC: "true" / "false"
    end
    SVC-->>CLI: BatchResult(失敗0件なら終了コード0)
    CL->>ASP: SampleService.toBeStubbed1(...)
    ASP->>RES: getStubInvocation(pjp)
    RES->>REP: contains / get
    RES-->>ASP: StubInvocation(スクリプト評価)
    ASP-->>CL: スタブ値(未登録なら本来の処理を実行)
```

テキスト代替: cli はディレクトリを走査してファイルごとに `/testtool/stubconfig/put` を呼び、lib が `StubRepository` に登録する。全件の結果を `BatchResult` にまとめ、失敗が無ければ終了コード0。以後、対象メソッドの呼出しは demo の `StubAspect` が横取りし、`StubResolver` がスタブ登録があればスクリプト評価値を返し、無ければ本来の処理を実行する。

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

テキスト代替: demo の起動時に `StubAutoLoadRunner` が `StubConfigLoader.load` を呼ぶ。ファイルごとにディレクトリ名とファイル名から対象メソッドを特定し、解決できれば `StubRepository` に登録、クラスが見つからなければ警告ログを出してスキップする(数値でないインデックスは例外で全体が止まる)。
