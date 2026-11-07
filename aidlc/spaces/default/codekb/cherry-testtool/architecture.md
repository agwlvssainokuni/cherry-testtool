# アーキテクチャ — cherry-testtool

## Architecture Analysis

### System Overview

単一の Gradle マルチプロジェクト(`:lib`、`:demo`、`:client:cli`、`:client:webconsole`)と、npm で別管理される SPA(`client/webconsole/frontend`)・UI デザインシステム(git submodule `make-you-chic-ui`)・E2E テスト(`e2e`)から成る。中核は Spring Boot 自動構成ライブラリ `lib` で、組み込み先アプリ(ここでは `demo`)の中で `/testtool/**` REST API を公開する。クライアント(webconsole・cli)は HTTP 経由でその API を使う。

### Architectural Style

組込みライブラリ+薄いクライアント群(モジュラーモノレポ)。根拠:
- `lib` は `META-INF/spring/...AutoConfiguration.imports` で `TesttoolAutoConfiguration` を登録し、全 Bean を明示定義する(コンポーネントスキャン非依存)。
- `client/cli`・`client/webconsole` は `lib` にコンパイル依存せず、HTTP 契約のみで結合する。
- webconsole は SPA 配信と API プロキシ(Spring Cloud Gateway Server MVC)を 1 つの Spring Boot アプリに統合している。

### Component Relationships

```mermaid
flowchart LR
    Browser["ブラウザ"] --> WC["client:webconsole<br/>(port 9090)"]
    WC -->|static/ 配信| FE["frontend SPA<br/>(React 19 / Vite)"]
    FE -->|import| MYC["make-you-chic-ui<br/>(git submodule)"]
    WC -->|"/testtool/** プロキシ<br/>+ APIキー付与"| DEMO["demo<br/>(port 8080)"]
    CLI["client:cli"] -->|"HTTP POST /testtool/**"| DEMO
    DEMO -->|"implementation project(:lib)"| LIB["lib<br/>(自動構成)"]
    LIB -->|"JSR-223"| GJS["GraalVM JS"]
    E2E["e2e (Playwright)"] -.->|jar 起動・検証| DEMO
    E2E -.-> WC
    E2E -.-> CLI
```

テキスト表現: ブラウザ → webconsole(SPA 配信・`/testtool/**` を demo へプロキシ)。SPA は make-you-chic-ui を利用。cli → demo へ直接 HTTP。demo は lib を組み込み、lib は GraalVM JS でスクリプトを評価。e2e は 3 つの jar を起動して横断検証する。

### Data Flow

- 呼出し: フォーム値(className / methodName / methodIndex / script / engine)→ `application/x-www-form-urlencoded` POST → lib がクラス・メソッドを解決 → スクリプト評価結果を `ConversionService` で引数型へ変換 → リフレクション呼出し → 結果(または例外)を Jackson 3 YAML で文字列化して返却。
- スタブ: スクリプトを `StubRepository`(プロセス内 `HashMap`、非永続)に登録 → 利用側 `@Aspect` が `StubResolver` に問い合わせ → 登録があれば JS を評価した値を返し、無ければ `proceed()`。

### Key Design Decisions

- バージョン管理: Spring 依存管理プラグインはプロジェクト単位でしか効かないため、複数モジュールが使うライブラリ版はルート `build.gradle.kts` の `subprojects` に集約し、BOM は各モジュールで import(ルートのコメントに明記)。
- 認証: lib は追加依存ゼロの `ApiKeyFilter`(定数時間比較)、webconsole は Spring Security の Basic 認証(任意、複数ユーザー)。
- フロントエンドは Gradle の Exec タスクから npm でビルドし、jar の `static/` に同梱。make-you-chic-ui は submodule のため、`vendorInstall`/`vendorBuild` で先にビルドする。

### Improvement Opportunities

- プラグイン版・BOM 版の重複記載をバージョンカタログ等へ一元化する余地がある(詳細は [code-quality-assessment.md](code-quality-assessment.md))。

## Interaction Diagrams

### メソッド呼出し(Web コンソール経由)

```mermaid
sequenceDiagram
    actor User as 利用者
    participant SPA as frontend SPA
    participant GW as webconsole Gateway
    participant TC as lib TesttoolController
    participant IS as lib InvokerService
    participant SP as lib ScriptProcessor
    participant Bean as 対象Bean
    User->>SPA: クラス・メソッド・スクリプト入力
    SPA->>GW: POST /testtool/invoker/invoke
    GW->>TC: プロキシ(APIキーヘッダ付与)
    TC->>IS: invoke(...)
    IS->>SP: eval(script)
    SP-->>IS: 引数リスト
    IS->>Bean: Method.invoke(変換済み引数)
    Bean-->>IS: 戻り値
    IS-->>TC: YAML文字列
    TC-->>GW: 200 text
    GW-->>SPA: 応答(セキュリティヘッダ付与)
    SPA-->>User: 結果表示
```

テキスト表現: SPA → webconsole → lib Controller → InvokerService → ScriptProcessor で引数生成 → 対象 Bean をリフレクション呼出し → YAML で返却。

### スタブ登録と適用(CLI 経由)

```mermaid
sequenceDiagram
    actor User as 利用者
    participant CLI as client:cli
    participant TC as lib TesttoolController
    participant SR as lib StubRepository
    participant App as demo SampleController
    participant ASP as demo StubAspect
    participant RES as lib StubResolver
    User->>CLI: stubconfig register DIR
    CLI->>TC: POST /testtool/stubconfig/put
    TC->>SR: put(method, StubConfig)
    TC-->>CLI: "true"
    App->>ASP: SampleService呼出し(AOP)
    ASP->>RES: getStubInvocation(pjp)
    RES->>SR: contains/get
    alt スタブ登録あり
        RES-->>ASP: StubInvocation
        ASP-->>App: JS評価結果を返す
    else 未登録
        ASP-->>App: pjp.proceed()
    end
```

テキスト表現: CLI がディレクトリを走査して put を送信 → StubRepository に登録 → 以後の SampleService 呼出しは StubAspect が StubResolver 経由でスタブ値を返す(未登録なら本来の処理)。
