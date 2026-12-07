# コード生成の結果: client/cli・client/webconsole の優先度「中」のテスト補強

## 概要

client/cli と client/webconsole の優先度「中」6件（M1〜M6）と、「中」か「低」か未確定だった6件のテストを補強しました。本体コード（`src/main`）と各 `build.gradle.kts` は変更していません（`git diff 7bae0e2..HEAD -- '*/src/main/*' '*build.gradle.kts'` が空）。テスト用依存も追加していません。PCLも補強後の状態に更新しました。

## テスト件数（`./gradlew :client:cli:test :client:webconsole:test --rerun`。失敗・スキップ 0）

| モジュール | 補強前（Step 2） | 補強後（Step 11） | 増分 |
| :--- | :---: | :---: | :---: |
| `:client:cli` | 21 | 81 | +60 |
| `:client:webconsole` | 21 | 52 | +31 |
| 合計 | 42 | 133 | +91 |

パラメータ化テストは1パターンを1件と数えています。補強対象の各クラスで、正常系1件以上と異常系・境界2件以上がそろっています（NFR3）。

## 作成・変更したファイル

新設:
- cli: `client/cli/src/test/java/cherry/testtool/cli/service/BatchResultTest.java`、`command/InvokeCommandTest.java`、`command/StubConfigCommandTest.java`、`command/TestCommandFactory.java`（テスト用の `CommandLine.IFactory`）、`CliApplicationTest.java`
- webconsole: `client/webconsole/src/test/java/cherry/testtool/webconsole/WebAuthPropertiesTest.java`、`SpaFallbackHttpTest.java`、`GatewayRouteConfigBackendDownTest.java`
- テスト用リソース: `client/webconsole/src/test/resources/spa-fallback-fixture/subdir/nested.txt`、`client/webconsole/src/test/resources/static/spa-fallback-static.txt`
- PCL: `docs/pcl/client/cli/CliCommands.md`、`docs/pcl/client/cli/BatchResult.md`、`docs/pcl/client/webconsole/WebAuthProperties.md`

変更:
- cli のテスト: `RequestHeaderBuilderTest`、`ScriptFileScannerTest`、`InvokeServiceTest`、`StubConfigServiceTest`、`RootCommandTest`
- webconsole のテスト: `SpaFallbackResourceResolverTest`、`WebSecurityConfigAuthEnabledTest`、`GatewayRouteConfigTest`
- PCL: `docs/pcl/README.md`、`docs/pcl/client/cli/{README,RequestHeaderBuilder,RootCommand,ScriptFileScanner,InvokeService,StubConfigService}.md`、`docs/pcl/client/webconsole/{README,SpaFallbackResourceResolver,WebSecurityConfig,GatewayRouteConfig}.md`

コミット（`main`、未 push）: `8bb2274`（Step 3）、`6949f25`（Step 4）、`4ec290e`（Step 5）、`73559af`（Step 6）、`7ed0d78`（Step 7）、`e7a9ef8`（Step 8）、`b422afd`（Step 9）、`a0873bd`（Step 10）、`27935bb`（Step 11）、`a446243`（Step 12）

## 今の挙動を期待値として固定したもの（本体は変えていない）

| 要件 | 確かめた挙動 |
| :--- | :--- |
| FR3.9 | lib が HTTP 200 で例外情報YAMLを返すと、cli は成功として数える（output はYAMLのまま、失敗件数0） |
| FR4.5 | put が 200 で `"false"` を返すと、成功として数える |
| FR6.4 | 上位ディレクトリを指す7通りのパス（`/../application.yml`、`/%2e%2e/…`、`/..%2f…` など）はすべて 400 で、本文に設定ファイルの内容は含まれない。`/application.yml` を直接要求すると 200 で index.html が返る |
| FR7.5 | `<クラス名>/sub/toBeStubbed1.js` の className は `sub` になる |
| FR11.2 | backend 停止時、組込みサーバでは 500（`application/json` の Spring 既定のエラー本文。例外名や接続先は含まない）。gateway のセキュリティヘッダは付かない。応答はおよそ 45ms で、長時間止まらない。MockMvc では `ServletException`（原因は `ConnectException`）になる |

## 主な判断

- **cli のコマンド層**: Spring を起動せず、モックのサービスを渡すテスト用の `CommandLine.IFactory`（`TestCommandFactory`）で `CommandLine` を実行しています。3つのテストクラスで共有しています。
- **backend 停止時の確認**: MockMvc はサーブレットコンテナのエラー処理を通らずステータスが得られないため、`GatewayRouteConfigBackendDownTest`（組込みサーバ、ランダムポート）を新設して実際の 500 を確認しました。停止中の backend には、空きポートを取って閉じたものを使っています。
- **既存テストへの小さな変更**（検証は弱めていません）: `InvokeServiceTest` のモック登録を `lenient()` にし、既存のインライン FQCN（`org.hamcrest.Matchers.hasSize`）を import に直しました。`RootCommandTest` に `MockitoExtension` を付けました。

## 計画からの差分

- `GatewayRouteConfigBackendDownTest` の新設（計画では `GatewayRouteConfigTest` への追加のみ）。理由は上記。
- テスト補助クラス `TestCommandFactory` の追加（計画に明記なし）。
- Step 1・2 の計画のチェックは Step 3 のコミットに含まれています。

## 実行していないテスト

- `./gradlew build` 全体（lib・demo を含む）は、このステージでは実行していません。Build and Test で確認します。

## 要確認事項（PCLに記録済み）

- 上位ディレクトリ参照の防御は、リソースハンドラより手前の層（Spring Security の `StrictHttpFirewall` と推定、未確認）が 400 で止めている。`SpaFallbackResourceResolver` を直接呼ぶと location の外のリソースを返す可能性がある（実装からの推測、未検証）。
- backend 停止時は 502/503 ではなく 500 で、gateway のセキュリティヘッダも付かない。
- lib が HTTP 200 で返す失敗を cli が成功と数える（前回から継続）。
- `ScriptFileScanner` の深い階層の className。
- `StubConfigService` の複数ディレクトリは要件外のため未テスト（PCL の `IN-2.6` は◯なし）。
