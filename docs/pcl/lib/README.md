# lib モジュール PCL 一覧

JUnitテストから起こしたマトリクス型PCL（プログラムチェックリスト）です（モード: `JUNIT_TO_MATRIX`、作成日: 2026-12-06）。

| PCL | テストクラス | 列数 | 主な付け漏れ候補 |
| :--- | :--- | :---: | :--- |
| [InvokerService](InvokerService.md) | `InvokerServiceTest` | 17 | クラス未検出・呼出し先の例外・methodIndex範囲外 |
| [ReflectionResolver](ReflectionResolver.md) | `ReflectionResolverTest` | 4 | オーバーロードの並び順の保証 |
| [ScriptProcessor](ScriptProcessor.md) | `ScriptProcessorTest` | 7 | 評価エラー（ScriptException）・engineName=null |
| [StubRepository](StubRepository.md) | `StubRepositoryTest` | 3 | 登録内容の一致・上書き・未登録時のget |
| [StubAspect](StubAspect.md) | `StubAspectTest` | 6 | 引数を参照するスタブ・オーバーロードの片方だけ登録 |
| [ApiKeyFilter](ApiKeyFilter.md) | `ApiKeyFilterTest` | 3 | 空文字・長さ違いのキー |
| [TesttoolController](TesttoolController.md) | `TesttoolControllerTest` | 7 | get/list/resolve/methodの本文、異常系全般 |

## テストのない lib 本体クラス

次のクラスには直接のテストがなく、PCLもありません。

- `TesttoolAutoConfiguration`: Bean登録条件、Webコントローラの有効・無効、ApiKeyFilterの登録
- `stub/StubConfigLoader`: ファイルからのスタブ設定の読み込み（ファイル名末尾のインデックスでのメソッド特定を含む）
- `stub/StubResolver`・`stub/StubInvocation`: `StubAspectTest`で間接的に検証（[StubAspect](StubAspect.md)を参照）
- `stub/StubInterceptor`: `@Deprecated`
- `util/ReflectionUtil`・`util/ToMapUtil`: 他クラスのテストで間接的に使用
