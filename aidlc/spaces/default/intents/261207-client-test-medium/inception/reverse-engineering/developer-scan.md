# Developer Code Scan — cherry-testtool(2026-12-07)

対象: リポジトリ全体(`./`)のフルリスキャン。スナップショットのコミットは `3555e5e22a44fa30b32f9a0be1c8420e1bb8766d`。テスト・ビルド・プログラムは実行していない(静的読解のみ)。

前回スキャン(2026-12-06、コミット `5c2e4f4`)からの差分を `git diff --stat` で確認した。本体コード(`src/main/`)の変更はなく、変更はテストコード(lib +26件、cli +2件、webconsole +13件)、`client/webconsole/build.gradle.kts`(WireMock のテスト依存追加)、`docs/pcl/` の更新のみである。

## Developer Code Scan Results

### Scan Coverage
- **Analyzed deeply**:
  - `client/cli/`(`src/main/java` の全クラス、`src/test/java` の全テストクラス、`build.gradle.kts`、`application.yml`)
  - `client/webconsole/`(`src/main/java` の全クラス、`src/test/java` の全テストクラス、`build.gradle.kts`、`application.yml`)
  - `docs/pcl/`(`README.md`、`client/cli/*.md`、`client/webconsole/*.md`、`lib/README.md`)
  - `lib/`(`TesttoolController` を再読。他の本体クラスは前回スキャンから無変更であることを差分で確認。テストは全クラスの `@Test` 件数を再集計)
  - `demo/`、`client/webconsole/frontend/`、`e2e/`(本体・テストとも前回から無変更を差分で確認。e2e のテストケース一覧を再確認)
  - ルートのビルド設定(`build.gradle.kts`、`settings.gradle.kts`)、`.github/workflows/e2e.yml`
- **Skimmed only**:
  - `lib/README.md`、`demo/README.md`、`client/cli/README.md`、`client/webconsole/README.md`、`e2e/README.md`
  - `docs/pcl/lib/`(各クラスのPCL本体)
  - `client/webconsole/docs/`(スクリーンショット)
- **Left out**:
  - `build/`、`.gradle/`、`bin/`(Gradle のビルド出力・キャッシュ)
  - `node_modules/`、`dist/`(frontend・e2e の依存とビルド出力)
  - `client/webconsole/frontend/vendor/make-you-chic-ui/`(git submodule)
  - `.idea/`、`.obsolete/`
  - AI-DLC のインストール(`.claude/`、`client/webconsole/frontend/.claude/`)とワークスペース(`aidlc/`)

### Packages Found
- `:lib`(`cherry-testtool-core`)— Java ライブラリ — Java 25 — Spring Boot 自動構成。動的メソッド呼出し・スタブ機構・`/testtool/**` REST API
- `:demo` — Spring Boot Web アプリ — Java 25 — lib の組込み例、e2e の被試験アプリ
- `:client:cli`(`cherry-testtool-cli`)— Spring Boot 非Webアプリ(Picocli)— Java 25 — スクリプトファイルの一括 invoke / stubconfig
- `:client:webconsole`(`cherry-testtool-webconsole`)— Spring Boot Web アプリ — Java 25 — SPA 配信と `/testtool/**` プロキシ、Basic 認証
- `client/webconsole/frontend` — React SPA — TypeScript — Home / Invoker / Stubconfig 画面
- `e2e` — Playwright テストプロジェクト — TypeScript — ビルド済み jar を起動する E2E

### Build System
- **Type**: Gradle 9.9.0(Kotlin DSL マルチプロジェクト)+ npm(frontend・e2e)
- **Config Files**: `settings.gradle.kts`、`build.gradle.kts`(ルート、`subprojects` で jspecify・GraalVM JS・picocli のバージョンを集約)、`lib/build.gradle.kts`、`demo/build.gradle.kts`、`client/cli/build.gradle.kts`、`client/webconsole/build.gradle.kts`、`client/webconsole/frontend/package.json`、`e2e/package.json`
- **Build Dependencies**: `:demo` → `:lib`(コンパイル依存はこれのみ)。`:client:webconsole` の `processResources` → `npmBuild` → `npmInstall` → `vendorBuild` → `vendorInstall`(frontend と submodule を npm でビルドして jar に同梱)。cli・webconsole は lib に HTTP でのみ依存

### APIs Discovered
- REST(lib `TesttoolController`)— `lib/src/main/java/cherry/testtool/web/TesttoolController.java` — 6エンドポイント(`/testtool/invoker/invoke`、`/testtool/stubconfig/{put,get,list}`、`/testtool/resolve/{bean,method}`)
- REST(demo `SampleController`)— `demo/src/main/java/cherry/testtool/demo/SampleController.java` — 3エンドポイント
- HTTP プロキシ(webconsole `GatewayRouteConfig`)— `/testtool/**` を `backend.uri` へ転送、SPA は `/**`
- 宣言的 HTTP クライアント(cli `TesttoolApiClient`)— 3メソッド(invoke、putStub、getStub)
- CLI(Picocli)— `invoke`、`stubconfig register|clear|show` の4サブコマンド

### Frameworks & Libraries
- Spring Boot — 4.1.2 — 全 Java モジュールの基盤
- Spring Cloud Gateway Server MVC — Spring Cloud 2025.1.4 — webconsole のプロキシ
- Spring Security — Boot BOM — webconsole の Basic 認証
- Picocli Spring Boot Starter — 4.7.7 — cli
- GraalVM JS / js-scriptengine — 25.5.5.0.3 — lib のスクリプト評価
- Jackson 3(`tools.jackson`)+ YAML — Boot BOM — lib の結果シリアライズ
- JSpecify — 1.0.1 — Nullability
- WireMock standalone — 3.13.2 — webconsole テストのダミー backend(前回から追加)
- React 19 / Vite 8 / Vitest 5 / Playwright 1.65 — frontend・e2e

### Test Coverage
- **Test Directories**: `lib/src/test/java`、`demo/src/test/java`、`client/cli/src/test/java`(+`src/test/resources`)、`client/webconsole/src/test/java`(+`src/test/resources`)、`client/webconsole/frontend/src/**/*.test.ts(x)`、`e2e/tests/`
- **Test Frameworks**: JUnit 5、spring-boot-starter-test / webmvc-test(MockMvc、`@MockitoBean`)、Mockito、Hamcrest、`MockRestServiceServer`、WireMock、Vitest + Testing Library、Playwright
- **JUnit 件数(`@Test` の数、今回集計)**: lib 60(8クラス)、client/cli 21(5クラス)、client/webconsole 21(6クラス)、demo 3(3クラス)、合計105
- **Coverage Config**: absent(JaCoCo 等なし)

### Code Quality Indicators
- **Linting**: frontend のみ(`.oxlintrc.json`、`eslint.config.js`、`.stylelintrc.json`、`.prettierrc.json`)。e2e は Prettier。Java はリンタ・フォーマッタなし
- **CI/CD**: `.github/workflows/e2e.yml`(`./gradlew build` で全 JUnit → e2e)。frontend の Vitest と lint は CI 外
- **Documentation**: ルートと各モジュールに README。日本語 Javadoc が充実。`docs/pcl/` にマトリクス型PCL(lib 8件・73列、cli 5件・21列、webconsole 3件・20列)

### Technical Debt Signals
- cli は lib が HTTP 200 で返す失敗(put の `"false"`、invoke の例外情報YAML)を成功として数える — `client/cli/src/main/java/cherry/testtool/cli/service/StubConfigService.java:132-139`、`InvokeService.java:104-108`
- cli `InvokeService` と `StubConfigService` の走査・1件処理がほぼ同一の重複 — `client/cli/src/main/java/cherry/testtool/cli/service/`
- cli のコマンド層・`CliApplication` に JUnit なし(e2e `cli.spec.ts` で正常系のみ)
- webconsole `SpaFallbackResourceResolver#getResource` が親クラスの「location 配下か」の確認を通らない — `client/webconsole/src/main/java/cherry/testtool/webconsole/SpaFallbackResourceResolver.java:35-41`
- webconsole の転送で backend 停止時の応答が未定義(PCL の `[要確認]`)
- `StubRepository` の `HashMap`(非スレッドセーフ)、`StubInterceptor`(`@Deprecated`)、`ScriptProcessor` の `@SuppressWarnings("unchecked")`(lib、前回から継続)
- カバレッジ計測なし(全 Java モジュール)

## Handoff Summary
- **Intent-relevant finding**: 優先度「中」は `docs/pcl/` に表として明示されていない。`docs/pcl/README.md:45` は「中・低の候補は各モジュールの一覧と、各PCLの変換メモを参照」とするのみで、各PCLは `仕様由来で◯なしの行` と `[要確認]` を並べている。前回 intent の質問(`aidlc/spaces/default/intents/261206-test-reinforcement/inception/requirements-analysis/requirements-analysis-questions.md:10`)が「中」を「cli のコマンドと終了コード、各サービスの異常系、`RequestHeaderBuilder` のコロンを含む値、`SpaFallbackResourceResolver` のHTTP経由確認」としており、これが唯一の明示的なグルーピングである。cli・webconsole の候補一覧は `code-quality-assessment.md` の §3 に記録した。
- **Risks / follow-up**:
  - 「中」と「低」の境界(`ScriptFileScanner` の付け漏れ、`WebSecurityConfig` の存在しないユーザー・`WWW-Authenticate`・STATELESS、`GatewayRouteConfig` のヘッダ名変更・backend停止、`WebAuthProperties`)は文書上未確定のため、要件分析で人に確認する必要がある。
  - `[要確認]` 付きの項目(backend停止時の期待ステータス、上位ディレクトリ参照、lib の200応答を cli が成功と数える件、`ScriptFileScanner` の深い階層の className)は、期待値が決まらないとテストを書けない。前回 intent と同様に「今の挙動をテストで固定する」方針を取るか確認が必要。
  - cli のコマンド層テストは Picocli の `CommandLine` と Spring の Bean(`CommandLine.IFactory`)の組み合わせになり、`@SpringBootTest` で起動すると `CommandLineRunner`(`CliApplication#run`)が引数なしで走る点に注意(Usage が出て終了コードが USAGE になる)。
  - 本体コードは変えない前提(前回 intent と同じ)なら、テスト追加のみで `src/main/` は無変更のまま進められる。
