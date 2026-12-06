# PCL（プログラムチェックリスト）

既存のJUnitテストから起こしたマトリクス型PCLです。テストが確認している条件と期待結果を一覧にし、テストの抜け漏れを見えるようにすることが目的です（モード: `JUNIT_TO_MATRIX`、作成日: 2026-12-06）。

## モジュール別の一覧

| モジュール | 一覧 | PCL数 | 列数（合計） | テストのない主なクラス |
| :--- | :--- | :---: | :---: | :--- |
| lib | [lib/README.md](lib/README.md) | 7 | 47 | `TesttoolAutoConfiguration`、`StubConfigLoader` |
| client/cli | [client/cli/README.md](client/cli/README.md) | 5 | 19 | `CliApplication`、各サブコマンド |
| client/webconsole | [client/webconsole/README.md](client/webconsole/README.md) | 3 | 7 | `GatewayRouteConfig`（行のみ作成） |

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

## 補強を優先したいテスト

| 優先度 | モジュール | 対象 | 内容 |
| :---: | :--- | :--- | :--- |
| 高 | lib | `StubConfigLoader` | テストなし。ファイル名からのメソッド特定、数値でないインデックスで読み込み全体が止まる挙動 |
| 高 | lib | `ReflectionResolver` | オーバーロードの並び順の保証（methodIndex指定の前提）が未検証 |
| 高 | lib | `TesttoolController` | get / list / resolve/method の本文と、異常系全般が未検証 |
| 高 | lib | `InvokerService` | クラス未検出・呼出し先の例外・スクリプトエラーの結果が未検証 |
| 高 | client/webconsole | `GatewayRouteConfig` | テストなし。プロキシ対象の限定、APIキーの自動付与、セキュリティヘッダ |
| 高 | client/cli | `StubConfigService` | テスト名に反して、送るscriptの中身を検証していない |
| 高 | client/webconsole | `WebSecurityConfig` | `{bcrypt}`パスワード、`/testtool/**`への認証が未検証 |

中・低の候補は各モジュールの一覧と、各PCLの変換メモを参照してください。

## モジュールをまたぐ要確認事項

テストを足す前に、仕様として決めておきたい事項です。

- **lib が HTTP 200 で返す失敗の扱い**: lib の put はメソッドが見つからないと `"false"` を、invoke は呼出し先の例外情報を、どちらも200で返します。cli はこれを成功として数えるため、終了コードが0になります。失敗として数えるかどうか。（[client/cli/StubConfigService.md](client/cli/StubConfigService.md)、[client/cli/InvokeService.md](client/cli/InvokeService.md)）
- **ファイル名規則の違反の扱い**: 数値でないインデックス（`name.bad.js`）を、cli は-1にして処理を続けますが、lib の `StubConfigLoader` は例外で読み込み全体が止まります。揃えるかどうか。（[client/cli/ScriptFileScanner.md](client/cli/ScriptFileScanner.md)、[lib/README.md](lib/README.md)）
- **オーバーロードの並び順**: lib の `ReflectionResolver` が保証する順序を、lib の `InvokerService` と `TesttoolController`、cli のファイル名インデックスがすべて前提にしています。（[lib/ReflectionResolver.md](lib/ReflectionResolver.md)）
- **APIキーの扱い**: lib の `ApiKeyFilter`（検証）、cli の `RootCommand`（付与）、webconsole の `GatewayRouteConfig`（付与）が同じ設定項目を使います。単体ではそれぞれテストしていますが、ヘッダ名を変えたときに揃って動くことは未検証です。
