# PCL: InvokeService（cli）

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/service/InvokeService.java`
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/service/InvokeServiceTest.java`
- テスト用リソース: `client/cli/src/test/resources/invokeservice/cherry.testtool.demo.SampleService/`（`a.js`: `[1,2]`、`b.js`: `[3,4]`）
- HTTP: 実体の`TesttoolApiClient`を`MockRestServiceServer`に結び付けて検証

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[対象ディレクトリ]** | |
| IN | IN-1.1 | └ 存在するディレクトリ1件 | ◯ |
| IN | IN-1.2 | └ 複数ディレクトリ | |
| IN | IN-1.3 | └ 存在しないディレクトリを含む | |
| IN | IN-2 | **[スクリプトファイル]** | |
| IN | IN-2.1 | └ 正しいファイル名のスクリプト2件（a.js, b.js） | ◯ |
| IN | IN-2.2 | └ methodIndexが不正（ファイル名サフィックスが数値でない） | |
| IN | IN-3 | **[APIの応答]** | |
| IN | IN-3.1 | └ 1件目: 200（"ok"） | ◯ |
| IN | IN-3.2 | └ 2件目: 500（サーバエラー） | ◯ |
| IN | IN-3.3 | └ 接続できない | |
| IN | IN-3.4 | └ 200だが本文がlib側の例外情報YAML | |
| IN | IN-4 | **[認証・ヘッダ]** | |
| IN | IN-4.1 | └ basicAuthなし・追加ヘッダなし | ◯ |
| IN | IN-4.2 | └ basicAuth・追加ヘッダあり | |
| OU | OU-1 | **[BatchResult]** | |
| OU | OU-1.1 | └ 結果が2件 | ◯ |
| OU | OU-1.2 | └ 失敗件数が1（1件の失敗で中断せずに次へ進む） | ◯ |
| OU | OU-1.3 | └ どのファイルが成功・失敗したか、およびoutputの内容 | |
| OU | OU-2 | **[API呼出し]** | |
| OU | OU-2.1 | └ `/testtool/invoker/invoke`へPOSTを2回 | ◯ |
| OU | OU-2.2 | └ パラメータ（className / methodName / methodIndex / script=ファイル内容 / engine=""） | |
| OU | OU-2.3 | └ Authorization・追加ヘッダが付く | |
| OU | OU-2.4 | └ methodIndexが不正なファイルではAPIを呼ばない | |
| OU | OU-3 | **[例外]** | |
| OU | OU-3.1 | └ 存在しないディレクトリで`IllegalArgumentException`（API呼出し前） | |
| OU | OU-4 | **[標準出力]** | |
| OU | OU-4.1 | └ "PROCESSING <dir>"、ファイルパス、className、methodName・methodIndex、応答 | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testInvokeAll_ContinuesAfterFailure_AggregatesBatchResult` — 2件中1件がサーバエラーでも処理を続け、結果2件・失敗1件として集計する

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **ディレクトリの渡し方**: テストはクラス名ディレクトリの親（`invokeservice`）を渡しています（`IN-1.1`）。
- **OU-2.1 の根拠**: `MockRestServiceServer`の`expect`を2件定義し、`server.verify()`で両方が呼ばれたことを確認しています。URLは`startsWith`で照合しているため、クエリパラメータ（`OU-2.2`）は検証していません。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.2`（複数ディレクトリ）、`IN-1.3` / `OU-3.1`（存在しないディレクトリ）: テストなし。
  - `IN-2.2` / `OU-2.4`（methodIndex不正）: APIを呼ばずに失敗として記録する分岐（BR4）のテストなし。
  - `IN-3.3`（接続エラー）: `RestClientException`として失敗に数える分岐のテストなし。
  - `IN-4.2` / `OU-2.3`（認証・ヘッダの送信）: `RequestHeaderBuilder`単体では確認済みですが、実際にHTTPリクエストへ載ることは未検証です。
  - `OU-1.3`（どのファイルが失敗したか）: 件数のみで、a.js成功・b.js失敗であることは確認していません。
  - `OU-4.1`（標準出力）: 旧`invoker.sh`相当の出力形式ですが、検証なし（`StubConfigServiceTest`は一部確認しています）。
- **lib 側の例外情報の扱い**: lib の`/testtool/invoker/invoke`は、呼出し先の例外もHTTP 200で例外情報YAMLとして返します。そのためcliでは成功として数えられ、終了コードは0になります（`IN-3.4`）。[要確認: 呼出し先の例外を失敗として数えるべきか]
