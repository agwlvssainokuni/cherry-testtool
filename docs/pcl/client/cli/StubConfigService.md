# PCL: StubConfigService

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/service/StubConfigService.java`
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/service/StubConfigServiceTest.java`
- テスト用リソース: `client/cli/src/test/resources/stubconfigservice/cherry.testtool.demo.SampleService/toBeStubbed1.js`（内容: `9999`）
- HTTP: 実体の`TesttoolApiClient`を`MockRestServiceServer`に結び付けて検証

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | |
| IN | IN-1.1 | └ registerAll（スタブ登録） | ◯ | | |
| IN | IN-1.2 | └ clearAll（スタブ解除） | | ◯ | |
| IN | IN-1.3 | └ showAll（スタブ表示） | | | ◯ |
| IN | IN-2 | **[対象ディレクトリ・ファイル]** | | | |
| IN | IN-2.1 | └ スクリプト1件（toBeStubbed1.js、内容 9999） | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ methodIndexが不正なファイル | | | |
| IN | IN-2.3 | └ 存在しないディレクトリ | | | |
| IN | IN-2.4 | └ 複数ディレクトリ・複数ファイル | | | |
| IN | IN-3 | **[APIの応答]** | | | |
| IN | IN-3.1 | └ put: 200 "true" | ◯ | ◯ | |
| IN | IN-3.2 | └ get: 200 3要素のJSON `["9999","","9999"]` | | | ◯ |
| IN | IN-3.3 | └ put: 200 "false"（lib側でメソッド未検出） | | | |
| IN | IN-3.4 | └ エラー応答（4xx / 5xx）・接続エラー | | | |
| OU | OU-1 | **[BatchResult]** | | | |
| OU | OU-1.1 | └ 失敗件数が0 | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ outputが3要素を改行で連結した文字列（"9999\n\n9999"） | | | ◯ |
| OU | OU-1.3 | └ エラー時は失敗として記録し、次のファイルへ進む | | | |
| OU | OU-2 | **[API呼出し]** | | | |
| OU | OU-2.1 | └ `/testtool/stubconfig/put`へPOST | ◯ | ◯ | |
| OU | OU-2.2 | └ `/testtool/stubconfig/get`へPOST | | | ◯ |
| OU | OU-2.3 | └ put の script がファイル内容 | | | |
| OU | OU-2.4 | └ put の script が空文字 | | | |
| OU | OU-2.5 | └ className / methodName / methodIndex がファイル名どおり | | | |
| OU | OU-3 | **[標準出力]** | | | |
| OU | OU-3.1 | └ "PROCESSING <dir>" を出力 | ◯ | | |
| OU | OU-3.2 | └ className を出力 | ◯ | | |
| OU | OU-3.3 | └ show のときは各ファイルの後ろに空行 | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testRegisterAll_CallsPutWithFileContent_AndPrintsProgress` — スタブ登録で put を呼び、進捗を標準出力へ出す
- C02: `testClearAll_CallsPutWithEmptyScript` — スタブ解除で put を呼ぶ
- C03: `testShowAll_CallsGet_JoinsResponseLines` — スタブ表示で get を呼び、応答の3要素を改行で連結する

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **テスト名と検証内容のずれ（付け漏れの優先度が高い）**:
  - C01 は名前が「ファイル内容で put を呼ぶ」ですが、送った script（`OU-2.3`）は検証していません。
  - C02 は名前が「空の script で put を呼ぶ」ですが、script が空文字であること（`OU-2.4`）は検証していません。
  - URLを`startsWith`で照合しているだけなので、register と clear の違い（script の中身）がテストで区別できていません。`queryParam`の照合などで補強が必要です。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-2.2`（methodIndex不正）、`IN-2.3`（存在しないディレクトリ）、`IN-2.4`（複数）: テストなし。
  - `IN-3.4` / `OU-1.3`（エラー応答）: 失敗として数えて続行する分岐（BR4）は`InvokeServiceTest`でのみ確認しており、このクラスではテストなし。
  - `OU-3.3`（show の空行）: テストなし。
- **lib 側で "false" が返る場合**: lib の put はメソッドが見つからないとき200で`"false"`を返しますが、cliは例外が出ない限り成功として数えます（`IN-3.3`）。登録できていないのに終了コードが0になります。[要確認: "false" を失敗として数えるべきか]
