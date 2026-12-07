# Code Quality Assessment

本評価は 2026-12-07 時点(コミット `3555e5e`)の静的読解による(テスト・ビルドは実行していない)。テスト件数は `@Test` の数を集計した値で、前回 intent(test-reinforcement)の Build and Test の記録「全105件成功」と一致する。条件単位の抜け漏れは `docs/pcl/` のマトリクス型PCLに詳しく、本書はモジュール・クラス単位の現状と、補強候補の整理を記す。

## 1. テストの現状(総括)

| モジュール | テストクラス数 | テスト数 | 前回(12-06)比 | 方式 | PCL |
| :--- | :---: | :---: | :---: | :--- | :--- |
| lib | 8(+補助4) | 60 | +1クラス・+26 | `@SpringBootTest`(実Bean、`ToolTester` を対象)、`@WebMvcTest` + `@MockitoBean`、素の JUnit(`@TempDir`) | `docs/pcl/lib/`(8件・73列) |
| client/cli | 5 | 21 | +2 | 素の JUnit、`MockitoExtension` + `MockRestServiceServer` | `docs/pcl/client/cli/`(5件・21列) |
| client/webconsole | 6 | 21 | +2クラス・+13 | `@SpringBootTest` + `@AutoConfigureMockMvc`(一部 WireMock の backend)、素の JUnit | `docs/pcl/client/webconsole/`(3件・20列) |
| demo | 3 | 3 | ±0 | `@SpringBootTest` + `@AutoConfigureMockMvc` | 未作成 |
| frontend | 9ファイル | 32 | ±0 | Vitest + Testing Library(jsdom) | 対象外 |
| e2e | 6 spec | 16 | ±0 | Playwright(実プロセス起動、APIキー無し/有りの2回) | 対象外 |

- JUnit 合計: 105件(lib 60、cli 21、webconsole 21、demo 3)。
- カバレッジ計測: **なし**(JaCoCo 等の設定がなく、行カバレッジは不明)。
- CI 実行: `./gradlew build` で全 JUnit、続けて e2e を実行。**frontend の Vitest と lint は CI で実行されない**。
- 前回の補強は本体コード(`src/main/`)を変えず、テストと `docs/pcl/` のみを変更している。

## 2. クラス別のテスト状況(Java)

凡例: ◎ 専用テストで正常系と異常系を確認 / ○ 専用テストはあるが薄い / △ 他テストで間接的に通過 / × なし

### client/cli

| クラス | 状況 | テスト(件数) | 主な不足(PCLの行ID) |
| :--- | :---: | :--- | :--- |
| `StubConfigService` | ◎ | `StubConfigServiceTest`(5) | methodIndex不正(`IN-2.2`)、複数ファイル(`IN-2.4`)、4xx・接続エラー(`IN-3.5`)とエラー後の続行(`OU-1.4`)、show の空行(`OU-3.3`) |
| `RequestHeaderBuilder` | ◎ | `RequestHeaderBuilderTest`(6) | basicAuth 空文字・空白(`IN-1.3`)、非ASCII(`IN-1.4`)、値にコロンを含む(`IN-2.6`/`OU-2.5`)、同名ヘッダの複数指定(`IN-2.7`/`OU-2.6`)。C02 は名前側の trim を確認していない |
| `ScriptFileScanner` | ◎ | `ScriptFileScannerTest`(5) | 存在しないディレクトリ(`IN-1.3`/`OU-4.1`)、`*.js` なし(`IN-1.4`/`OU-1.3`)、深い階層(`IN-1.5`、要確認)、ドット2つ以上(`IN-2.5`)、負の数値(`IN-2.6`) |
| `RootCommand` | ○ | `RootCommandTest`(4、`effectiveHeaders()` のみ) | APIキー空白のみ(`IN-1.3`)、ヘッダ名変更(`IN-3.2`)、サブコマンド未指定で Usage + `USAGE`(`IN-4.1`/`OU-3.1`)、`--url` 既定値(`IN-4.2`/`OU-3.2`)、INHERIT(`IN-4.3`/`OU-3.3`) |
| `InvokeService` | ○ | `InvokeServiceTest`(1) | 送信パラメータ(`OU-2.2`)、認証・ヘッダの送信(`IN-4.2`/`OU-2.3`)、methodIndex不正で API 未呼出し(`IN-2.2`/`OU-2.4`)、接続エラー(`IN-3.3`)、存在しないディレクトリ(`IN-1.3`/`OU-3.1`)、複数ディレクトリ(`IN-1.2`)、どのファイルが失敗したか(`OU-1.3`)、標準出力(`OU-4.1`) |
| `CliApplication` | × | なし | Picocli の結果を `ExitCodeGenerator` で返す(BR3) |
| `InvokeCommand`, `StubConfigRegisterCommand`, `StubConfigClearCommand`, `StubConfigShowCommand` | × | なし(e2e `cli.spec.ts` で正常系のみ) | 失敗0件→0、1件以上→1、DIR 必須(`arity = "1..*"`) |
| `StubConfigCommand` | × | なし | サブサブコマンド未指定で Usage + `USAGE` |
| `TesttoolApiClient`, `ApiClientConfig`, `ApiClientFactory` | △ | サービステスト経由(`ApiClientFactory` はモック) | パラメータ名のマッピング(StubConfigServiceTest では照合済み、invoke は未照合) |
| `BatchResult`, `FileProcessingResult`, `ScriptFileEntry` | △ | サービステスト経由 | `failureCount` の境界(0件・全件失敗) |

### client/webconsole

| クラス | 状況 | テスト(件数) | 主な不足(PCLの行ID) |
| :--- | :---: | :--- | :--- |
| `WebSecurityConfig` | ◎ | `WebSecurityConfigAuthDisabledTest`(1)、`WebSecurityConfigAuthEnabledTest`(6)、`WebSecurityConfigBcryptTest`(3) | 存在しないユーザー(`IN-2.5`)、他ユーザーのパスワード(`IN-2.6`)、`WWW-Authenticate: Basic`(`OU-2.1`)、STATELESS(`OU-2.2`) |
| `GatewayRouteConfig` | ◎ | `GatewayRouteConfigTest`(8、うち `@Nested ApiKeyConfigured` 2) | APIキーのヘッダ名変更(`IN-2.3`)、backend 停止時(`IN-3.3`/`OU-4.1`、期待ステータスが要確認) |
| `SpaFallbackResourceResolver` | ○ | `SpaFallbackResourceResolverTest`(2、`getResource` 直接呼出し) | 読めないリソース(`IN-1.3`)、HTTP 経由で SPA ルートに index.html(`IN-2.2`/`OU-2.1`)、`/testtool/**` が来ない(`OU-2.2`)、上位ディレクトリ参照(`IN-1.4`/`OU-1.3`、要確認) |
| `WebConfig` | △ | なし(`WebSecurityConfig*Test` の `GET /` が200になることで間接) | SPA 配信のリソースハンドラ(HTTP 経由の SPA テストで扱う想定) |
| `WebAuthProperties` | △ | 認証無効テスト経由 | `users=null` → 空リスト |
| `WebconsoleApplication` | △ | `WebconsoleApplicationTests`(contextLoads) | — |

### lib(参考。今回の補強対象外)

| クラス | 状況 | テスト(件数) | 主な不足 |
| :--- | :---: | :--- | :--- |
| `InvokerService` | ◎ | `InvokerServiceTest`(15) | beanName 空文字、script 空文字・空白 |
| `TesttoolController` | ◎ | `TesttoolControllerTest`(18、サービスはモック) | methodIndex 範囲外(空リストで代表) |
| `ReflectionResolver` | ◎ | `ReflectionResolverTest`(7) | Bean 未登録クラス、`resolveBeanName(Class)` |
| `ScriptProcessor` | ◎ | `ScriptProcessorTest`(7) | 評価エラー(`ScriptException`)、`engineName=null` |
| `StubConfigLoader` | ◎ | `StubConfigLoaderTest`(7) | 走査・読込み中の `IOException` |
| `ApiKeyFilter` | ○ | `ApiKeyFilterTest`(3) | 空文字・長さ違いのキー |
| `StubRepository` | ○ | `StubRepositoryTest`(1) | 登録内容の一致、上書き、未登録時の `get` |
| `StubResolver` / `StubInvocation` | △ | `StubAspectTest`(2)経由 | 引数参照スクリプト、オーバーロードの片方だけ登録 |
| `TesttoolAutoConfiguration` | △ | 各 `@SpringBootTest` で読み込み | Bean 登録条件 |
| `ToMapUtil` / `ReflectionUtil` | △ | 他テスト経由 | `maxDepth` 打ち切り、各フラグの組合せ |
| `StubInterceptor` | × | なし | `@Deprecated` |

### demo(参考)

`SampleController` ○(1、`stubbed1/int` のみ)、`StubAutoLoadRunner` ○(1)、`SampleService`・`aspect/*` △、`DemoApplication` △。demo はリファレンス実装のため補強の優先度は低い。

## 3. 補強候補の優先度(client/cli・client/webconsole)

### 3.1 優先度の出典

- 優先度「高」7件は `docs/pcl/README.md` の表にあり、前回 intent ですべて補強済み(lib 4件、cli `StubConfigService`、webconsole `GatewayRouteConfig`・`WebSecurityConfig`)。
- **「中」「低」は `docs/pcl/` に表がない**。`docs/pcl/README.md` は「中・低の候補は各モジュールの一覧と、各PCLの変換メモを参照」とするのみ。
- 明示的なグルーピングは前回 intent の要件分析の質問(`aidlc/spaces/default/intents/261206-test-reinforcement/inception/requirements-analysis/requirements-analysis-questions.md`)にあり、「中」= cli のコマンドと終了コード、各サービスの異常系、`RequestHeaderBuilder` のコロンを含む値、`SpaFallbackResourceResolver` の HTTP 経由確認(lib の `ScriptProcessor`・`StubRepository` の異常系も含む)、「低」= `ApiKeyFilter` の空文字・長さ違い、`TesttoolAutoConfiguration` の登録条件など、としている。
- 以下はこのグルーピングに、PCL の付け漏れ行を対応付けたもの。

### 3.2 優先度「中」(グルーピングで明示されているもの)

| # | モジュール | 対象 | 内容 | PCL の行 | テストの組み方の目安 |
| :---: | :--- | :--- | :--- | :--- | :--- |
| M1 | cli | `InvokeCommand`、`StubConfigRegisterCommand`・`ClearCommand`・`ShowCommand`、`CliApplication` | 失敗0件で0、1件以上で1。DIR 未指定はエラー | `docs/pcl/client/cli/README.md`「テストのない cli 本体クラス」 | サービスをモックし、Picocli の `CommandLine` を通して実行(PCL なし、新設) |
| M2 | cli | `RootCommand`、`StubConfigCommand` | サブコマンド未指定で Usage を標準エラーへ出し `USAGE`。`--url` 既定値、共通オプションの INHERIT | `RootCommand.md` `IN-4.1`〜`IN-4.3` / `OU-3.1`〜`OU-3.3` | 同上 |
| M3 | cli | `InvokeService` | 送信パラメータとヘッダ、methodIndex 不正で API を呼ばず失敗、接続エラーを失敗として続行、存在しないディレクトリで API 呼出し前に例外、複数ディレクトリ、どのファイルが失敗したか | `InvokeService.md` `IN-1.2`・`IN-1.3`・`IN-2.2`・`IN-3.3`・`IN-4.2`、`OU-1.3`・`OU-2.2`〜`OU-2.4`・`OU-3.1`・`OU-4.1` | `StubConfigServiceTest` と同じ構成(クエリパラメータのデコード照合)に揃える |
| M4 | cli | `StubConfigService` | methodIndex 不正、複数ファイル、4xx・接続エラーとエラー後の続行、show の空行 | `StubConfigService.md` `IN-2.2`・`IN-2.4`・`IN-3.5`、`OU-1.4`・`OU-3.3` | テスト用リソースの追加(ファイル2件以上、`.bad.js`) |
| M5 | cli | `RequestHeaderBuilder` | 値にコロンを含むヘッダ(最初の `:` で分割)。あわせて同名ヘッダの複数指定、basicAuth 空文字・空白、非ASCII | `RequestHeaderBuilder.md` `IN-1.3`・`IN-1.4`・`IN-2.6`・`IN-2.7`、`OU-2.5`・`OU-2.6` | 素の JUnit |
| M6 | webconsole | `SpaFallbackResourceResolver`(+ `WebConfig`) | HTTP 経由で SPA ルート(例 `/stubconfig`)に index.html が返る、`/testtool/**` はリゾルバに来ない、読めないリソースのフォールバック | `SpaFallbackResourceResolver.md` `IN-1.3`・`IN-2.2`、`OU-2.1`・`OU-2.2` | `@SpringBootTest` + MockMvc(`src/test/resources/static/index.html` を利用) |

### 3.3 「中」か「低」かが文書上未確定のもの(要件分析で確認したい)

| # | モジュール | 対象 | 内容 | PCL の行 | 備考 |
| :---: | :--- | :--- | :--- | :--- | :--- |
| Q1 | cli | `ScriptFileScanner` | 存在しないディレクトリ、`*.js` なし、ドット2つ以上、負の数値 | `ScriptFileScanner.md` `IN-1.3`・`IN-1.4`・`IN-2.5`・`IN-2.6`、`OU-1.3`・`OU-4.1` | cli 一覧の「主な付け漏れ候補」。深い階層(`IN-1.5`)は要確認 |
| Q2 | cli | `RootCommand` | APIキーが空白のみ、APIキーヘッダ名の変更 | `RootCommand.md` `IN-1.3`・`IN-3.2` | ヘッダ名変更はモジュールをまたぐ要確認事項「APIキーの扱い」と関係 |
| Q3 | webconsole | `WebSecurityConfig` | 存在しないユーザー、他ユーザーのパスワード、`WWW-Authenticate: Basic`、STATELESS | `WebSecurityConfig.md` `IN-2.5`・`IN-2.6`、`OU-2.1`・`OU-2.2` | 前回 intent の code-summary で「中・低」として意図的に残した項目 |
| Q4 | webconsole | `GatewayRouteConfig` | APIキーのヘッダ名変更、backend 停止時の応答 | `GatewayRouteConfig.md` `IN-2.3`・`IN-3.3`、`OU-4.1` | backend 停止時は期待ステータスが要確認 |
| Q5 | webconsole | `WebAuthProperties` | `users=null` を空リストにする | `docs/pcl/client/webconsole/README.md` | 素の JUnit で書ける |
| Q6 | cli | `BatchResult` | `failureCount` の境界(0件・全件失敗) | `docs/pcl/client/cli/README.md` | 素の JUnit で書ける |

### 3.4 期待値の決定が要る `[要確認]` 事項(テスト化の前提)

- lib が HTTP 200 で返す失敗(put の `"false"`、invoke の例外情報YAML)を cli が成功として数え、終了コードが0になる(`InvokeService.md` `IN-3.4`、`StubConfigService.md` `IN-3.3`)。前回は「今の挙動をテストで固定する」方針だった。
- `SpaFallbackResourceResolver` の上位ディレクトリ参照(`/../application.yml`、`%2e%2e/`)で設定ファイルが返らないことを HTTP 経由で確認するか(`IN-1.4`/`OU-1.3`)。
- backend 停止時に webconsole が返すステータス(`GatewayRouteConfig.md` `OU-4.1`)。
- `ScriptFileScanner` の深い階層で className が直接の親ディレクトリ名になる挙動を仕様とするか(`IN-1.5`)。
- backend で h2c を有効にしたときの転送(WireMock では `http2PlainDisabled(true)` で回避)。

## 4. テストコード自体の品質

| 観点 | 評価 | 根拠 |
| :--- | :---: | :--- |
| 命名 | fair → good | 前回の補強で `testXxx_条件_期待` 形式が主流に。`StubConfigServiceTest` のテスト名と検証内容のずれは解消済み。`RequestHeaderBuilderTest` C02 は名前と検証範囲がずれたまま |
| 独立性 | fair | `StubRepository` はシングルトンで、demo テストは `@AfterEach` で全解除。webconsole の WireMock は static 起動で、`@BeforeEach` の `resetAll()` と `@AfterAll` の `stop()` で整理している |
| 決定性 | good | 前回の補強で `InvokerServiceTest` のオーバーロード指定を固定インデックス化。`ReflectionResolverTest` で並び順を固定 |
| 構成 | fair | lib の複数テストクラスがテストクラス自身に `@SpringBootApplication()` を付与。cli のサービステストは `ApiClientFactory` をモックして実体の HTTP クライアントを返す(`lenient()` を使用) |
| 異常系 | fair | 「高」7クラスは正常系 + 2件以上の異常/境界を満たした。cli の `InvokeService`・`RootCommand`・コマンド層、webconsole の `SpaFallbackResourceResolver` は未達 |

## 5. 静的品質・CI・ドキュメント

| 観点 | 評価 | 内容 |
| :--- | :---: | :--- |
| 命名・可読性 | good | 責務が明確なクラス名、日本語 Javadoc が充実 |
| 関数サイズ | good | 大半が30行以内。`TesttoolController#getStubConfig`、`InvokerService#invoke` がやや長い |
| エラー処理 | fair | テストツールとして例外を結果に含める方針は明示。一方 `StubConfigLoader` は `NumberFormatException` 未処理、frontend `api/*.ts` は `response.ok` 未確認、cli は 200 応答の中身を見ない |
| 重複 | fair | cli `InvokeService` と `StubConfigService` の走査・1件処理が類似。`TesttoolController` のメソッド解決が3箇所で重複 |
| デッドコード | fair | `StubInterceptor`(@Deprecated)が残存 |
| Linting | fair | frontend は oxlint/ESLint/Stylelint/Prettier。Java はビルド組込みのリンタ・フォーマッタなし |
| CI/CD | fair | e2e ワークフローのみ。JUnit は `./gradlew build` 内で実行。カバレッジ・frontend テストは未実行 |
| ドキュメント | good | ルート・各モジュール README、`docs/pcl/`(補強の反映済み)。ただしルート README の `aidlc-docs/` 記載は `.obsolete/` 移動後の実体と不一致 |

## 6. 技術的負債の一覧

| 項目 | 場所 |
| :--- | :--- |
| TODO/FIXME/HACK | 0件 |
| `@SuppressWarnings("unchecked")` | `lib/src/main/java/cherry/testtool/script/ScriptProcessor.java` |
| `@Deprecated` クラスの残存 | `lib/src/main/java/cherry/testtool/stub/StubInterceptor.java` |
| 非スレッドセーフな共有状態 | `lib/src/main/java/cherry/testtool/stub/StubRepository.java`(`HashMap`) |
| 失敗を HTTP 200 で返す・HTTP メソッド未限定 | `lib/src/main/java/cherry/testtool/web/TesttoolController.java` |
| 200 応答の中身を見ずに成功と数える | `client/cli/src/main/java/cherry/testtool/cli/service/InvokeService.java`、`StubConfigService.java` |
| ファイル名規約違反時の挙動不一致 | lib `StubConfigLoader` と cli `ScriptFileScanner` |
| 親クラスの location 確認を通らないリゾルバ | `client/webconsole/src/main/java/cherry/testtool/webconsole/SpaFallbackResourceResolver.java` |
| カバレッジ計測なし | 全 Java モジュール |
| frontend テストが CI 外 | `.github/workflows/e2e.yml` |
