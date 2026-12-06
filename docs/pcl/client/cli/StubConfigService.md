# PCL: StubConfigService

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/service/StubConfigService.java`
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/service/StubConfigServiceTest.java`
- テスト用リソース: `client/cli/src/test/resources/stubconfigservice/cherry.testtool.demo.SampleService/toBeStubbed1.js`（内容: `9999`）
- HTTP: 実体の`TesttoolApiClient`を`MockRestServiceServer`に結び付けて検証

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | |
| IN | IN-1.1 | └ registerAll（スタブ登録） | ◯ | | | ◯ | ◯ |
| IN | IN-1.2 | └ clearAll（スタブ解除） | | ◯ | | | |
| IN | IN-1.3 | └ showAll（スタブ表示） | | | ◯ | | |
| IN | IN-2 | **[対象ディレクトリ・ファイル]** | | | | | |
| IN | IN-2.1 | └ スクリプト1件（toBeStubbed1.js、内容 9999） | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-2.2 | └ methodIndexが不正なファイル | | | | | |
| IN | IN-2.3 | └ 存在しないディレクトリ | | | | | ◯ |
| IN | IN-2.4 | └ 複数ディレクトリ・複数ファイル | | | | | |
| IN | IN-3 | **[APIの応答]** | | | | | |
| IN | IN-3.1 | └ put: 200 "true" | ◯ | ◯ | | | |
| IN | IN-3.2 | └ get: 200 3要素のJSON `["9999","","9999"]` | | | ◯ | | |
| IN | IN-3.3 | └ put: 200 "false"（lib側でメソッド未検出） | | | | | |
| IN | IN-3.4 | └ put: エラー応答（5xx） | | | | ◯ | |
| IN | IN-3.5 | └ エラー応答（4xx）・接続エラー | | | | | |
| OU | OU-1 | **[BatchResult]** | | | | | |
| OU | OU-1.1 | └ 失敗件数が0 | ◯ | ◯ | ◯ | | |
| OU | OU-1.2 | └ outputが3要素を改行で連結した文字列（"9999\n\n9999"） | | | ◯ | | |
| OU | OU-1.3 | └ エラー応答を失敗として記録する（失敗件数1、該当ファイルの結果がfalse） | | | | ◯ | |
| OU | OU-1.4 | └ エラーの後も次のファイルへ進む | | | | | |
| OU | OU-2 | **[API呼出し]** | | | | | |
| OU | OU-2.1 | └ `/testtool/stubconfig/put`へPOST | ◯ | ◯ | | ◯ | |
| OU | OU-2.2 | └ `/testtool/stubconfig/get`へPOST | | | ◯ | | |
| OU | OU-2.3 | └ put の script がファイル内容 | ◯ | | | | |
| OU | OU-2.4 | └ put の script が空文字 | | ◯ | | | |
| OU | OU-2.5 | └ className / methodName / methodIndex がファイル名どおり | ◯ | ◯ | ◯ | | |
| OU | OU-2.6 | └ put の engine が空文字 | ◯ | ◯ | | | |
| OU | OU-3 | **[標準出力]** | | | | | |
| OU | OU-3.1 | └ "PROCESSING <dir>" を出力 | ◯ | | | | |
| OU | OU-3.2 | └ className を出力 | ◯ | | | | |
| OU | OU-3.3 | └ show のときは各ファイルの後ろに空行 | | | | | |
| OU | OU-4 | **[例外]** | | | | | |
| OU | OU-4.1 | └ `IllegalArgumentException`（"directory not found: <dir>"）をスロー | | | | | ◯ |
| OU | OU-4.2 | └ APIを1件も呼ばない | | | | | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testRegisterAll_CallsPutWithFileContent_AndPrintsProgress` — スタブ登録で put を呼び（className・methodName・methodIndex・script = ファイル内容・engine = 空文字を照合）、進捗を標準出力へ出す
- C02: `testClearAll_CallsPutWithEmptyScript` — スタブ解除で put を呼ぶ（script・engine が空文字であることを照合）
- C03: `testShowAll_CallsGet_JoinsResponseLines` — スタブ表示で get を呼び（className・methodName・methodIndex を照合）、応答の3要素を改行で連結する
- C04: `testRegisterAll_ServerError_CountedAsFailure` — put が5xxを返すと、そのファイルを失敗として数える
- C05: `testRegisterAll_DirectoryNotFound_ThrowsBeforeAnyRequest` — 存在しないディレクトリで`IllegalArgumentException`をスローし、APIを呼ばない

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **2026-12-06 補強（テストコード補強）**: C04・C05 を追加し、C01〜C03 に送信内容の照合を加えました。既存列（C01〜C03）のIDは変えていません。
  - 送信内容は、リクエストURIのクエリパラメータをデコードして照合しています（`@RequestParam`はContent-Typeがフォームでない場合クエリパラメータとして送られるため）。これで「テスト名と検証内容のずれ」（C01 の script、C02 の空の script）を解消しました。
  - 行の追加: `IN-3.5`（`IN-3.4` から4xx・接続エラーを分離）、`OU-1.4`（`OU-1.3` から「次のファイルへ進む」を分離）、`OU-2.6`、`OU-4`。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-2.2`（methodIndex不正）、`IN-2.4`（複数）: テストなし。
  - `IN-3.5`（4xx・接続エラー）、`OU-1.4`（エラー後の続行）: テスト用リソースがスクリプト1件のため、続行は`InvokeServiceTest`でのみ確認しています。
  - `OU-3.3`（show の空行）: テストなし。
- **lib 側で "false" が返る場合**: lib の put はメソッドが見つからないとき200で`"false"`を返しますが、cliは例外が出ない限り成功として数えます（`IN-3.3`）。登録できていないのに終了コードが0になります。[要確認: "false" を失敗として数えるべきか]
