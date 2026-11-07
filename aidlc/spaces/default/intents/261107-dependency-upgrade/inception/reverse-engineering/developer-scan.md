# Developer Code Scan — cherry-testtool

- インテント: 261107-dependency-upgrade(依存ライブラリ最新化。ビルドツール・make-you-chic-ui を含む)
- スキャン幅: フルスキャン(初回、NO_STORE)/ 深度: Minimal
- 基準コミット: `054e3c8de16b70262be29c6655ec8e5997173078`
- 実施日: 2026-11-07(読み取りのみ。ビルド・テスト・プログラムは一切実行していない)

## Developer Code Scan Results

### Scan Coverage
- **Analyzed deeply**:
  - `settings.gradle.kts`
  - `build.gradle.kts`
  - `gradle/wrapper/gradle-wrapper.properties`
  - `.gitmodules`
  - `.github/workflows/e2e.yml`
  - `lib/`(`build.gradle.kts`、`src/main/` 全クラス、`src/main/resources/`、`src/test/resources/application.yml`)
  - `demo/`(`build.gradle.kts`、`src/main/` 全クラス、`application.yml`)
  - `client/cli/`(`build.gradle.kts`、`src/main/` の client / command / service / scan、`application.yml`)
  - `client/webconsole/`(`build.gradle.kts`、`src/main/` 全クラス、`application.yml`)
  - `client/webconsole/frontend/`(`package.json`、`package-lock.json` の直接依存解決版、`vite.config.ts`、`vitest.config.ts`、`vitest.setup.ts`、`eslint.config.js`、`.oxlintrc.json`、`.stylelintrc.json`、`.prettierrc.json`、`tsconfig*.json`、`src/main.tsx`、`src/App.tsx`、`src/api/`、`src/lib/`)
  - `e2e/`(`package.json`、`package-lock.json` の直接依存解決版、`playwright.config.ts`、`tsconfig.json`、`support/`)
  - `README.md`、`lib/README.md`(バージョン記載箇所)
- **Skimmed only**:
  - `lib/src/test/`、`demo/src/test/`、`client/cli/src/test/`、`client/webconsole/src/test/`(ファイル構成と規模のみ)
  - `client/webconsole/frontend/src/pages/`、`client/webconsole/frontend/src/layouts/`(make-you-chic-ui の import 箇所のみ)
  - `client/webconsole/frontend/vendor/make-you-chic-ui/`(git submodule。ワークスペース `package.json` とライブラリパッケージ `package.json`、HEAD コミットのみ)
  - `e2e/tests/`(ファイル構成のみ)
  - `demo/invoke-samples/`、`demo/stub-samples/`、`client/cli/src/test/resources/`(サンプルスクリプトの配置規則のみ)
  - `demo/README.md`、`client/cli/README.md`、`client/webconsole/README.md`、`e2e/README.md`
- **Left out**:
  - `build/`、`bin/`、`.gradle/`(Gradle ビルド出力・キャッシュ)
  - `node_modules/`、`dist/`(npm 依存・Vite ビルド出力)
  - `e2e/test-results/`、`e2e/playwright-report/`(テスト出力)
  - `.idea/`(IDE 設定)

### Packages Found
- `:lib`(成果物 `cherry-testtool-core`)— java-library — Java 25 — Spring Boot 自動構成として組み込むテストツール本体(リフレクション呼出し・AOP スタブ・GraalVM JS スクリプト・REST API)
- `:demo`(`cherry-testtool-demo`)— Spring Boot アプリ — Java 25 — lib を組み込んだデモ/E2E 用バックエンド(port 8080)
- `:client:cli`(`cherry-testtool-cli`)— Spring Boot CLI アプリ — Java 25 — picocli による一括 invoke / stubconfig コマンド
- `:client:webconsole`(`cherry-testtool-webconsole`)— Spring Boot Web アプリ — Java 25 — SPA 配信 + Spring Cloud Gateway Server MVC による `/testtool/**` プロキシ + Basic 認証(port 9090)
- `client/webconsole/frontend` — npm パッケージ — TypeScript / React 19 — Web コンソール SPA(Vite ビルド、jar の `static/` に同梱)
- `client/webconsole/frontend/vendor/make-you-chic-ui` — git submodule(npm workspace)— TypeScript / React — 自作 UI デザインシステム。frontend から `file:` 参照
- `e2e` — npm パッケージ — TypeScript — Playwright による demo / webconsole / cli 横断 E2E テスト(Gradle 対象外)

### Build System
- **Type**: Gradle 9.6.1(Kotlin DSL、wrapper)マルチプロジェクト + npm(frontend・vendor・e2e)
- **Config Files**: `settings.gradle.kts`、`build.gradle.kts`、`lib/build.gradle.kts`、`demo/build.gradle.kts`、`client/cli/build.gradle.kts`、`client/webconsole/build.gradle.kts`、`gradle/wrapper/gradle-wrapper.properties`、`.gitmodules`、`client/webconsole/frontend/package.json` + `package-lock.json`、`e2e/package.json` + `package-lock.json`
- **Build Dependencies**:
  - `:demo` → `:lib`(`implementation(project(":lib"))`)
  - `:client:webconsole` の `processResources` → `npmBuild` → `npmInstall` → `vendorBuild` → `vendorInstall`(Exec タスクで submodule と frontend を npm ビルド)
  - `:client:cli`、`:client:webconsole` は lib に依存せず HTTP で demo(lib)の REST API を利用
  - バージョンカタログ(`gradle/libs.versions.toml`)は無い。プラグイン版は各サブプロジェクトの `plugins {}` に直書き、共有ライブラリ版はルート `build.gradle.kts` の `subprojects { dependencyManagement }` に集約、BOM 版は各サブプロジェクトに直書き

### APIs Discovered
- REST(Spring MVC `@RequestMapping`、メソッド無指定)— `lib/src/main/java/cherry/testtool/web/TesttoolController.java` — 6 エンドポイント(`/testtool/invoker/invoke`、`/testtool/stubconfig/{put,get,list}`、`/testtool/resolve/{bean,method}`)
- REST(デモ用)— `demo/src/main/java/cherry/testtool/demo/SampleController.java` — 3 エンドポイント(`/api/sample/stubbed1/int`、`/stubbed1/decimal`、`/stubbed2`)
- HTTP クライアント(`@HttpExchange` 宣言的クライアント)— `client/cli/src/main/java/cherry/testtool/cli/client/TesttoolApiClient.java` — 3 メソッド
- ゲートウェイルート — `client/webconsole/src/main/java/cherry/testtool/webconsole/GatewayRouteConfig.java` — `/testtool/**` を `backend.uri` へプロキシ
- SPA 側 fetch クライアント — `client/webconsole/frontend/src/api/` — 6 関数(上記 lib API に 1:1 対応)

### Frameworks & Libraries
- Java toolchain — 25 — 全 Java サブプロジェクト(`languageVersion = 25`、source/target 25)
- Gradle wrapper — 9.6.1 — ビルドツール
- `org.springframework.boot` Gradle プラグイン — 4.1.0 — demo / cli / webconsole
- `io.spring.dependency-management` Gradle プラグイン — 1.1.7 — 全サブプロジェクト + ルート
- `spring-boot-dependencies` BOM — 4.1.0 — 全サブプロジェクト
- `spring-cloud-dependencies` BOM — 2025.1.2 — webconsole
- `org.jspecify:jspecify` — 1.0.0 — Null 注釈(ルート集約)
- `org.graalvm.js:js` / `js-scriptengine` — 25.2.4 — スクリプトエンジン(ルート集約、lib runtimeOnly)
- `info.picocli:picocli-spring-boot-starter` — 4.7.7 — CLI(ルート集約)
- Jackson 3(`tools.jackson.*`)、JUnit Jupiter、Mockito、Hamcrest、Spring Security、Spring Cloud Gateway Server MVC、Micrometer Tracing Brave — BOM 管理(版は BOM に従う)
- frontend: react / react-dom 19.2.8、react-router-dom 7.18.2、vite 8.2.1、typescript 6.0.3、vitest 4.1.10 ほか(詳細は dependencies.md 候補へ)
- e2e: @playwright/test 1.62.1、typescript 7.0.2 ほか
- make-you-chic-ui — submodule コミット `cde0e8b`(パッケージ版 0.0.0、private)

### Test Coverage
- **Test Directories**: `lib/src/test/java`(9 テストクラス + テスト用アスペクト)、`demo/src/test/java`(3)、`client/cli/src/test/java`(5)、`client/webconsole/src/test/java`(4)、`client/webconsole/frontend/src/**/*.test.ts(x)`(9)、`e2e/tests/`(6 spec)
- **Test Frameworks**: JUnit 5 + Mockito + Hamcrest + Spring Boot Test(webmvc-test)、Vitest + Testing Library + jsdom、Playwright
- **Coverage Config**: absent(JaCoCo・Vitest coverage いずれも未設定)

### Code Quality Indicators
- **Linting**: frontend のみ — oxlint(`.oxlintrc.json`)+ ESLint(react-hooks のみ、`eslint.config.js`)+ Stylelint(`.stylelintrc.json`)+ Prettier(`.prettierrc.json`)。e2e は Prettier のみ。Java 側に Checkstyle / Spotless 等は無い
- **CI/CD**: `.github/workflows/e2e.yml`(push main / PR / 手動。temurin Java 25、Node `lts/*`、`./gradlew build` → e2e `npm ci` → Playwright)
- **Documentation**: ルート README と各モジュール README あり。Java は日本語 Javadoc が充実

### Technical Debt Signals
- README の技術スタック記載が実態とずれている(`README.md:53` に「Material-UI」、`README.md:63` に「Node.js 18以上」。実際は make-you-chic-ui、Vite 8 系)
- `lib/README.md:18,53,64-66` に Spring Boot 4.1.0 / jspecify 1.0.0 / GraalVM JS 25.2.4 の版が直書きされており、ビルドファイルと二重管理
- バージョン管理が分散: プラグイン版 `4.1.0` / `1.1.7` と BOM 版 `4.1.0` が 4 つのサブプロジェクトに重複記載(バージョンカタログ無し)
- frontend(`typescript ^6.0.3`)と e2e(`typescript ^7.0.2`)で TypeScript のメジャー版が不一致
- `lib/src/main/java/cherry/testtool/stub/StubRepository.java` が `HashMap` でスレッド非安全(テストツール用途のため影響は限定的)
- `lib/src/main/java/cherry/testtool/stub/StubInterceptor.java` が `@Deprecated` のまま残置(後方互換目的と明記)
- `@SuppressWarnings("unchecked")` 1 件(`ScriptProcessor.java:66`、ジェネリクスキャストで妥当)
- カバレッジ計測未設定

## Handoff Summary
- **Intent-relevant finding**: 更新対象の版はすべて以下に集中している。Gradle wrapper `gradle/wrapper/gradle-wrapper.properties:3`(9.6.1)/ Spring Boot プラグイン+BOM 4.1.0 と dependency-management 1.1.7 が `lib`・`demo`・`client/cli`・`client/webconsole` の各 `build.gradle.kts` に重複 / Spring Cloud BOM 2025.1.2(`client/webconsole/build.gradle.kts`)/ jspecify・GraalVM JS・picocli はルート `build.gradle.kts` の `subprojects` ブロック / npm は `client/webconsole/frontend/package.json` と `e2e/package.json`(+各 lock)/ make-you-chic-ui は `.gitmodules` 登録の git submodule(`client/webconsole/frontend/vendor/make-you-chic-ui`、現 HEAD `cde0e8b`、2026-09-01)で、frontend から `file:vendor/make-you-chic-ui/packages/make-you-chic-ui` 参照し、`client/webconsole/build.gradle.kts` の `vendorInstall`/`vendorBuild` タスクでビルドされる。CI の GitHub Actions 版(checkout@v7、setup-java@v5、setup-node@v7、upload-artifact@v7)も `.github/workflows/e2e.yml` にある。
- **Risks / follow-up**: (1) Spring Boot 版を上げる際は 4 ファイルのプラグイン版・BOM 版を揃え、`lib/README.md` の記載も同期する必要がある。(2) Spring Cloud BOM は Spring Boot の対応表に合わせて選ぶ必要がある。(3) GraalVM JS 版は Java 25 toolchain との互換を確認する。(4) make-you-chic-ui の更新は submodule ポインタ更新+frontend の `package-lock.json` 再生成が伴い、vendor 側の devDependencies(React 等)と frontend 側の版を揃えると `vite.config.ts`/`vitest.config.ts` の `dedupe` 前提が保たれやすい。(5) Vite 8 系の Node 要件と README の「Node.js 18以上」の記載が矛盾。(6) Java 側にカバレッジ・リンタは無く、回帰確認は `./gradlew build`(frontend の lint/test は Gradle に含まれない)、frontend `npm run test`/`lint`、e2e `npm run test:e2e` の組み合わせとなる。
