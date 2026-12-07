# PCL: InvokeService（cli）

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/service/InvokeService.java`
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/service/InvokeServiceTest.java`
- テスト用リソース: `client/cli/src/test/resources/invokeservice/cherry.testtool.demo.SampleService/`（`a.js`: `[1,2]`、`b.js`: `[3,4]`）。C03・C05・C08・C11 のファイル構成はテストごとに`@TempDir`で作成
- HTTP: 実体の`TesttoolApiClient`を`MockRestServiceServer`に結び付けて検証

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象ディレクトリ]** | | | | | | | | | | | |
| IN | IN-1.1 | └ 存在するディレクトリ1件 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 複数ディレクトリ（`dir1`・`dir2`） | | | | | | | | ◯ | | | |
| IN | IN-1.3 | └ 存在しないディレクトリを含む（存在するディレクトリの後ろに指定） | | | | | | | ◯ | | | | |
| IN | IN-2 | **[スクリプトファイル]** | | | | | | | | | | | |
| IN | IN-2.1 | └ 正しいファイル名のスクリプト2件（a.js, b.js） | ◯ | ◯ | | ◯ | | ◯ | | | ◯ | ◯ | |
| IN | IN-2.3 | └ 数値サフィックス付きのスクリプト1件（`toBeInvoked.2.js`） | | | ◯ | | | | | | | | |
| IN | IN-2.5 | └ 正しいファイル名のスクリプト1件（`toBeInvoked.js`） | | | | | | | | | | | ◯ |
| IN | IN-2.2 | └ methodIndexが不正（`name.bad.js`。正しい`name.js`と混在） | | | | | ◯ | | | | | | |
| IN | IN-2.4 | └ ディレクトリごとに別のクラス名ディレクトリ（`dir1`に1件、`dir2`に2件） | | | | | | | | ◯ | | | |
| IN | IN-3 | **[APIの応答]** | | | | | | | | | | | |
| IN | IN-3.1 | └ 1件目: 200（"ok"） | ◯ | | | | | | | | ◯ | | |
| IN | IN-3.2 | └ 2件目: 500（サーバエラー） | ◯ | | | | | | | | ◯ | | |
| IN | IN-3.3 | └ 接続できない（1件目。2件目は200） | | | | | | ◯ | | | | | |
| IN | IN-3.4 | └ 200だが本文がlib側の例外情報YAML | | | | | | | | | | | ◯ |
| IN | IN-3.5 | └ すべて200 | | ◯ | ◯ | ◯ | ◯ | | | ◯ | | ◯ | |
| IN | IN-4 | **[認証・ヘッダ]** | | | | | | | | | | | |
| IN | IN-4.1 | └ basicAuthなし・追加ヘッダなし | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ basicAuth（`user:pass`）・追加ヘッダ（`X-Foo: bar`、APIキーヘッダ）あり | | | | ◯ | | | | | | | |
| OU | OU-1 | **[BatchResult]** | | | | | | | | | | | |
| OU | OU-1.1 | └ 結果が2件 | ◯ | | | | ◯ | ◯ | | | | | |
| OU | OU-1.5 | └ 結果が3件（ディレクトリの指定順に処理） | | | | | | | | ◯ | | | |
| OU | OU-1.2 | └ 失敗件数が1（1件の失敗で中断せずに次へ進む） | ◯ | | | | ◯ | ◯ | | | | | |
| OU | OU-1.4 | └ 失敗件数が0 | | ◯ | ◯ | ◯ | | | | ◯ | | | ◯ |
| OU | OU-1.3 | └ どのファイルが成功・失敗したか、およびoutputの内容 | | | | | ◯ | ◯ | | | ◯ | | ◯ |
| OU | OU-2 | **[API呼出し]** | | | | | | | | | | | |
| OU | OU-2.1 | └ `/testtool/invoker/invoke`へPOSTを2回 | ◯ | ◯ | | ◯ | | ◯ | | | ◯ | ◯ | |
| OU | OU-2.5 | └ `/testtool/invoker/invoke`へ、処理できるファイルの数だけPOST（1回・3回） | | | ◯ | | ◯ | | | ◯ | | | ◯ |
| OU | OU-2.2 | └ パラメータ（className / methodName / methodIndex / script=ファイル内容 / engine=""） | | ◯ | ◯ | | | | | | | | |
| OU | OU-2.3 | └ Authorization・追加ヘッダが付く | | | | ◯ | | | | | | | |
| OU | OU-2.4 | └ methodIndexが不正なファイルではAPIを呼ばない | | | | | ◯ | | | | | | |
| OU | OU-3 | **[例外]** | | | | | | | | | | | |
| OU | OU-3.1 | └ 存在しないディレクトリで`IllegalArgumentException`（"directory not found: <dir>"） | | | | | | | ◯ | | | | |
| OU | OU-3.2 | └ APIを1件も呼ばない（存在するディレクトリが先にあっても） | | | | | | | ◯ | | | | |
| OU | OU-4 | **[標準出力]** | | | | | | | | | | | |
| OU | OU-4.1 | └ "PROCESSING <dir>"、ファイルパス、className、methodName・methodIndex、応答 | | | | | | | | | | ◯ | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testInvokeAll_ContinuesAfterFailure_AggregatesBatchResult` — 2件中1件がサーバエラーでも処理を続け、結果2件・失敗1件として集計する
- C02: `testInvokeAll_SendsParametersFromFileNameAndContent` — a.js・b.js それぞれについて、className・methodName・methodIndex（0）・script（ファイル内容）・engine（空文字）を送る
- C03: `testInvokeAll_NumericSuffix_SentAsMethodIndex` — `toBeInvoked.2.js`は methodName `toBeInvoked`、methodIndex `2` で送る
- C04: `testInvokeAll_BasicAuthAndHeaders_SentWithRequest` — 2件とも、`Authorization: Basic ...`・`X-Foo: bar`・APIキーヘッダ（テスト用のダミー値）がリクエストに付く
- C05: `testInvokeAll_InvalidMethodIndex_NotCalled_RecordedAsFailure` — `name.bad.js`はAPIを呼ばず、output "invalid methodIndex in file name: <path>" の失敗として記録し、`name.js`は処理する
- C06: `testInvokeAll_ConnectionError_RecordedAsFailure_ContinuesToNextFile` — 1件目の接続エラー（`ConnectException`）を失敗として記録し（outputに "Connection refused" を含む）、2件目を処理する
- C07: `testInvokeAll_DirectoryNotFound_ThrowsBeforeAnyRequest` — 存在しないディレクトリを含むと、API呼出し前に`IllegalArgumentException`をスローする
- C08: `testInvokeAll_MultipleDirectories_AllFilesProcessed` — 複数ディレクトリのファイルをすべて、ディレクトリの指定順に処理する
- C09: `testInvokeAll_ResultRecordsSuccessAndFailurePerFileWithOutput` — a.js が成功（output は応答本文`--- result-a\n`）、b.js が失敗（output に "500" を含む）であることを、ファイルパスとともに記録する
- C10: `testInvokeAll_PrintsProgressToStdout` — 標準出力の内容を、行単位で完全一致で確認する
- C11: `testInvokeAll_Http200WithExceptionYaml_CountedAsSuccess` — lib が200で返す例外情報YAMLを成功として数え、output にそのまま記録する（今の挙動の固定）

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **2026-12-07 補強（優先度「中」M3）**: C02〜C11 を追加しました。既存列（C01）のIDと検証内容は変えていません。
  - 送信内容は`StubConfigServiceTest`と同じく、リクエストURIのクエリパラメータをデコードして照合しています。
  - 複数ディレクトリ・methodIndex不正などのファイル構成は`@TempDir`で作り、既存のテスト用リソースは変えていません。
  - C07 ではクライアントを生成する前に失敗するため、`ApiClientFactory`のモックを`lenient()`で登録するよう変更しました（`StubConfigServiceTest`と同じ）。
  - C01 の`org.hamcrest.Matchers.hasSize`をimportに改めました（検証内容は同じ）。
  - 行の追加: `IN-2.3`・`IN-2.4`・`IN-2.5`・`IN-3.5`・`OU-1.4`・`OU-1.5`・`OU-2.5`・`OU-3.2`。`IN-1.2`・`IN-1.3`・`IN-2.2`・`IN-3.3`・`IN-4.2`・`OU-3.1` に具体的な入力値・条件を併記しました。
- **ディレクトリの渡し方**: C01・C02・C04・C06・C07・C09・C10 はクラス名ディレクトリの親（`invokeservice`）を渡しています（`IN-1.1`）。
- **C09 の応答本文**: `IN-3.1` の"ok"ではなく`--- result-a\n`を返し、outputにそのまま記録されることを確認しています。
- **仕様由来で◯なしの行（テスト未作成）**: なし（2026-12-07の補強で解消）。
- **lib 側の例外情報の扱い（C11）**: lib の`/testtool/invoker/invoke`は、呼出し先の例外もHTTP 200で例外情報YAMLとして返します。そのためcliでは成功として数えられ、終了コードは0になります。本体を変えずに、この挙動を C11 で固定しました。[要確認: 呼出し先の例外を失敗として数えるべきか。変える場合は C11 の期待値を変えることになります]
- **エラー応答の output**: 失敗時の output は例外のメッセージです。C09 は"500"を、C06 は原因の例外のメッセージ"Connection refused"を含むことを、部分一致で確認しています（メッセージ全体の形式は固定していません）。
