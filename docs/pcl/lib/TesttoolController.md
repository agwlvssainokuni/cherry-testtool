# PCL: TesttoolController

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `lib/src/main/java/cherry/testtool/web/TesttoolController.java`
- テストクラス: `lib/src/test/java/cherry/testtool/web/TesttoolControllerTest.java`（`@WebMvcTest`、依存サービスは`@MockitoBean`）

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[エンドポイント（POST）]** | | | | | | | |
| IN | IN-1.1 | └ `/testtool/invoker/invoke` | ◯ | | | | | | |
| IN | IN-1.2 | └ `/testtool/stubconfig/put` | | ◯ | ◯ | | | | |
| IN | IN-1.3 | └ `/testtool/stubconfig/get` | | | | ◯ | | | |
| IN | IN-1.4 | └ `/testtool/stubconfig/list` | | | | | ◯ | | |
| IN | IN-1.5 | └ `/testtool/resolve/bean` | | | | | | ◯ | |
| IN | IN-1.6 | └ `/testtool/resolve/method` | | | | | | | ◯ |
| IN | IN-2 | **[リクエストパラメータ]** | | | | | | | |
| IN | IN-2.1 | └ methodIndex・engineを省略（既定値 0 / ""） | ◯ | | | | | | |
| IN | IN-2.2 | └ methodIndexを省略（既定値 0） | | ◯ | ◯ | ◯ | | | |
| IN | IN-2.3 | └ methodIndexを明示指定（1以上） | | | | | | | |
| IN | IN-2.4 | └ script（put）: 空でない（"1"） | | ◯ | | | | | |
| IN | IN-2.5 | └ script（put）: 空文字 | | | ◯ | | | | |
| IN | IN-2.6 | └ className（list）: 空文字（全件） | | | | | ◯ | | |
| IN | IN-2.7 | └ className（list）: 指定あり（絞り込み） | | | | | | | |
| IN | IN-3 | **[依存サービスの状態（モック）]** | | | | | | | |
| IN | IN-3.1 | └ InvokerServiceが結果文字列"--- ok\n"を返す | ◯ | | | | | | |
| IN | IN-3.2 | └ メソッド解決が成功（1件） | | ◯ | ◯ | ◯ | | | ◯ |
| IN | IN-3.3 | └ スタブ登録済み、スクリプト評価が成功 | | | | ◯ | | | |
| IN | IN-3.4 | └ スタブ登録済みメソッドが1件 | | | | | ◯ | | |
| IN | IN-3.5 | └ Bean名の解決が成功（"fooBean"） | | | | | | ◯ | |
| IN | IN-3.6 | └ クラス未検出（ClassNotFoundException） | | | | | | | |
| IN | IN-3.7 | └ メソッド未検出（空リスト・methodIndex範囲外） | | | | | | | |
| IN | IN-3.8 | └ スタブ未登録（get） | | | | | | | |
| IN | IN-3.9 | └ スクリプト評価エラー（get） | | | | | | | |
| OU | OU-1 | **[HTTPレスポンス]** | | | | | | | |
| OU | OU-1.1 | └ ステータス200 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 本文が`"--- ok\n"`（InvokerServiceの結果そのまま） | ◯ | | | | | | |
| OU | OU-1.3 | └ 本文が`"true"` | | ◯ | ◯ | | | | |
| OU | OU-1.4 | └ 本文がJSON `["fooBean"]` | | | | | | ◯ | |
| OU | OU-1.5 | └ 本文が`[script, engine, 評価結果YAML]`の3要素 | | | | | | | |
| OU | OU-1.6 | └ 本文がスタブ登録済みメソッドのシグネチャ一覧 | | | | | | | |
| OU | OU-1.7 | └ 本文がメソッドシグネチャ一覧 | | | | | | | |
| OU | OU-1.8 | └ 異常系の本文（`"false"`・例外メッセージ・空配列・空文字3要素） | | | | | | | |
| OU | OU-2 | **[依存サービスへの委譲]** | | | | | | | |
| OU | OU-2.1 | └ `invokerService.invoke("bean", "Foo", "bar", 0, "[]", "")`で呼ばれる | ◯ | | | | | | |
| OU | OU-2.2 | └ `stubRepository.put(method, StubConfig)`が呼ばれる | | ◯ | | | | | |
| OU | OU-2.3 | └ `stubRepository.clear(method)`が呼ばれる | | | ◯ | | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testInvoke` — 呼出しAPIが既定値を補ってInvokerServiceへ委譲し、結果をそのまま返す
- C02: `testPutStubConfig_register` — scriptが空でなければスタブを登録し"true"を返す
- C03: `testPutStubConfig_clear` — scriptが空ならスタブを解除し"true"を返す
- C04: `testGetStubConfig` — 登録済みスタブの取得が200で応答する
- C05: `testGetStubbedMethod` — スタブ登録済みメソッドの一覧取得が200で応答する
- C06: `testResolveBeanName` — 統合後の共通パスでBean名一覧を返す（FR8）
- C07: `testResolveMethod` — 統合後の共通パスでメソッド一覧の取得が200で応答する（FR8）

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **OU-2.1 の根拠**: C01 は`verify`を使っていませんが、`eq`マッチャで引数を固定したスタブが一致しない場合は本文が`"--- ok\n"`にならないため、本文の検証で委譲時の引数（既定値の補完を含む）を間接的に確認しているとみなしました。
- **OU-2.2 の検証範囲**: C02 は`any(StubConfig.class)`で検証しており、登録されるStubConfigのscript（"1"）・engine（""）の内容は確認していません。付け漏れ候補です。
- **ステータスしか見ていない列**: C04・C05・C07 は200のみを確認し、本文（`OU-1.5`〜`OU-1.7`）を検証していません。特に C04 は3要素配列（script・engine・評価結果のYAML）がコントローラ独自の組み立てであり、付け漏れの優先度が高い候補です。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-2.3`（methodIndexの明示指定）: テストなし。
  - `IN-2.7`（listのクラス名絞り込み）: テストなし。
  - `IN-3.6`〜`IN-3.9` / `OU-1.8`（異常系）: Javadocに定義された戻り値（put: `"false"`・例外メッセージ、get: 空文字3要素・例外情報、resolve: 空配列）のテストはすべてなし。
- **他クラスとの分担**: APIキー認証は`ApiKeyFilter`のPCL、コントローラの有効・無効（`cherry.testtool.web.enabled`）は`TesttoolAutoConfiguration`の責務で、このPCLの対象外です（libにテストなし）。
