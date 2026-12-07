# PCL（プログラムチェックリスト）

既存のJUnitテストから起こしたマトリクス型PCLです。テストが確認している条件と期待結果を一覧にし、テストの抜け漏れを見えるようにすることが目的です（モード: `JUNIT_TO_MATRIX`、作成日: 2026-12-06）。

同日、優先度「高」の7箇所についてテストコードを補強し、各PCLに列を追加しました（本体コードは変更していません）。

2026-12-07、client/cli と client/webconsole の優先度「中」の6件と、「中」か「低」か未確定だった6件についてテストコードを補強し、各PCLに列を追加しました。テストを新設したクラスにはPCLを新設しました（本体コードは変更していません）。

## モジュール別の一覧

| モジュール | 一覧 | PCL数 | 列数（合計） | テストのない主なクラス |
| :--- | :--- | :---: | :---: | :--- |
| lib | [lib/README.md](lib/README.md) | 8 | 73 | `TesttoolAutoConfiguration` |
| client/cli | [client/cli/README.md](client/cli/README.md) | 7 | 82 | `TesttoolApiClient`・`ApiClientConfig`・`ApiClientFactory`（サービスのテストで間接的に使用） |
| client/webconsole | [client/webconsole/README.md](client/webconsole/README.md) | 4 | 52 | `WebConfig`（HTTP経由のテストで間接的に使用） |

demo モジュールのPCLは未作成です。

## PCLの読み方

各PCLは次の4つで構成しています。

1. **マトリクス型PCL**: 縦軸に条件（`IN`）と確認事項（`OU`）を階層で並べ、横軸の各列（`C01`, `C02`...）が1件のチェック項目です。
   - 列のなかで◯の付いた `IN` が前提・入力、◯の付いた `OU` が期待結果です。
   - ◯は末端の行にだけ付け、見出しの行（太字）は空欄にしています。
   - **◯が1つもない行は、Javadocや実装から読み取れるのにテストがない条件・確認事項です。**抜け漏れの候補として残しています。
2. **列とJUnitテストの対応表**: 各列がどのテストメソッド（必要に応じてその中のどのassert）に当たるかを示します。
3. **変換メモ**: テスト未作成の行、テスト名と検証内容のずれ、他クラスとの分担、`[要確認]`事項を記載しています。

列の分け方は次のとおりです。
- 1つのテストに独立した入力パターンが複数ある場合は、パターンごとに列を分けています。
- 「登録前 → 登録 → 解除」のように前の状態を引き継ぐテストは、状態ごとに列を分け、対応表にその旨を書いています。
- 補強で列を足したときは、既存の列IDを変えずに末尾へ追加しています。行を足したときは、各PCLの変換メモに記録しています。

## 補強を優先したいテスト

| 優先度 | モジュール | 対象 | 内容 | 状況 |
| :---: | :--- | :--- | :--- | :--- |
| 高 | lib | `StubConfigLoader` | テストなし。ファイル名からのメソッド特定、数値でないインデックスで読み込み全体が止まる挙動 | 補強済み（テスト新設、7列） |
| 高 | lib | `ReflectionResolver` | オーバーロードの並び順の保証（methodIndex指定の前提）が未検証 | 補強済み（+3列） |
| 高 | lib | `TesttoolController` | get / list / resolve/method の本文と、異常系全般が未検証 | 補強済み（+11列、既存3列の検証を強化） |
| 高 | lib | `InvokerService` | クラス未検出・呼出し先の例外・スクリプトエラーの結果が未検証 | 補強済み（+5列、オーバーロードの指定を固定インデックス化） |
| 高 | client/webconsole | `GatewayRouteConfig` | テストなし。プロキシ対象の限定、APIキーの自動付与、セキュリティヘッダ | 補強済み（テスト新設、8列） |
| 高 | client/cli | `StubConfigService` | テスト名に反して、送るscriptの中身を検証していない | 補強済み（+2列、既存3列に送信内容の照合を追加） |
| 高 | client/webconsole | `WebSecurityConfig` | `{bcrypt}`パスワード、`/testtool/**`への認証が未検証 | 補強済み（+5列） |
| 中 | client/cli | `InvokeCommand`・`StubConfig*Command`・`CliApplication`（M1） | テストなし。失敗件数に応じた終了コード、DIR 未指定のエラー | 補強済み（2026-12-07、テスト新設、PCL新設 [CliCommands](client/cli/CliCommands.md) 24列） |
| 中 | client/cli | `RootCommand`・`StubConfigCommand`（M2） | サブコマンド未指定時のUsage、`--url`の既定値、共通オプションのINHERIT | 補強済み（2026-12-07、+5列） |
| 中 | client/cli | `InvokeService`（M3） | 送信パラメータ・ヘッダ、methodIndex不正、接続エラー、存在しないディレクトリ、複数ディレクトリ | 補強済み（2026-12-07、+10列） |
| 中 | client/cli | `StubConfigService`（M4） | methodIndex不正、複数ファイル、4xx・接続エラー、show の空行 | 補強済み（2026-12-07、+6列） |
| 中 | client/cli | `RequestHeaderBuilder`（M5） | 値にコロンを含むヘッダ、同名ヘッダ、basicAuth 空文字・空白、非ASCII | 補強済み（2026-12-07、+5列） |
| 中 | client/webconsole | `SpaFallbackResourceResolver`（M6） | HTTP経由のSPA配信、`/testtool/**`の除外、読めないリソース、上位ディレクトリ参照 | 補強済み（2026-12-07、+17列） |
| 未確定（中/低） | client/cli | `ScriptFileScanner` | 存在しないディレクトリ、`*.js`なし、ドット2つ以上、負の数値、深い階層のclassName | 補強済み（2026-12-07、+5列） |
| 未確定（中/低） | client/cli | `RootCommand`（APIキー） | APIキーが空白のみ、ヘッダ名の変更 | 補強済み（2026-12-07、+2列。上記 M2 の+5列とは別） |
| 未確定（中/低） | client/cli | `BatchResult` | 0件・すべて失敗・混在の境界 | 補強済み（2026-12-07、テスト新設、PCL新設 [BatchResult](client/cli/BatchResult.md) 4列） |
| 未確定（中/低） | client/webconsole | `WebSecurityConfig` | 存在しないユーザー、他ユーザーのパスワード、`WWW-Authenticate`、STATELESS | 補強済み（2026-12-07、+6列） |
| 未確定（中/低） | client/webconsole | `GatewayRouteConfig` | APIキーのヘッダ名変更、backend停止時 | 補強済み（2026-12-07、+6列、組込みサーバで確認するテストクラスを新設） |
| 未確定（中/低） | client/webconsole | `WebAuthProperties` | users が null のとき空リスト | 補強済み（2026-12-07、テスト新設、PCL新設 [WebAuthProperties](client/webconsole/WebAuthProperties.md) 3列） |

lib の優先度「中」・「低」の候補は[lib/README.md](lib/README.md)と、各PCLの変換メモを参照してください。

## モジュールをまたぐ要確認事項

テストを足す前に、仕様として決めておきたい事項です。テストコード補強では本体を変えず、今の挙動をテストで固定しています（変えるかどうかは別の作業で判断します）。

- **lib が HTTP 200 で返す失敗の扱い**: lib の put はメソッドが見つからないと `"false"` を、invoke は呼出し先の例外情報を、どちらも200で返します。cli はこれを成功として数えるため、終了コードが0になります。失敗として数えるかどうか。（[client/cli/StubConfigService.md](client/cli/StubConfigService.md)、[client/cli/InvokeService.md](client/cli/InvokeService.md)）
  - 補強後: lib 側の200での応答（put の `"false"`・例外メッセージ、get の空文字3要素・例外情報、resolve の空配列）を `TesttoolControllerTest` で固定しました。（[lib/TesttoolController.md](lib/TesttoolController.md)）
  - 補強後（2026-12-07）: cli 側で、200の例外情報YAMLを成功と数える挙動を `InvokeServiceTest#testInvokeAll_Http200WithExceptionYaml_CountedAsSuccess` で、put の `"false"` を成功と数える挙動を `StubConfigServiceTest#testRegisterAll_PutReturnsFalse_CountedAsSuccess` で固定しました。失敗として数えるよう変える場合は、これらのテストの期待値を変えることになります。
- **ファイル名規則の違反の扱い**: 数値でないインデックス（`name.bad.js`）を、cli は-1にして処理を続けますが、lib の `StubConfigLoader` は例外で読み込み全体が止まります。揃えるかどうか。（[client/cli/ScriptFileScanner.md](client/cli/ScriptFileScanner.md)、[lib/StubConfigLoader.md](lib/StubConfigLoader.md)）
  - 補強後: lib 側で `NumberFormatException` が呼出し元へ送出される挙動を `StubConfigLoaderTest#testLoad_NonNumericSuffix_ThrowsNumberFormatException` で固定しました。揃える場合はこのテストの期待値を変えることになります。
- **オーバーロードの並び順**: lib の `ReflectionResolver` が保証する順序を、lib の `InvokerService` と `TesttoolController`、cli のファイル名インデックスがすべて前提にしています。（[lib/ReflectionResolver.md](lib/ReflectionResolver.md)）
  - 補強後: パラメータ型の単純名の昇順（`int,int` → `long,long`、`BigDecimal,BigDecimal` → `Integer,Integer`）を `ReflectionResolverTest` で固定しました。宣言順とは一致しない場合がある点に注意が必要です。
- **呼出し先の例外の見せ方**: lib の invoke（名前解決版）は、呼出し先で起きた例外を `type` が `java.lang.reflect.InvocationTargetException` のYAMLで返し、呼出し先の例外は `cause` に入ります。利用者に見せる `type` を呼出し先の例外にするかどうか。（[lib/InvokerService.md](lib/InvokerService.md)）
- **APIキーの扱い**: lib の `ApiKeyFilter`（検証）、cli の `RootCommand`（付与）、webconsole の `GatewayRouteConfig`（付与）が同じ設定項目を使います。単体ではそれぞれテストしていますが、ヘッダ名を変えたときに揃って動くことは未検証です。
  - 補強後（2026-12-07）: ヘッダ名（`cherry.testtool.web.api-key-header`）を変えたときに、その名前で付与することを、cli は `RootCommandTest#testEffectiveHeaders_ApiKeyHeaderNameChanged_UsesConfiguredName`、webconsole は `GatewayRouteConfigTest.ApiKeyHeaderRenamed` で単体として確認しました。3つを組み合わせて動かすテストはありません。
- **webconsole からの転送と平文HTTP/2**: webconsole の転送（JDK HttpClient）は平文HTTP/2（h2c）へのアップグレードを試みます。テストのダミーbackend（WireMock）がh2cに応じると転送に失敗したため、テストではWireMockのh2cを無効にしています。h2cを有効にしたbackendへの転送で同じ失敗が起きるかは未確認です。（[client/webconsole/GatewayRouteConfig.md](client/webconsole/GatewayRouteConfig.md)）
