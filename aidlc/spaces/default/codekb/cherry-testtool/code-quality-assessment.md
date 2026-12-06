# Code Quality Assessment

本評価は 2026-12-06 時点の静的読解による(テスト・ビルドは実行していない)。テストの条件単位の抜け漏れは `docs/pcl/` のマトリクス型PCLに詳しく、本書はモジュール・クラス単位の現状を記す。

## 1. テストの現状(総括)

| モジュール | テストクラス数 | テスト数 | 方式 | PCL |
| :--- | :---: | :---: | :--- | :--- |
| lib | 7(+補助4) | 34 | `@SpringBootTest`(実Bean、`ToolTester` を対象)、`@WebMvcTest` + `@MockitoBean`、素の JUnit | `docs/pcl/lib/`(7件・47列) |
| client/cli | 5 | 19 | 素の JUnit、`MockitoExtension` + `MockRestServiceServer`、`@TempDir` 等 | `docs/pcl/client/cli/`(5件・19列) |
| client/webconsole | 4 | 8 | `@SpringBootTest` + `@AutoConfigureMockMvc`、素の JUnit | `docs/pcl/client/webconsole/`(3件・7列) |
| demo | 3 | 3 | `@SpringBootTest` + `@AutoConfigureMockMvc` | 未作成 |
| frontend | 9ファイル | 32 | Vitest + Testing Library(jsdom) | 対象外 |
| e2e | 6 spec | 16 | Playwright(実プロセス起動、APIキー無し/有りの2回) | 対象外 |

- カバレッジ計測: **なし**(JaCoCo 等の設定がなく、行カバレッジは不明)。
- CI 実行: `./gradlew build` で全 JUnit、続けて e2e を実行。**frontend の Vitest と lint は CI で実行されない**。

## 2. クラス別のテスト状況(Java)

凡例: ◎ 専用テストあり / ○ 専用テストはあるが薄い / △ 他テストで間接的に通過 / × なし

### lib

| クラス | 状況 | テスト | 主な不足(詳細は PCL) |
| :--- | :---: | :--- | :--- |
| `InvokerService` | ◎ | `InvokerServiceTest`(10) | クラス未検出、呼出し先の例外、スクリプトエラー、`methodIndex` 範囲外 |
| `ScriptProcessor` | ◎ | `ScriptProcessorTest`(7) | 評価エラー(`ScriptException`)、`engineName=null` |
| `TesttoolController` | ○ | `TesttoolControllerTest`(7、サービスはモック) | get/list/resolve/method の応答本文、異常系全般 |
| `ReflectionResolver` | ○ | `ReflectionResolverTest`(4) | オーバーロードの並び順の保証 |
| `ApiKeyFilter` | ○ | `ApiKeyFilterTest`(3) | 空文字・長さ違いのキー |
| `StubRepository` | ○ | `StubRepositoryTest`(1) | 登録内容の一致、上書き、未登録時の `get` |
| `StubResolver` / `StubInvocation` | △ | `StubAspectTest`(2)経由 | 引数参照スクリプト、例外の cause 展開、`MethodInvocation` 版 |
| `StubConfigLoader` | × | なし | ファイル名からのメソッド特定、数値でないインデックスで全体中断、クラス未検出のスキップ(demo `StubAutoLoadRunnerTest` で正常系1件のみ間接) |
| `TesttoolAutoConfiguration` | △ | 各 `@SpringBootTest` で読み込み | Web 無効時・`cherry.testtool.web.enabled=false`・API キー設定時の Bean 登録条件 |
| `ToMapUtil` | △ | `InvokerServiceTest` 経由 | `maxDepth` 打ち切り、cause の入れ子 |
| `ReflectionUtil` | △ | ほぼ未通過(コントローラテストはモック) | 各フラグの組合せ |
| `StubInterceptor` | × | なし | `@Deprecated`。テスト対象外とするか削除の判断が必要 |

### client/cli

| クラス | 状況 | テスト | 主な不足 |
| :--- | :---: | :--- | :--- |
| `RequestHeaderBuilder` | ◎ | `RequestHeaderBuilderTest`(6) | 値にコロンを含むヘッダ、`basicAuth` 空文字 |
| `ScriptFileScanner` | ◎ | `ScriptFileScannerTest`(5) | 存在しないディレクトリ、ドット2つ以上 |
| `RootCommand` | ○ | `RootCommandTest`(4、`effectiveHeaders` 中心) | Picocli のオプション解析、サブコマンド未指定時の Usage |
| `StubConfigService` | ○ | `StubConfigServiceTest`(3) | テスト名に反して送信 script の中身を検証していない |
| `InvokeService` | ○ | `InvokeServiceTest`(1) | 送信パラメータ・ヘッダ、`methodIndex` 不正、接続エラー、ディレクトリ不在 |
| `CliApplication` | × | なし | Picocli 結果を終了コードにする |
| `InvokeCommand`, `StubConfigCommand`, `StubConfigRegisterCommand`, `StubConfigClearCommand`, `StubConfigShowCommand` | × | なし(e2e `cli.spec.ts` で一部) | 失敗0件→0、それ以外→1、DIR 必須 |
| `TesttoolApiClient`, `ApiClientConfig`, `ApiClientFactory` | △ | サービステスト経由 | パラメータ名のマッピング |
| `BatchResult`, `FileProcessingResult`, `ScriptFileEntry` | △ | サービステスト経由 | `failureCount` の境界 |

### client/webconsole

| クラス | 状況 | テスト | 主な不足 |
| :--- | :---: | :--- | :--- |
| `WebSecurityConfig` | ○ | `WebSecurityConfigAuthDisabledTest`(1)、`WebSecurityConfigAuthEnabledTest`(4) | `{bcrypt}` パスワード、`/testtool/**` への認証、CSRF 無効 |
| `SpaFallbackResourceResolver` | ○ | `SpaFallbackResourceResolverTest`(2) | HTTP 経由のフォールバック、上位ディレクトリ参照 |
| `GatewayRouteConfig` | × | なし(e2e `webconsole-api.spec.ts` でヘッダ付与のみ) | プロキシ対象の限定、API キーの自動付与/非付与、セキュリティヘッダ、`Vary` 重複排除 |
| `WebConfig` | △ | なし | SPA 配信のリソースハンドラ |
| `WebAuthProperties` | △ | 認証無効テスト経由 | `users=null` → 空リスト |
| `WebconsoleApplication` | △ | `WebconsoleApplicationTests`(contextLoads) | — |

### demo

| クラス | 状況 | テスト | 主な不足 |
| :--- | :---: | :--- | :--- |
| `SampleController` | ○ | `SampleControllerTest`(1、`stubbed1/int` のみ) | `stubbed1/decimal`, `stubbed2` |
| `StubAutoLoadRunner` | ○ | `StubAutoLoadRunnerTest`(1) | 無効時に登録されないこと |
| `SampleService`, `aspect/StubAspect`, `aspect/TraceAspect` | △ | コントローラ経由 | — |
| `DemoApplication` | △ | `DemoApplicationTests`(contextLoads) | — |

demo はリファレンス実装のため、補強の優先度は lib・cli・webconsole より低い。

## 3. 補強を優先したい部位(PCLからの要約)

`docs/pcl/README.md` の「補強を優先したいテスト」(優先度・高)と一致する。

1. lib `StubConfigLoader`(テストなし)
2. lib `ReflectionResolver`(並び順の保証。複数モジュールの前提)
3. lib `TesttoolController`(応答本文と異常系)
4. lib `InvokerService`(異常系)
5. client/webconsole `GatewayRouteConfig`(JUnit なし)
6. client/cli `StubConfigService`(送信内容の検証漏れ)
7. client/webconsole `WebSecurityConfig`(`{bcrypt}`、`/testtool/**`)

テスト追加の前に仕様判断が要る事項(`docs/pcl/README.md` の「モジュールをまたぐ要確認事項」): lib が失敗を HTTP 200 で返す扱い、ファイル名規約違反の扱いの不一致、オーバーロード順序、API キーのヘッダ名変更時の整合。

## 4. テストコード自体の品質

| 観点 | 評価 | 根拠 |
| :--- | :---: | :--- |
| 命名 | fair | `testXxx` と `testInvoke_NORMAL2_NullArgs` 形式が混在。テスト名と検証内容のずれが1件(`StubConfigServiceTest`) |
| 独立性 | fair | `StubRepository` はシングルトンで、demo テストは `@AfterEach` で全解除している。lib のスタブ系テストは状態を引き継ぐ構成あり |
| 決定性 | fair | `InvokerServiceTest#testMethodIndex` 等がオーバーロード順を実行時に判定して分岐しており、順序保証の検証になっていない |
| 構成 | fair | lib の複数テストクラスがテストクラス自身に `@SpringBootApplication()` を付与。`@WebMvcTest` 用に `web/TestApplication` を別途用意 |
| 異常系 | poor | 各モジュールとも正常系中心。phase rule(正常系 + 2件以上の異常/境界)を満たさないクラスが多い |

## 5. 静的品質・CI・ドキュメント

| 観点 | 評価 | 内容 |
| :--- | :---: | :--- |
| 命名・可読性 | good | 責務が明確なクラス名、日本語 Javadoc が充実 |
| 関数サイズ | good | 大半が30行以内。`TesttoolController#getStubConfig`、`InvokerService#invoke` がやや長い |
| エラー処理 | fair | テストツールとして例外を結果に含める方針は明示。一方 `StubConfigLoader` は `NumberFormatException` 未処理、frontend `api/*.ts` は `response.ok` 未確認 |
| 重複 | fair | cli `InvokeService` と `StubConfigService` の走査・1件処理が類似。`TesttoolController` のメソッド解決が3箇所で重複 |
| デッドコード | fair | `StubInterceptor`(@Deprecated)が残存 |
| Linting | fair | frontend は oxlint/ESLint/Stylelint/Prettier。Java はビルド組込みのリンタ・フォーマッタなし |
| CI/CD | fair | e2e ワークフローのみ。JUnit は `./gradlew build` 内で実行。カバレッジ・frontend テストは未実行 |
| ドキュメント | good | ルート・各モジュール README、`docs/pcl/`。ただしルート README の `aidlc-docs/` 記載は `.obsolete/` 移動後の実体と不一致 |

## 6. 技術的負債の一覧

| 項目 | 場所 |
| :--- | :--- |
| TODO/FIXME/HACK | 0件 |
| `@SuppressWarnings("unchecked")` | `lib/src/main/java/cherry/testtool/script/ScriptProcessor.java` |
| `@Deprecated` クラスの残存 | `lib/src/main/java/cherry/testtool/stub/StubInterceptor.java` |
| 非スレッドセーフな共有状態 | `lib/src/main/java/cherry/testtool/stub/StubRepository.java`(`HashMap`) |
| 失敗を HTTP 200 で返す・HTTP メソッド未限定 | `lib/src/main/java/cherry/testtool/web/TesttoolController.java` |
| ファイル名規約違反時の挙動不一致 | lib `StubConfigLoader` と cli `ScriptFileScanner` |
| カバレッジ計測なし | 全 Java モジュール |
| frontend テストが CI 外 | `.github/workflows/e2e.yml` |
