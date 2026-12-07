# client/cli モジュール PCL 一覧

JUnitテストから起こしたマトリクス型PCL（プログラムチェックリスト）です（モード: `JUNIT_TO_MATRIX`、作成日: 2026-12-06、同日テストコード補強を反映。2026-12-07 に優先度「中」と未確定だった付け漏れの補強を反映）。

| PCL | テストクラス | 列数 | 主な付け漏れ候補 |
| :--- | :--- | :---: | :--- |
| [RequestHeaderBuilder](RequestHeaderBuilder.md) | `RequestHeaderBuilderTest` | 11 | なし |
| [RootCommand](RootCommand.md) | `RootCommandTest` | 11 | なし（`@Value`による設定値の注入は未検証） |
| [ScriptFileScanner](ScriptFileScanner.md) | `ScriptFileScannerTest` | 10 | なし（深い階層のclassNameは今の挙動を固定、要確認） |
| [InvokeService](InvokeService.md) | `InvokeServiceTest` | 11 | なし（lib の200の例外情報を成功と数える挙動を固定、要確認） |
| [StubConfigService](StubConfigService.md) | `StubConfigServiceTest` | 11 | 複数ディレクトリ（put の"false"を成功と数える挙動を固定、要確認） |
| [CliCommands](CliCommands.md) | `InvokeCommandTest`、`StubConfigCommandTest`、`CliApplicationTest` | 24 | なし（Spring Beanとしての生成は未検証） |
| [BatchResult](BatchResult.md) | `BatchResultTest` | 4 | なし |

列数の合計: 82（2026-12-06 時点は5PCL・21列）。

## テストのない cli 本体クラス

- `client/TesttoolApiClient`・`ApiClientConfig`・`ApiClientFactory`: サービスのテストで間接的に使用（`TesttoolApiClient`のパラメータ・ヘッダのマッピングは、`InvokeServiceTest`・`StubConfigServiceTest`の送信内容の照合で確認。`ApiClientConfig`・`ApiClientFactory`はテストではモック・同等の組立てに置き換えている）
- `service/FileProcessingResult`・`scan/ScriptFileEntry`: 値を保持するだけのrecord（各テストで使用）

`CliApplication`、各サブコマンド（`InvokeCommand`・`StubConfigRegisterCommand`・`StubConfigClearCommand`・`StubConfigShowCommand`）、`BatchResult`は、2026-12-07 の補強でテストを作成しました（[CliCommands](CliCommands.md)、[BatchResult](BatchResult.md)）。`StubConfigCommand`のUsage表示は[RootCommand](RootCommand.md)で扱います。

## 2026-12-07 の補強で今の挙動を固定した事項

本体を変えずに、今の挙動を期待値としてテストで固定しました。変えるかどうかは別の作業で判断します（変える場合は該当するテストの期待値を変えることになります）。

- lib が HTTP 200 で返す例外情報YAMLを、`invoke`は成功として数える（[InvokeService](InvokeService.md) C11）
- lib の put が返す`"false"`（メソッド未検出）を、`stubconfig register`は成功として数える（[StubConfigService](StubConfigService.md) C11）
- クラス名ディレクトリの下にさらに階層があると、className は直接の親ディレクトリ名になる（[ScriptFileScanner](ScriptFileScanner.md) C10）
