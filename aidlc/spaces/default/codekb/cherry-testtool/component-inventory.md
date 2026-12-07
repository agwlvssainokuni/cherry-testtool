# Component Inventory

各コンポーネントのクラス単位の一覧は `code-structure.md`、テストのクラス別状況は `code-quality-assessment.md` を参照。テスト件数は `@Test` の数(2026-12-07 集計)。

### lib

- **種別**: Java ライブラリ(`java-library`、成果物 `cherry-testtool-core`)
- **責務**: Spring Boot 自動構成として、動的メソッド呼出し(`InvokerService`)、Bean/メソッド解決(`ReflectionResolver`)、スクリプト評価(`ScriptProcessor`)、スタブ保持・解決・ファイルロード(`StubRepository`/`StubResolver`/`StubConfigLoader`)、REST API(`TesttoolController`)、API キー保護(`ApiKeyFilter`)を提供する。
- **依存**: Spring Boot starter / json / aspectj、`jackson-dataformat-yaml`、GraalVM JS(runtime)、JSpecify(api)、spring-boot-starter-web(compileOnly)
- **利用者**: demo(プロジェクト依存)、外部アプリ(組込み)
- **テスト**: 8テストクラス・60テスト(前回比 +1クラス・+26件)

### demo

- **種別**: Spring Boot Web アプリ(port 8080)
- **責務**: lib の組込み例。`SampleService`(呼出し・スタブ対象)、`SampleController`(スタブ効果の観測用 API)、`aspect/StubAspect`(`SampleService` への横取り)、`aspect/TraceAspect`(トレースログ)、`StubAutoLoadRunner`(起動時スタブ自動ロード、`demo.stub-loader.enabled`)。
- **依存**: `:lib`、spring-boot-starter / web / aspectj
- **利用者**: webconsole・cli の接続先、e2e の被試験アプリ
- **テスト**: 3テストクラス・3テスト

### client/cli

- **種別**: Spring Boot 非 Web アプリ(Picocli、`web-application-type: none`)
- **責務**: ディレクトリ配下のスクリプトファイルを走査(`ScriptFileScanner`)し、ファイルごとに lib API を呼んで一括 invoke / stub register・clear・show を行う(`InvokeService`/`StubConfigService`、HTTP は `TesttoolApiClient`、ヘッダは `RequestHeaderBuilder`)。結果を集計(`BatchResult`)し、各 `*Command` が終了コードにし、`CliApplication` が返す。
- **依存**: spring-boot-starter、spring-web(`RestClient`/`@HttpExchange`)、spring-boot-starter-json、picocli-spring-boot-starter
- **利用者**: 開発者・CI、e2e
- **テスト**: 5テストクラス・21テスト(前回比 +2件)。コマンド層・`CliApplication` は JUnit なし

### client/webconsole

- **種別**: Spring Boot Web アプリ(port 9090)
- **責務**: SPA 配信(`WebConfig` + `SpaFallbackResourceResolver`)、`/testtool/**` のプロキシとセキュリティヘッダ・API キー付与(`GatewayRouteConfig`)、任意の Basic 認証(`WebSecurityConfig`/`WebAuthProperties`)。
- **依存**: spring-boot-starter-web / security、spring-cloud-starter-gateway-server-webmvc、frontend のビルド成果物。テストに WireMock standalone
- **利用者**: ブラウザ利用者、e2e
- **テスト**: 6テストクラス・21テスト(前回比 +2クラス・+13件)

### client/webconsole/frontend

- **種別**: React 19 SPA(Vite、npm)
- **責務**: Home / Invoker / Stubconfig 画面。`api/*.ts` で `/testtool/**` を呼ぶ。UI 部品は submodule の make-you-chic-ui。
- **依存**: react, react-dom, react-router-dom, make-you-chic-ui(file: 参照)
- **利用者**: webconsole(jar の `static/` に同梱)
- **テスト**: Vitest 9ファイル・32テスト(CI では未実行)

### e2e

- **種別**: Playwright テストプロジェクト(npm、Gradle 対象外)
- **責務**: ビルド済み jar(demo・webconsole・cli)を実プロセスで起動し、webconsole API・UI、cli(invoke、stubconfig の register→show→clear、API キー不一致)、Basic 認証、API キー不一致、起動時スタブ自動ロードを検証する。API キー無し/有りの2回実行。
- **依存**: `@playwright/test`、各モジュールの `build/libs/*.jar`
- **利用者**: GitHub Actions(`.github/workflows/e2e.yml`)
- **テスト**: 6 spec・16テスト
