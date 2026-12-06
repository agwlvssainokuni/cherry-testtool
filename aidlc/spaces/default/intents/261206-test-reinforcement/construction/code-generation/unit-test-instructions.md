# テスト実行手順: テストコード補強

## テストフレームワークと構成

- JUnit 5（JUnit Platform）を Gradle の `test` タスクで実行する（各モジュールの `build.gradle.kts` で `useJUnitPlatform()` 済み）。
- lib: `@SpringBootTest(classes = {TesttoolAutoConfiguration.class, ToolTester.class, TraceAspect.class})`、`@WebMvcTest` + `@MockitoBean`。テストタスクは Mockito の javaagent と GraalVM JS のオプション付きで動く（既存設定）。
- client/cli: `MockitoExtension` + `MockRestServiceServer`（実体の `TesttoolApiClient` を結び付ける既存方式）。
- client/webconsole: `@SpringBootTest` + `@AutoConfigureMockMvc`。今回、テスト用依存に WireMock を追加する（ダミー backend 用）。
- 前提: JDK 25（Gradle toolchain）。`:client:webconsole:test` は `processResources` 経由で frontend の npm ビルドを伴うため、Node.js/npm と `client/webconsole/frontend/vendor/make-you-chic-ui` の submodule 初期化が必要（既存の前提と同じ）。

## 実行コマンド（補強対象に限定）

各コマンドはリポジトリのルートで実行する。

lib:

```bash
./gradlew :lib:test --tests 'cherry.testtool.reflect.ReflectionResolverTest' --tests 'cherry.testtool.invoker.InvokerServiceTest' --tests 'cherry.testtool.stub.StubConfigLoaderTest' --tests 'cherry.testtool.web.TesttoolControllerTest'
```

client/cli:

```bash
./gradlew :client:cli:test --tests 'cherry.testtool.cli.service.StubConfigServiceTest'
```

client/webconsole:

```bash
./gradlew :client:webconsole:test --tests 'cherry.testtool.webconsole.GatewayRouteConfigTest' --tests 'cherry.testtool.webconsole.WebSecurityConfigAuthEnabledTest' --tests 'cherry.testtool.webconsole.WebSecurityConfigBcryptTest'
```

補強前のベースライン（Step 2）と補強後の確認（Step 11）は、対象3モジュールのテスト全体で行う:

```bash
./gradlew :lib:test :client:cli:test :client:webconsole:test
```

## 期待するカバレッジ

- カバレッジ計測（JaCoCo 等）は今回導入しない（Q4: A、C4）。行カバレッジの下限はない。
- 代わりに要件単位で確認する: FR1〜FR7 の各サブ要件に対応するテストが1件以上あり、補強対象の各クラスで正常系1件以上と異常系・境界2件以上がそろうこと（NFR3）。

## モック・スタブの方針

- lib の `TesttoolController` は既存どおり依存サービスを `@MockitoBean` でモックし、異常系は `thenThrow`（`ClassNotFoundException`、`ScriptException`）や空リストで再現する。登録内容は `ArgumentCaptor` で検証する。
- lib の `InvokerService`・`ReflectionResolver`・`StubConfigLoader` はモックを使わず、実 Bean と既存のテスト用 Bean `ToolTester` を対象にする。
- cli は `MockRestServiceServer` で送信リクエストのパラメータを照合する。
- webconsole の backend は WireMock をランダムポートで起動し、`backend.uri` をそこへ向ける。受信リクエストのヘッダは WireMock の検証機能で確認する。

## テストデータの扱い

- `StubConfigLoader` のテスト用スクリプトは `@TempDir` にテストごとに作り、テスト間で共有しない。ディレクトリ名は `cherry.testtool.ToolTester`。
- `StubRepository` はシングルトンのため、スタブを登録するテストは `@AfterEach` で全登録を解除する（既存の `StubRepositoryTest`・`StubAspectTest` と同じ）。
- 認証のパスワードやAPIキーはテスト専用のダミー値をテストコード内に書く（本番の秘密情報は使わない）。`{bcrypt}` ハッシュはテスト用ダミーパスワードから作った固定値とする。
