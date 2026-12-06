# client/cli モジュール PCL 一覧

JUnitテストから起こしたマトリクス型PCL（プログラムチェックリスト）です（モード: `JUNIT_TO_MATRIX`、作成日: 2026-12-06、同日テストコード補強を反映）。

| PCL | テストクラス | 列数 | 主な付け漏れ候補 |
| :--- | :--- | :---: | :--- |
| [RequestHeaderBuilder](RequestHeaderBuilder.md) | `RequestHeaderBuilderTest` | 6 | 値にコロンを含むヘッダ、basicAuthが空文字 |
| [RootCommand](RootCommand.md) | `RootCommandTest` | 4 | Picocliのオプション解析、サブコマンド未指定時のUsage |
| [ScriptFileScanner](ScriptFileScanner.md) | `ScriptFileScannerTest` | 5 | 存在しないディレクトリ、深い階層のclassName、ドット2つ以上 |
| [InvokeService](InvokeService.md) | `InvokeServiceTest` | 1 | 送信パラメータ・ヘッダ、methodIndex不正、接続エラー |
| [StubConfigService](StubConfigService.md) | `StubConfigServiceTest` | 5 | methodIndex不正、複数ファイル、4xx・接続エラー |

## テストのない cli 本体クラス

- `CliApplication`: Picocliの実行結果を終了コードにする（BR3）
- `command/InvokeCommand`・`StubConfigCommand`・`StubConfigRegisterCommand`・`StubConfigClearCommand`・`StubConfigShowCommand`: 失敗件数0なら0、それ以外は1を返す。DIR引数は1件以上必須
- `client/TesttoolApiClient`・`ApiClientConfig`・`ApiClientFactory`: サービスのテストで間接的に使用（パラメータのマッピングは未検証）
- `service/BatchResult`・`FileProcessingResult`: サービスのテストで間接的に使用
