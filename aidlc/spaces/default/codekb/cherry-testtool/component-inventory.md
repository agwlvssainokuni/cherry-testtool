# コンポーネント一覧 — cherry-testtool

各コンポーネントの外部ライブラリ版は [dependencies.md](dependencies.md) を参照。

## lib

- 種別: Java ライブラリ(Gradle `:lib`、成果物 `cherry-testtool-core`、`Automatic-Module-Name: cherry.testtool.core`)
- 責務: 自動構成(`TesttoolAutoConfiguration`)、動的呼出し(`InvokerService`)、Bean・メソッド解決(`ReflectionResolver`)、スクリプト評価(`ScriptProcessor`)、スタブ(`StubRepository`/`StubResolver`/`StubConfigLoader`/非推奨 `StubInterceptor`)、REST(`TesttoolController`)、API キー(`ApiKeyFilter`)
- 依存: Spring Boot(starter / json / aspectj、web は compileOnly)、Jackson 3 YAML、JSpecify(api)、GraalVM JS(runtimeOnly)

## demo

- 種別: Spring Boot アプリ(`:demo`、port 8080)
- 責務: lib の組込み例。`SampleService`(呼出し・スタブ対象)、`SampleController`、`StubAspect`(`@Around` でスタブ適用)、`TraceAspect`、`StubAutoLoadRunner`(`demo.stub-loader.enabled` 時に起動時一括登録)
- 依存: `project(":lib")`、spring-boot-starter-web / aspectj

## client-cli

- 種別: Spring Boot CLI(`:client:cli`、`web-application-type: none`)
- 責務: picocli コマンド `invoke`、`stubconfig register|show|clear`。`ScriptFileScanner` で `<FQCN>/<method>[.n].js` を走査し、`TesttoolApiClient`(RestClient + HttpServiceProxyFactory)で lib API を呼ぶ
- 依存: spring-web、spring-boot-starter-json、picocli-spring-boot-starter

## client-webconsole

- 種別: Spring Boot Web アプリ(`:client:webconsole`、port 9090)
- 責務: SPA 静的配信+フォールバック(`WebConfig`/`SpaFallbackResourceResolver`)、`/testtool/**` ゲートウェイ(`GatewayRouteConfig`)、Basic 認証(`WebSecurityConfig`/`WebAuthProperties`)。Gradle の Exec タスクで frontend と make-you-chic-ui をビルドして `static/` に同梱
- 依存: spring-boot-starter-web / security、spring-cloud-starter-gateway-server-webmvc

## webconsole-frontend

- 種別: React SPA(`client/webconsole/frontend`、npm、Vite)
- 責務: Home / Invoker / Stubconfig 画面、`AppShellLayout`(テーマ・フォント切替)、`src/api/` の fetch クライアント
- 依存: react / react-dom / react-router-dom、@fontsource(Noto 系)、make-you-chic-ui(`file:` 参照)

## make-you-chic-ui

- 種別: git submodule(`client/webconsole/frontend/vendor/make-you-chic-ui`、URL `https://github.com/agwlvssainokuni/make-you-chic-ui.git`)、npm workspace(`packages/make-you-chic-ui` ほか sample-app)
- 責務: UI デザインシステム。frontend は `AppShell`、`Button`、`Card`、`FormField`、`RadioGroup`、`Select`、`Switch`、`Textarea`、`TextInput`、`ThemeProvider`、`ToastProvider`、`ModalStackProvider`、`useTheme` と `style.css` を利用
- 備考: 別リポジトリのため本スキャンでは package.json と固定コミットのみ確認(浅い確認)

## e2e

- 種別: Playwright テストプロジェクト(`e2e/`、npm、Gradle 対象外)
- 責務: ビルド済み 3 jar を起動(global-setup、port 8080/9090、API キー不一致検証用に 8081/9091)し、cli・demo スタブ自動読込み・webconsole API/UI/Basic 認証/API キー不一致を検証。API キー無し・有りの 2 回実行
- 依存: @playwright/test、cross-env、typescript、@types/node
