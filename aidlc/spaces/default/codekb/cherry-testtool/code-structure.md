# Code Structure

## リポジトリ構成

```
cherry-testtool/
├── settings.gradle.kts / build.gradle.kts / gradlew   # Gradleマルチプロジェクト(:lib, :demo, :client:webconsole, :client:cli)
├── lib/                 # cherry-testtool-core
├── demo/                # リファレンスアプリ(stub-samples/, invoke-samples/ を含む)
├── client/
│   ├── cli/             # Picocli CLI
│   └── webconsole/      # SPA配信 + /testtool/** プロキシ + 任意のBasic認証
│       └── frontend/    # React SPA(npm、vendor/make-you-chic-ui は git submodule)
├── e2e/                 # Playwright E2E(npm、Gradle対象外)
├── docs/pcl/            # JUnitから起こしたマトリクス型PCL(lib / client/cli / client/webconsole)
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

リソース: `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`。各パッケージは `package-info.java` で `@NullMarked`。

### demo(`cherry.testtool.demo`)

`DemoApplication`(エントリ)、`SampleController`(Controller)、`SampleService`(Service、`Dto1`/`Dto2` record を内包)、`StubAutoLoadRunner`(Configuration/起動処理)、`aspect/StubAspect`・`aspect/TraceAspect`(Middleware/AOP)。

### client/cli(`cherry.testtool.cli`)

| パッケージ | ファイル | 分類 | 要点 |
| :--- | :--- | :--- | :--- |
| `cherry.testtool.cli` | `CliApplication` | エントリ | `CommandLineRunner` で `new CommandLine(rootCommand, factory).execute(args)`、`ExitCodeGenerator` で終了コードを返す |
| `.command` | `RootCommand` | Controller(CLI) | 共通オプション `--url`(既定 `http://localhost:8080`)・`--basic-auth`・`--header`(`scope = INHERIT`)。`call()` は Usage を標準エラーへ出して `ExitCode.USAGE`。`effectiveHeaders()` で API キーヘッダを合成 |
| `.command` | `StubConfigCommand` | Controller(CLI) | `register`/`clear`/`show` へのディスパッチのみ。単独実行は Usage + `USAGE` |
| `.command` | `InvokeCommand`, `StubConfigRegisterCommand`, `StubConfigClearCommand`, `StubConfigShowCommand` | Controller(CLI) | `DIR`(`arity = "1..*"`)を受け、サービスを呼び `failureCount() == 0 ? 0 : 1` を返す |
| `.service` | `InvokeService`, `StubConfigService` | Service | ディレクトリ存在確認 → 走査 → 1件ずつ処理。`methodIndex < 0` は API を呼ばず失敗、`IOException`/`RestClientException` は失敗として続行。`show` のみ各件の後に空行 |
| `.service` | `BatchResult`, `FileProcessingResult` | Model(record) | `failureCount()` |
| `.scan` | `ScriptFileScanner` / `ScriptFileEntry` | Utility / Model | `Files.walk` で `*.js` をパス順に列挙。className は直接の親ディレクトリ名、サフィックスが数値でなければ -1 |
| `.client` | `TesttoolApiClient` | HTTP IF | `@HttpExchange("/testtool")`、`@PostExchange` で invoke / putStub / getStub |
| `.client` | `ApiClientConfig`, `ApiClientFactory` | Configuration | 接続先 URL を引数に取る prototype Bean |
| `.client` | `RequestHeaderBuilder` | Utility | `Authorization: Basic`(UTF-8)と `Name: Value`(最初の `:` で分割、trim)を `MultiValueMap` に組み立てる |

### client/webconsole(`cherry.testtool.webconsole`)

| ファイル | 分類 | 要点 |
| :--- | :--- | :--- |
| `WebconsoleApplication` | エントリ | — |
| `GatewayRouteConfig` | Configuration(プロキシ) | `/testtool/**` を `backend.uri` へ。セキュリティヘッダ7種、`Vary` 重複排除、API キー設定時 `setRequestHeader` |
| `WebSecurityConfig` | Configuration(認証) | users ありで全パス認証・Basic・STATELESS・CSRF 無効。なしで全許可。`PlainTextPasswordEncoder` を既定照合に組み込んだ `DelegatingPasswordEncoder` |
| `WebAuthProperties` | Model(設定 record) | `users == null` を空リストに正規化 |
| `WebConfig` | Configuration(SPA配信) | `/**` → `classpath:/static/`、`SpaFallbackResourceResolver` を登録 |
| `SpaFallbackResourceResolver` | Utility | 存在して読めるリソースはそのまま、それ以外は `classpath:/static/index.html` |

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
| lib | `lib/src/test/java/cherry/testtool/{invoker,reflect,script,stub,web}/*Test.java` | `ToolTester`(呼出し対象Bean)、`aspect/StubAspect`・`aspect/TraceAspect`(テスト用アスペクト)、`web/TestApplication`(`@WebMvcTest` 用)、`resources/application.yml`。`StubConfigLoaderTest` は `@TempDir` でスクリプトを作る |
| demo | `demo/src/test/java/cherry/testtool/demo/*Test(s).java` | `demo/stub-samples/`(自動ロード検証) |
| client/cli | `client/cli/src/test/java/cherry/testtool/cli/{client,command,scan,service}/*Test.java` | `src/test/resources/{invokeservice,scriptfilescanner,stubconfigservice}/<FQCN>/*.js`(`scriptfilescanner` には `notes.txt`・`toBeStubbed2.bad.js` を含む) |
| client/webconsole | `client/webconsole/src/test/java/cherry/testtool/webconsole/*Test(s).java` | `src/test/resources/static/index.html`, `spa-fallback-fixture/existing.txt`。`GatewayRouteConfigTest`・`WebSecurityConfigAuthEnabledTest` は WireMock(`http2PlainDisabled(true)`)を static に起動し `@DynamicPropertySource` で `backend.uri` を向ける |
| frontend | `src/**/*.test.ts(x)` | `vitest.setup.ts` |
| e2e | `e2e/tests/*.spec.ts` | `support/{config,processes,cli}.ts`, `global-setup.ts`, `global-teardown.ts` |

## コードパターン

- コンストラクタインジェクション。lib は `@Bean` メソッドで明示登録(コンポーネントスキャンに依存しない)。cli・webconsole は `@Component`/`@Configuration` のスキャン。
- record によるデータ型(`StubConfig`, `ScriptFileEntry`, `BatchResult`, `FileProcessingResult`, `WebAuthProperties` 等)。
- Javadoc・コメントは日本語。要件ID(FR8、FR10.4、FR10.5、BR1〜BR9 等)を参照するコメントがある。
- テストは JUnit 5 の `assertEquals` 中心、一部 Hamcrest。テスト名は前回の補強以降 `testXxx_条件_期待` 形式が主流(lib の古いテストに `testXxx` が残る)。cli のサービステストは `@ExtendWith(MockitoExtension.class)` + `MockRestServiceServer`、標準出力の捕捉(`System.setOut`)は `StubConfigServiceTest` のみ。webconsole は `@SpringBootTest` + `@AutoConfigureMockMvc`。
