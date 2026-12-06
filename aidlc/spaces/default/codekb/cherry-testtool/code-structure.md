# Code Structure

## リポジトリ構成

```
cherry-testtool/
├── settings.gradle.kts / build.gradle.kts / gradlew   # Gradleマルチプロジェクト(:lib, :demo, :client:webconsole, :client:cli)
├── lib/                 # cherry-testtool-core
├── demo/                # リファレンスアプリ(stub-samples/, invoke-samples/ を含む)
├── client/
│   ├── cli/             # Picocli CLI
│   └── webconsole/      # SPA配信 + /testtool/** プロキシ
│       └── frontend/    # React SPA(npm、vendor/make-you-chic-ui は git submodule)
├── e2e/                 # Playwright E2E(npm、Gradle対象外)
├── docs/pcl/            # JUnitから起こしたマトリクス型PCL
└── .github/workflows/e2e.yml
```

## Javaパッケージ構成

### lib(`cherry.testtool`)

| パッケージ | ファイル | 分類 |
| :--- | :--- | :--- |
| `cherry.testtool` | `TesttoolAutoConfiguration` | Configuration |
| `.invoker` | `InvokerService` | Service |
| `.reflect` | `ReflectionResolver` | Utility(Bean/メソッド解決) |
| `.script` | `ScriptProcessor` | Service(スクリプト評価) |
| `.stub` | `StubConfig`(record), `StubInvocation`(関数IF) | Model |
| `.stub` | `StubRepository` | Repository(メモリ) |
| `.stub` | `StubResolver`, `StubConfigLoader`, `StubInterceptor`(@Deprecated) | Service |
| `.util` | `ReflectionUtil`, `ToMapUtil` | Utility |
| `.web` | `TesttoolController` | Controller |
| `.web` | `ApiKeyFilter` | Middleware |

リソース: `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`。`stub`・`util`・`web` などは `package-info.java` で `@NullMarked`。

### demo(`cherry.testtool.demo`)

`DemoApplication`(エントリ)、`SampleController`(Controller)、`SampleService`(Service、`Dto1`/`Dto2` record を内包)、`StubAutoLoadRunner`(Configuration/起動処理)、`aspect/StubAspect`・`aspect/TraceAspect`(Middleware/AOP)。

### client/cli(`cherry.testtool.cli`)

| パッケージ | ファイル | 分類 |
| :--- | :--- | :--- |
| `cherry.testtool.cli` | `CliApplication` | エントリ(終了コード生成) |
| `.command` | `RootCommand`, `InvokeCommand`, `StubConfigCommand`, `StubConfigRegisterCommand`, `StubConfigClearCommand`, `StubConfigShowCommand` | Controller(CLI) |
| `.service` | `InvokeService`, `StubConfigService` | Service |
| `.service` | `BatchResult`, `FileProcessingResult` | Model(record) |
| `.scan` | `ScriptFileScanner` / `ScriptFileEntry` | Utility / Model |
| `.client` | `TesttoolApiClient`(HTTP IF), `ApiClientConfig`, `ApiClientFactory`, `RequestHeaderBuilder` | Configuration / Utility |

### client/webconsole(`cherry.testtool.webconsole`)

`WebconsoleApplication`、`GatewayRouteConfig`(プロキシルート)、`WebSecurityConfig`(Basic認証)、`WebAuthProperties`(設定record)、`WebConfig` + `SpaFallbackResourceResolver`(SPA配信)。

## フロントエンド構成(`client/webconsole/frontend/src`)

| パス | 内容 |
| :--- | :--- |
| `main.tsx`, `App.tsx` | エントリ、ルーティング(`/`, `/invoker`, `/stubconfig`) |
| `layouts/AppShellLayout.tsx` | 共通レイアウト |
| `pages/Home`, `pages/Invoker`, `pages/Stubconfig` | 各画面 |
| `api/invoker.ts`, `api/resolve.ts`, `api/stubconfig.ts` | `/testtool/**` 呼出しラッパー |
| `lib/common.ts` | `uri()`(`/testtool` + path) |

各ソースに隣接して `*.test.ts(x)`(Vitest)がある。

## テストコードの配置

| モジュール | テストソース | 補助・フィクスチャ |
| :--- | :--- | :--- |
| lib | `lib/src/test/java/cherry/testtool/{invoker,reflect,script,stub,web}/*Test.java` | `ToolTester`(呼出し対象Bean)、`aspect/StubAspect`・`aspect/TraceAspect`(テスト用アスペクト)、`web/TestApplication`(`@WebMvcTest` 用)、`resources/application.yml` |
| demo | `demo/src/test/java/cherry/testtool/demo/*Test(s).java` | `demo/stub-samples/`(自動ロード検証) |
| client/cli | `client/cli/src/test/java/cherry/testtool/cli/{client,command,scan,service}/*Test.java` | `src/test/resources/{invokeservice,scriptfilescanner,stubconfigservice}/` の `.js` |
| client/webconsole | `client/webconsole/src/test/java/cherry/testtool/webconsole/*Test(s).java` | `src/test/resources/static/index.html`, `spa-fallback-fixture/` |
| frontend | `src/**/*.test.ts(x)` | `vitest.setup.ts` |
| e2e | `e2e/tests/*.spec.ts` | `support/{config,processes,cli}.ts`, `global-setup.ts`, `global-teardown.ts` |

## コードパターン

- コンストラクタインジェクション、lib は `@Bean` メソッドで明示登録(コンポーネントスキャンに依存しない)。
- record によるデータ型(`StubConfig`, `ScriptFileEntry`, `BatchResult`, `WebAuthProperties` 等)。
- Javadoc・コメントは日本語。要件ID(FR8、FR10.4、BR1〜BR7 等)を参照するコメントがある。
- テストは JUnit 5 の `assertEquals` 中心、一部 Hamcrest。テスト名は `testXxx` / `testInvoke_NORMAL2_...` 形式が混在。
