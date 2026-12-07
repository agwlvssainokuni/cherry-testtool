# テスト実行手順: client/cli・client/webconsole の優先度「中」のテスト補強

## テストフレームワークと構成

- JUnit 5（JUnit Platform）を Gradle の `test` タスクで実行する。
- client/cli:
  - 素の JUnit（`BatchResult`、`RequestHeaderBuilder`、`ScriptFileScanner`）
  - `MockitoExtension` + `MockRestServiceServer`（`InvokeService`、`StubConfigService`。実体の `TesttoolApiClient` を結び付ける既存方式）
  - Picocli の `CommandLine` + Mockito（コマンド層、`CliApplication`）。Spring コンテキストは起動しない（制約 C3）
- client/webconsole: `@SpringBootTest` + `@AutoConfigureMockMvc`、ダミー backend に WireMock 3.13.2（平文 HTTP/2 は `http2PlainDisabled(true)` で無効化）。`WebAuthProperties` は素の JUnit。
- 前提: JDK 25（Gradle toolchain）。`:client:webconsole:test` は frontend の npm ビルドを伴うため、Node.js/npm と submodule の初期化が必要（既存の前提と同じ）。

## 実行コマンド（補強対象に限定）

リポジトリのルートで実行する。

client/cli:

```bash
./gradlew :client:cli:test --tests 'cherry.testtool.cli.service.BatchResultTest' --tests 'cherry.testtool.cli.client.RequestHeaderBuilderTest' --tests 'cherry.testtool.cli.scan.ScriptFileScannerTest' --tests 'cherry.testtool.cli.service.InvokeServiceTest' --tests 'cherry.testtool.cli.service.StubConfigServiceTest' --tests 'cherry.testtool.cli.command.*' --tests 'cherry.testtool.cli.CliApplicationTest'
```

client/webconsole:

```bash
./gradlew :client:webconsole:test --tests 'cherry.testtool.webconsole.WebAuthPropertiesTest' --tests 'cherry.testtool.webconsole.SpaFallback*' --tests 'cherry.testtool.webconsole.WebSecurityConfigAuthEnabledTest' --tests 'cherry.testtool.webconsole.GatewayRouteConfigTest'
```

補強前のベースライン（Step 2）と補強後の確認（Step 11）は、対象2モジュールのテスト全体で行う:

```bash
./gradlew :client:cli:test :client:webconsole:test --rerun
```

## 期待するカバレッジ

- カバレッジ計測（JaCoCo 等）は導入しない（制約 C4）。行カバレッジの下限はない。
- 要件単位で確認する: FR1〜FR12 の各サブ要件に対応するテストが1件以上あり、補強対象の各クラスで正常系1件以上と異常系・境界2件以上がそろうこと（NFR3）。

## モック・スタブの方針

- cli のコマンド層は `InvokeService`・`StubConfigService` を Mockito でモックし、各コマンドに渡す。渡された引数（接続先、basicAuth、ヘッダ一覧、ディレクトリ）を `ArgumentCaptor` 等で検証する。
- cli のサービスは既存どおり `MockRestServiceServer` で送信リクエストを照合し、エラー応答（`withServerError`、`withStatus(4xx)`、接続エラー相当の例外）を返して続行を確認する。
- webconsole の backend は WireMock をランダムポートで起動する。backend 停止は「使われていないポート」に `backend.uri` を向けて再現する。

## テストデータの扱い

- 既存テストが使うテスト用リソース（`client/cli/src/test/resources/{invokeservice,scriptfilescanner,stubconfigservice}/`）の内容は変えない。追加のケースは新しいディレクトリか `@TempDir` で作る。
- 標準出力・標準エラーを差し替えるテストは、`finally` で必ず元に戻す。
- 認証のパスワードやAPIキーはテスト専用のダミー値をテストコード内に書く。
