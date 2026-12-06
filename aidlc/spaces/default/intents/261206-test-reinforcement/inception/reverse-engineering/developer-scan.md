# Developer Code Scan — cherry-testtool

- 実施日: 2026-12-06
- 対象コミット: 5c2e4f41814c8855dd9bc72c83998e756f2de287(作業ツリーのソースはコミットと同一。未コミット差分は `aidlc/` 配下のみ)
- 範囲: リポジトリ全体(`./`)のフルリスキャン

## Developer Code Scan Results

### Scan Coverage
- **Analyzed deeply**:
  - `settings.gradle.kts`, `build.gradle.kts`, `gradle/wrapper/gradle-wrapper.properties`, `.gitmodules`, `.gitignore`
  - `lib/`(`build.gradle.kts`, `src/main/`, `src/test/`)
  - `demo/`(`build.gradle.kts`, `src/main/`, `src/test/`, `stub-samples/`, `invoke-samples/`)
  - `client/cli/`(`build.gradle.kts`, `src/main/`, `src/test/`)
  - `client/webconsole/`(`build.gradle.kts`, `src/main/`, `src/test/`)
  - `client/webconsole/frontend/src/`, `client/webconsole/frontend/package.json`, `vite.config.ts`, `vitest.config.ts`
  - `e2e/`(`package.json`, `playwright.config.ts`, `global-setup.ts`, `global-teardown.ts`, `support/`, `tests/`)
  - `.github/workflows/e2e.yml`
  - `docs/pcl/`(`README.md` と各モジュールの `README.md`)
  - `README.md`
- **Skimmed only**:
  - `lib/README.md`, `demo/README.md`, `client/cli/README.md`, `client/webconsole/README.md`, `e2e/README.md`(見出しと構成のみ)
  - `docs/pcl/` 配下の個別PCL(`docs/pcl/lib/*.md`, `docs/pcl/client/**/*.md`)— 各モジュールの `README.md` 経由で要点のみ
  - `client/webconsole/frontend/` のツール設定(`eslint.config.js`, `.oxlintrc.json`, `.stylelintrc.json`, `.prettierrc.json`, `tsconfig*.json`, `index.html`, `public/`)
  - `client/webconsole/frontend/.claude/skills/layout-css/SKILL.md`(プロジェクト独自のCSS作業ガイド。存在のみ確認)
  - `client/webconsole/docs/`(スクリーンショット画像)
- **Left out**:
  - `build/`, `.gradle/`, `bin/`(Gradleビルド出力・キャッシュ。`.gitignore` 対象)
  - `client/webconsole/frontend/node_modules/`, `client/webconsole/frontend/dist/`, `e2e/node_modules/`(依存・ビルド出力)
  - `client/webconsole/frontend/vendor/make-you-chic-ui/`(git submodule。外部リポジトリの依存として扱う)
  - `.idea/`(IDE設定)
  - `.obsolete/`(旧AI-DLCの成果物・ルール。AI-DLC自身の資産として除外)
  - `.claude/`, `aidlc/`(AI-DLCのインストールとワークスペース)

### Packages Found
- `:lib`(成果物 `cherry-testtool-core`)— `java-library` — Java 25 — Spring Boot自動構成として組み込むコアライブラリ(動的メソッド呼出し・スタブ・スクリプト評価・REST API)
- `:demo`(`cherry-testtool-demo`)— Spring Bootアプリ — Java 25 — libを組み込んだリファレンス実装(port 8080)
- `:client:cli`(`cherry-testtool-cli`)— Spring Boot非Webアプリ — Java 25 — Picocliによる一括invoke/stubconfig CLI
- `:client:webconsole`(`cherry-testtool-webconsole`)— Spring Boot Webアプリ — Java 25 — SPA配信 + `/testtool/**` プロキシ(Spring Cloud Gateway Server MVC、port 9090)
- `client/webconsole/frontend` — npmパッケージ — TypeScript/React 19 — Webコンソール SPA(Gradleの `processResources` で同梱)
- `e2e` — npmパッケージ — TypeScript/Playwright — demo・webconsole・cliを実プロセスで起動するE2E(Gradle対象外)
- (`client/gateway`, `client/spa` は存在しない。`settings.gradle.kts` は上記4モジュールのみ)

### Build System
- **Type**: Gradle 9.9.0(Kotlin DSL、マルチプロジェクト)+ npm(frontend・e2e)
- **Config Files**: `settings.gradle.kts`, `build.gradle.kts`, `lib/build.gradle.kts`, `demo/build.gradle.kts`, `client/cli/build.gradle.kts`, `client/webconsole/build.gradle.kts`, `client/webconsole/frontend/package.json`, `e2e/package.json`
- **Build Dependencies**: `:demo → :lib`(`implementation(project(":lib"))`)。`:client:cli` と `:client:webconsole` は lib にコンパイル依存せず、HTTPで `/testtool/**` を呼ぶ。`:client:webconsole` の `processResources → npmBuild → npmInstall → vendorBuild → vendorInstall`(frontendとsubmoduleをnpmでビルドしjarの `static/` へ同梱)

### APIs Discovered
- REST(Spring MVC `@RequestMapping`、メソッド未限定)— `lib/src/main/java/cherry/testtool/web/TesttoolController.java` — 6エンドポイント(`/testtool/invoker/invoke`, `/testtool/stubconfig/put|get|list`, `/testtool/resolve/bean|method`)
- REST(`@GetMapping`)— `demo/src/main/java/cherry/testtool/demo/SampleController.java` — 3エンドポイント(`/api/sample/stubbed1/int`, `/stubbed1/decimal`, `/stubbed2`)
- HTTPプロキシ(`RouterFunction`)— `client/webconsole/src/main/java/cherry/testtool/webconsole/GatewayRouteConfig.java` — 1ルート(`/testtool/**` → `backend.uri`)
- HTTPクライアント(`@HttpExchange`)— `client/cli/src/main/java/cherry/testtool/cli/client/TesttoolApiClient.java` — 3メソッド(invoke, putStub, getStub)
- CLI(Picocli)— `client/cli/src/main/java/cherry/testtool/cli/command/` — `invoke`, `stubconfig register|clear|show`
- フロントエンドAPIラッパー — `client/webconsole/frontend/src/api/` — 6関数(invoke, putStub, getStub, getStubbedMethod, resolveBeanName, resolveMethod)

### Frameworks & Libraries
- Java toolchain — 25 — 全Javaモジュール
- Spring Boot — 4.1.2 — 全Javaモジュール(BOM `spring-boot-dependencies:4.1.2`)
- io.spring.dependency-management — 1.1.7 — BOM管理
- Spring Cloud — 2025.1.4(BOM)— webconsoleの `spring-cloud-starter-gateway-server-webmvc`
- Spring Security — Boot BOM管理 — webconsoleのBasic認証
- Jackson 3(`tools.jackson`)+ `jackson-dataformat-yaml` — Boot BOM管理 — lib の結果YAMLシリアライズ
- GraalVM JS / js-scriptengine — 25.5.5.0.3 — lib のJavaScript評価(runtimeOnly)
- JSpecify — 1.0.1 — Nullability注釈(`@NullMarked` パッケージ)
- Picocli Spring Boot Starter — 4.7.7 — cli
- JUnit Jupiter / Hamcrest / Mockito / spring-boot-starter-test / spring-boot-starter-webmvc-test — Boot BOM管理 — Javaテスト
- React 19.3 / react-router-dom 7.18 / make-you-chic-ui(submodule, file:参照)— frontend
- Vite 8.3 / TypeScript 6.0 / Vitest 5.1 / Testing Library / jsdom 31 — frontend ビルド・テスト
- oxlint 1.92 / ESLint 10.14 / Stylelint 18 / Prettier 3.9 — frontend 品質
- Playwright 1.65 / TypeScript 7.0 / cross-env — e2e

### Test Coverage
- **Test Directories**: `lib/src/test/java`(+ `resources/application.yml`), `demo/src/test/java`, `client/cli/src/test/java`(+ `resources/` のスクリプト・フィクスチャ), `client/webconsole/src/test/java`(+ `resources/`), `client/webconsole/frontend/src/**/*.test.ts(x)`, `e2e/tests/`
- **Test Frameworks**: JUnit 5 + Spring Boot Test(`@SpringBootTest`, `@WebMvcTest` + `@MockitoBean`, `@AutoConfigureMockMvc`)、Mockito(`MockitoExtension`)、`MockRestServiceServer`、Hamcrest、Vitest + Testing Library、Playwright
- **テスト件数(`@Test` / `it|test` の数)**:
  - lib: テストクラス7件・34テスト(InvokerServiceTest 10, ScriptProcessorTest 7, TesttoolControllerTest 7, ReflectionResolverTest 4, ApiKeyFilterTest 3, StubAspectTest 2, StubRepositoryTest 1)+ 補助クラス4件(ToolTester, aspect/StubAspect, aspect/TraceAspect, web/TestApplication)
  - client/cli: 5クラス・19テスト(RequestHeaderBuilderTest 6, ScriptFileScannerTest 5, RootCommandTest 4, StubConfigServiceTest 3, InvokeServiceTest 1)
  - client/webconsole: 4クラス・8テスト(WebSecurityConfigAuthEnabledTest 4, SpaFallbackResourceResolverTest 2, WebSecurityConfigAuthDisabledTest 1, WebconsoleApplicationTests 1)
  - demo: 3クラス・3テスト(DemoApplicationTests, SampleControllerTest, StubAutoLoadRunnerTest)
  - frontend(Vitest): 9ファイル・32テスト
  - e2e(Playwright): 6 spec・16テスト(APIキー無し/有りの2回実行)
- **直接テストのない本体クラス**: lib `TesttoolAutoConfiguration`, `stub/StubConfigLoader`, `stub/StubResolver`(StubAspectTestで間接), `stub/StubInterceptor`(@Deprecated), `util/ReflectionUtil`, `util/ToMapUtil`(間接)/ cli `CliApplication`, `command/InvokeCommand`, `StubConfigCommand`, `StubConfigRegisterCommand`, `StubConfigClearCommand`, `StubConfigShowCommand`, `client/TesttoolApiClient`・`ApiClientConfig`・`ApiClientFactory`(間接), `service/BatchResult`・`FileProcessingResult`(間接)/ webconsole `GatewayRouteConfig`, `WebConfig`, `WebAuthProperties`(間接)/ demo `SampleService`(コントローラ経由で一部), `aspect/StubAspect`・`TraceAspect`(間接)
- **Coverage Config**: absent(JaCoCo等のプラグイン設定なし。カバレッジ率の計測・下限設定はない)

### Code Quality Indicators
- **Linting**: Javaは静的解析・フォーマッタのGradle設定なし(`.idea/inspectionProfiles/Project_Default.xml` のIDEインスペクションのみ)。frontendは `oxlint` + `eslint`(`eslint.config.js`, `.oxlintrc.json`)、`stylelint`、`prettier`。e2eは `prettier`
- **CI/CD**: `.github/workflows/e2e.yml` のみ(push to main / PR / 手動)。`./gradlew build`(JUnit実行を含む)→ e2e の `npm ci` → Playwright(APIキー無し/有り)。frontend の `vitest`・lint は CIで実行されない
- **Documentation**: ルート・各モジュールに `README.md` あり。Javaは日本語Javadocが充実。`docs/pcl/` に JUnit から起こしたマトリクス型PCL(lib 7件、cli 5件、webconsole 3件。demoは未作成)

### Technical Debt Signals
- TODO/FIXME/HACK: 0件
- `@SuppressWarnings("unchecked")` 1件: `lib/src/main/java/cherry/testtool/script/ScriptProcessor.java:66`
- `@Deprecated` 1件: `lib/src/main/java/cherry/testtool/stub/StubInterceptor.java:32`(未使用・テストなし)
- `StubConfigLoader.resolveMethod` は `Long.parseLong` の `NumberFormatException` を捕捉せず、`name.bad.js` で読み込み全体が中断する(cli の `ScriptFileScanner` は -1 にして継続)。`lib/src/main/java/cherry/testtool/stub/StubConfigLoader.java`
- `StubRepository` は `HashMap` で非スレッドセーフ(Web APIからの登録とAOPからの参照が並行しうる)
- `TesttoolController` は `@RequestMapping` でHTTPメソッドを限定せず、失敗も200で返す(`"false"`、例外メッセージ文字列、空要素配列)
- lib テストの複数クラスがテストクラス自身に `@SpringBootApplication()` を付与(`InvokerServiceTest` 等)。`ReflectionResolver` のオーバーロード順に依存して分岐するテストがある(`InvokerServiceTest#testMethodIndex`)
- frontend の `src/api/*.ts` は `response.ok` を確認せずに `text()`/`json()` する(HTTPエラー時の扱いが未定義)
- ルート `README.md` が `aidlc-docs/` を記載しているが実体は `.obsolete/aidlc-docs/` に移動済み(ドキュメントのずれ)
- カバレッジ計測なし、Java用リンタ/フォーマッタのビルド組込みなし

## Handoff Summary
- **Intent-relevant finding**: テストは全モジュールに存在するが厚みに偏りがある。lib は34テストだが `StubConfigLoader`(`lib/src/main/java/cherry/testtool/stub/StubConfigLoader.java`)と `TesttoolAutoConfiguration` に直接テストがなく、`TesttoolControllerTest` は get/list/resolve/method の本文と異常系が薄い。cli は `InvokeServiceTest` が1テストのみ、`command/*`・`CliApplication`(終了コード)が未テスト。webconsole は `GatewayRouteConfig`(プロキシ対象の限定・APIキー付与・セキュリティヘッダ)にJUnitがなくe2eのみ。優先度付きの付け漏れ候補は `docs/pcl/README.md` の「補強を優先したいテスト」表に整理済みで、今回の補強方針の起点にできる。
- **Risks / follow-up**: (1) カバレッジ計測(JaCoCo等)がなく、補強効果を数値で示せない。(2) `StubConfigLoader` の数値でないインデックスでの中断、lib が失敗を HTTP 200 で返す挙動などは、テストを足す前に「仕様として固定するか」を決める必要がある(`docs/pcl/README.md` の「モジュールをまたぐ要確認事項」)。(3) frontend の Vitest は CI で実行されていない。(4) テストは実行していない(本スキャンは静的読解のみ)。
