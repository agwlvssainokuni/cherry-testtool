# PCL: StubConfigService

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/service/StubConfigService.java`
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/service/StubConfigServiceTest.java`
- テスト用リソース: `client/cli/src/test/resources/stubconfigservice/cherry.testtool.demo.SampleService/toBeStubbed1.js`（内容: `9999`）。C06〜C10 のファイル構成はテストごとに`@TempDir`で作成
- HTTP: 実体の`TesttoolApiClient`を`MockRestServiceServer`に結び付けて検証

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | | | | |
| IN | IN-1.1 | └ registerAll（スタブ登録） | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ |
| IN | IN-1.2 | └ clearAll（スタブ解除） | | ◯ | | | | | | | | | |
| IN | IN-1.3 | └ showAll（スタブ表示） | | | ◯ | | | | | | ◯ | | |
| IN | IN-2 | **[対象ディレクトリ・ファイル]** | | | | | | | | | | | |
| IN | IN-2.1 | └ スクリプト1件（toBeStubbed1.js、内容 9999） | ◯ | ◯ | ◯ | ◯ | | | | | | | ◯ |
| IN | IN-2.5 | └ スクリプト1件（`@TempDir`、a.js） | | | | | | | | | | ◯ | |
| IN | IN-2.2 | └ methodIndexが不正なファイル（`toBeStubbed1.bad.js`。正しいファイルと混在） | | | | | | ◯ | | | | | |
| IN | IN-2.3 | └ 存在しないディレクトリ | | | | | ◯ | | | | | | |
| IN | IN-2.4 | └ 複数ファイル（1ディレクトリ、`@TempDir`） | | | | | | ◯ | ◯ | ◯ | ◯ | | |
| IN | IN-2.6 | └ 複数ディレクトリ | | | | | | | | | | | |
| IN | IN-3 | **[APIの応答]** | | | | | | | | | | | |
| IN | IN-3.1 | └ put: 200 "true" | ◯ | ◯ | | | | ◯ | ◯ | ◯ | | ◯ | |
| IN | IN-3.2 | └ get: 200 3要素のJSON（`["9999","","9999"]`など） | | | ◯ | | | | | | ◯ | | |
| IN | IN-3.3 | └ put: 200 "false"（lib側でメソッド未検出） | | | | | | | | | | | ◯ |
| IN | IN-3.4 | └ put: エラー応答（5xx） | | | | ◯ | | | | | | | |
| IN | IN-3.5 | └ エラー応答（4xx）・接続エラー | | | | | | | | ◯ | | | |
| OU | OU-1 | **[BatchResult]** | | | | | | | | | | | |
| OU | OU-1.1 | └ 失敗件数が0 | ◯ | ◯ | ◯ | | | | ◯ | | ◯ | | ◯ |
| OU | OU-1.2 | └ outputが3要素を改行で連結した文字列（"9999\n\n9999"） | | | ◯ | | | | | | | | |
| OU | OU-1.3 | └ エラー応答を失敗として記録する（失敗件数、該当ファイルの結果がfalse） | | | | ◯ | | | | ◯ | | | |
| OU | OU-1.4 | └ エラーの後も次のファイルへ進む | | | | | | | | ◯ | | | |
| OU | OU-1.5 | └ methodIndexが不正なファイルを失敗として記録する（output "invalid methodIndex in file name: <path>"） | | | | | | ◯ | | | | | |
| OU | OU-1.6 | └ "false" を返したファイルを成功として記録する（outputは"false"） | | | | | | | | | | | ◯ |
| OU | OU-2 | **[API呼出し]** | | | | | | | | | | | |
| OU | OU-2.1 | └ `/testtool/stubconfig/put`へPOST | ◯ | ◯ | | ◯ | | ◯ | ◯ | ◯ | | ◯ | ◯ |
| OU | OU-2.2 | └ `/testtool/stubconfig/get`へPOST | | | ◯ | | | | | | ◯ | | |
| OU | OU-2.3 | └ put の script がファイル内容 | ◯ | | | | | ◯ | ◯ | | | | |
| OU | OU-2.4 | └ put の script が空文字 | | ◯ | | | | | | | | | |
| OU | OU-2.5 | └ className / methodName / methodIndex がファイル名どおり | ◯ | ◯ | ◯ | | | | ◯ | | | | |
| OU | OU-2.6 | └ put の engine が空文字 | ◯ | ◯ | | | | | | | | | |
| OU | OU-2.7 | └ methodIndexが不正なファイルではAPIを呼ばない | | | | | | ◯ | | | | | |
| OU | OU-2.8 | └ ファイルごとに1回ずつ、パス文字列の辞書順に呼ぶ | | | | | | | ◯ | ◯ | ◯ | | |
| OU | OU-3 | **[標準出力]** | | | | | | | | | | | |
| OU | OU-3.1 | └ "PROCESSING <dir>" を出力 | ◯ | | | | | | | | ◯ | ◯ | |
| OU | OU-3.2 | └ className を出力 | ◯ | | | | | | | | ◯ | ◯ | |
| OU | OU-3.4 | └ ファイルパス、methodName・methodIndex、応答を出力 | | | | | | | | | ◯ | ◯ | |
| OU | OU-3.3 | └ show のときは各ファイルの後ろに空行 | | | | | | | | | ◯ | | |
| OU | OU-3.5 | └ register のときは応答の後ろに空行を出さない | | | | | | | | | | ◯ | |
| OU | OU-4 | **[例外]** | | | | | | | | | | | |
| OU | OU-4.1 | └ `IllegalArgumentException`（"directory not found: <dir>"）をスロー | | | | | ◯ | | | | | | |
| OU | OU-4.2 | └ APIを1件も呼ばない | | | | | ◯ | | | | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testRegisterAll_CallsPutWithFileContent_AndPrintsProgress` — スタブ登録で put を呼び（className・methodName・methodIndex・script = ファイル内容・engine = 空文字を照合）、進捗を標準出力へ出す
- C02: `testClearAll_CallsPutWithEmptyScript` — スタブ解除で put を呼ぶ（script・engine が空文字であることを照合）
- C03: `testShowAll_CallsGet_JoinsResponseLines` — スタブ表示で get を呼び（className・methodName・methodIndex を照合）、応答の3要素を改行で連結する
- C04: `testRegisterAll_ServerError_CountedAsFailure` — put が5xxを返すと、そのファイルを失敗として数える
- C05: `testRegisterAll_DirectoryNotFound_ThrowsBeforeAnyRequest` — 存在しないディレクトリで`IllegalArgumentException`をスローし、APIを呼ばない
- C06: `testRegisterAll_InvalidMethodIndex_NotCalled_RecordedAsFailure` — `toBeStubbed1.bad.js`はAPIを呼ばずに失敗として記録し、`toBeStubbed2.js`は put を呼ぶ
- C07: `testRegisterAll_MultipleFiles_CallsPutPerFile` — 3件のファイルそれぞれについて、`toBeStubbed1.1.js` → `toBeStubbed1.js` → `toBeStubbed2.js` の順に put を呼ぶ（methodName・methodIndex・script を照合）
- C08: `testRegisterAll_ClientErrorAndConnectionError_RecordedAsFailure_ContinuesToNextFile` — 1件目の400、2件目の接続エラーを失敗として記録し、3件目を処理する（失敗件数2）
- C09: `testShowAll_PrintsBlankLineAfterEachFileOutput` — show では各ファイルの応答の後ろに空行を出す（標準出力を完全一致で確認）
- C10: `testRegisterAll_NoBlankLineAfterFileOutput` — register では応答の後ろに空行を出さない（標準出力を完全一致で確認）
- C11: `testRegisterAll_PutReturnsFalse_CountedAsSuccess` — put が200で"false"を返しても成功として数える（今の挙動の固定）

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **2026-12-06 補強（テストコード補強）**: C04・C05 を追加し、C01〜C03 に送信内容の照合を加えました。既存列（C01〜C03）のIDは変えていません。
  - 送信内容は、リクエストURIのクエリパラメータをデコードして照合しています（`@RequestParam`はContent-Typeがフォームでない場合クエリパラメータとして送られるため）。これで「テスト名と検証内容のずれ」（C01 の script、C02 の空の script）を解消しました。
  - 行の追加: `IN-3.5`（`IN-3.4` から4xx・接続エラーを分離）、`OU-1.4`（`OU-1.3` から「次のファイルへ進む」を分離）、`OU-2.6`、`OU-4`。
- **2026-12-07 補強（優先度「中」M4）**: C06〜C11 を追加しました。既存列（C01〜C05）のIDと検証内容は変えていません。
  - ファイル構成は`@TempDir`で作り、既存のテスト用リソースは変えていません。
  - 行の追加: `IN-2.5`（`@TempDir`の1件）、`IN-2.6`（`IN-2.4`「複数ディレクトリ・複数ファイル」から複数ディレクトリを分離し、`IN-2.4`は1ディレクトリの複数ファイルに限定）、`OU-1.5`・`OU-1.6`・`OU-2.7`・`OU-2.8`・`OU-3.4`・`OU-3.5`。`IN-2.2`・`IN-3.2` に具体的な入力値を併記し、`OU-1.3` の「失敗件数1」を「失敗件数」に改めました（C08 は失敗件数2）。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-2.6`（複数ディレクトリ）: テストなし。処理の流れは`InvokeService`と同じ構成（ディレクトリごとに"PROCESSING <dir>"を出して走査）で、`InvokeServiceTest#testInvokeAll_MultipleDirectories_AllFilesProcessed`で確認していますが、このクラスのコードは別に書かれています。
- **lib 側で "false" が返る場合（C11）**: lib の put はメソッドが見つからないとき200で`"false"`を返しますが、cliは例外が出ない限り成功として数えます。登録できていないのに終了コードが0になります。本体を変えずに、この挙動を C11 で固定しました。[要確認: "false" を失敗として数えるべきか。変える場合は C11 の期待値を変えることになります]
