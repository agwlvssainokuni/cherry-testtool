# lib モジュール PCL 一覧

JUnitテストから起こしたマトリクス型PCL（プログラムチェックリスト）です（モード: `JUNIT_TO_MATRIX`、作成日: 2026-12-06、同日テストコード補強を反映）。

| PCL | テストクラス | 列数 | 主な付け漏れ候補 |
| :--- | :--- | :---: | :--- |
| [InvokerService](InvokerService.md) | `InvokerServiceTest` | 22 | beanNameが空文字、scriptが空文字・空白のみ |
| [ReflectionResolver](ReflectionResolver.md) | `ReflectionResolverTest` | 7 | Bean未登録クラス、`resolveBeanName(Class)` |
| [ScriptProcessor](ScriptProcessor.md) | `ScriptProcessorTest` | 7 | 評価エラー（ScriptException）・engineName=null |
| [StubRepository](StubRepository.md) | `StubRepositoryTest` | 3 | 登録内容の一致・上書き・未登録時のget |
| [StubAspect](StubAspect.md) | `StubAspectTest` | 6 | 引数を参照するスタブ・オーバーロードの片方だけ登録 |
| [StubConfigLoader](StubConfigLoader.md) | `StubConfigLoaderTest` | 7 | 走査・読込み中の`IOException` |
| [ApiKeyFilter](ApiKeyFilter.md) | `ApiKeyFilterTest` | 3 | 空文字・長さ違いのキー |
| [TesttoolController](TesttoolController.md) | `TesttoolControllerTest` | 18 | methodIndex範囲外（空リストで代表） |

## テストのない lib 本体クラス

次のクラスには直接のテストがなく、PCLもありません。

- `TesttoolAutoConfiguration`: Bean登録条件、Webコントローラの有効・無効、ApiKeyFilterの登録
- `stub/StubResolver`・`stub/StubInvocation`: `StubAspectTest`で間接的に検証（[StubAspect](StubAspect.md)を参照）
- `stub/StubInterceptor`: `@Deprecated`
- `util/ReflectionUtil`・`util/ToMapUtil`: 他クラスのテストで間接的に使用

`stub/StubConfigLoader`は、テストコード補強（2026-12-06）でテストとPCLを作成しました。
