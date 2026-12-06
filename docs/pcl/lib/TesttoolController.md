# PCL: TesttoolController

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `lib/src/main/java/cherry/testtool/web/TesttoolController.java`
- テストクラス: `lib/src/test/java/cherry/testtool/web/TesttoolControllerTest.java`（`@WebMvcTest`、依存サービスは`@MockitoBean`）

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[エンドポイント（POST）]** | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ `/testtool/invoker/invoke` | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ `/testtool/stubconfig/put` | | ◯ | ◯ | | | | | ◯ | ◯ | ◯ | | | | | | | | |
| IN | IN-1.3 | └ `/testtool/stubconfig/get` | | | | ◯ | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-1.4 | └ `/testtool/stubconfig/list` | | | | | ◯ | | | | | | | | | | | ◯ | | |
| IN | IN-1.5 | └ `/testtool/resolve/bean` | | | | | | ◯ | | | | | | | | | | | ◯ | |
| IN | IN-1.6 | └ `/testtool/resolve/method` | | | | | | | ◯ | | | | | | | | | | | ◯ |
| IN | IN-2 | **[リクエストパラメータ]** | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ methodIndex・engineを省略（既定値 0 / ""） | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ methodIndexを省略（既定値 0） | | ◯ | ◯ | ◯ | | | | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | | | | |
| IN | IN-2.3 | └ methodIndexを明示指定（1） | | | | | | | | | | ◯ | | | | | ◯ | | | |
| IN | IN-2.4 | └ script（put）: 空でない | | ◯ | | | | | | ◯ | ◯ | ◯ | | | | | | | | |
| IN | IN-2.8 | └ engine（put）: 空でない（"graal.js"） | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-2.5 | └ script（put）: 空文字 | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.6 | └ className（list）: 空文字（全件） | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.7 | └ className（list）: 指定あり（絞り込み） | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-3 | **[依存サービスの状態（モック）]** | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ InvokerServiceが結果文字列"--- ok\n"を返す | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-3.2 | └ メソッド解決が成功（1件） | | ◯ | ◯ | ◯ | | | | | | | ◯ | | | ◯ | | | | |
| IN | IN-3.10 | └ メソッド解決が成功（2件） | | | | | | | ◯ | | | ◯ | | | | | ◯ | | | |
| IN | IN-3.3 | └ スタブ登録済み、スクリプト評価が成功 | | | | ◯ | | | | | | | | | | | ◯ | | | |
| IN | IN-3.4 | └ スタブ登録済みメソッドが1件 | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-3.11 | └ スタブ登録済みメソッドが2件（宣言クラスが異なる） | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-3.5 | └ Bean名の解決が成功（"fooBean"） | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-3.6 | └ クラス未検出（ClassNotFoundException） | | | | | | | | | ◯ | | | ◯ | | | | | ◯ | ◯ |
| IN | IN-3.7 | └ メソッド未検出（空リスト・methodIndex範囲外） | | | | | | | | ◯ | | | | | ◯ | | | | | |
| IN | IN-3.8 | └ スタブ未登録（get） | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-3.9 | └ スクリプト評価エラー（get） | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-1 | **[HTTPレスポンス]** | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ ステータス200 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 本文が`"--- ok\n"`（InvokerServiceの結果そのまま） | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ 本文が`"true"` | | ◯ | ◯ | | | | | | | ◯ | | | | | | | | |
| OU | OU-1.4 | └ 本文がJSON `["fooBean"]` | | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-1.5 | └ 本文が`[script, engine, 評価結果YAML]`の3要素 | | | | ◯ | | | | | | | | | | | ◯ | | | |
| OU | OU-1.6 | └ 本文がスタブ登録済みメソッドのシグネチャ一覧（`宣言クラス.メソッド名(引数型)`、完全修飾名） | | | | | ◯ | | | | | | | | | | | ◯ | | |
| OU | OU-1.9 | └ className指定時、他クラスのメソッドが除外される | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-1.7 | └ 本文がメソッドシグネチャ一覧（`(引数型)`、単純名） | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-1.8 | └ **[異常系の本文]** | | | | | | | | | | | | | | | | | | |
| OU | OU-1.8.1 | &nbsp;└ `"false"`（put・メソッド未検出） | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-1.8.2 | &nbsp;└ 例外メッセージ（put・クラス未検出） | | | | | | | | | ◯ | | | | | | | | | |
| OU | OU-1.8.3 | &nbsp;└ 空文字3要素 `["", "", ""]`（get・未登録／メソッド未検出） | | | | | | | | | | | ◯ | | ◯ | | | | | |
| OU | OU-1.8.4 | &nbsp;└ `["", "", 例外メッセージ]`（get・クラス未検出） | | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-1.8.5 | &nbsp;└ 3要素目が例外情報のYAML（`type`・`message`）、1・2要素目は登録内容（get・評価エラー） | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-1.8.6 | &nbsp;└ 空配列（resolve/bean・resolve/method・クラス未検出） | | | | | | | | | | | | | | | | | ◯ | ◯ |
| OU | OU-2 | **[依存サービスへの委譲]** | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ `invokerService.invoke("bean", "Foo", "bar", 0, "[]", "")`で呼ばれる | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ `stubRepository.put(method, StubConfig)`が呼ばれる | | ◯ | | | | | | | | ◯ | | | | | | | | |
| OU | OU-2.4 | └ 登録される`StubConfig`のscript・engineがリクエストの値どおり | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-2.3 | └ `stubRepository.clear(method)`が呼ばれる | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-2.5 | └ `stubRepository.put`・`clear`が呼ばれない | | | | | | | | ◯ | ◯ | | | | | | | | | |
| OU | OU-2.6 | └ methodIndexで指定した2番目のメソッドが対象になる（1番目は対象外） | | | | | | | | | | ◯ | | | | | ◯ | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testInvoke` — 呼出しAPIが既定値を補ってInvokerServiceへ委譲し、結果をそのまま返す
- C02: `testPutStubConfig_register` — scriptが空でなければスタブを登録し"true"を返す。登録される`StubConfig`のscript（"1"）・engine（"graal.js"）を`ArgumentCaptor`で検証する
- C03: `testPutStubConfig_clear` — scriptが空ならスタブを解除し"true"を返す
- C04: `testGetStubConfig` — 登録済みスタブの取得で`["1", "", "--- 1\n"]`を返す
- C05: `testGetStubbedMethod` — スタブ登録済みメソッドの一覧として`["java.lang.Object.toString()"]`を返す
- C06: `testResolveBeanName` — 統合後の共通パスでBean名一覧を返す（FR8）
- C07: `testResolveMethod` — 統合後の共通パスでメソッド一覧`["(String)", "(int)"]`を返す（FR8）
- C08: `testPutStubConfig_MethodNotFound` — メソッド未検出で"false"を返し、登録も解除もしない
- C09: `testPutStubConfig_ClassNotFound` — クラス未検出で例外メッセージを返し、登録も解除もしない
- C10: `testPutStubConfig_MethodIndex` — methodIndex=1で2番目のメソッドへ登録する
- C11: `testGetStubConfig_NotRegistered` — スタブ未登録で空文字3要素を返す
- C12: `testGetStubConfig_ClassNotFound` — クラス未検出で`["", "", 例外メッセージ]`を返す
- C13: `testGetStubConfig_MethodNotFound` — メソッド未検出で空文字3要素を返す
- C14: `testGetStubConfig_ScriptError` — 評価エラーで3要素目に例外情報のYAML（`type`が`javax.script.ScriptException`）を返す
- C15: `testGetStubConfig_MethodIndex` — methodIndex=1で2番目のメソッドの登録内容を返す
- C16: `testGetStubbedMethod_FilterByClassName` — className指定で、そのクラスのメソッドだけを返す
- C17: `testResolveBeanName_ClassNotFound` — クラス未検出で空配列を返す
- C18: `testResolveMethod_ClassNotFound` — クラス未検出で空配列を返す

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **2026-12-06 補強（テストコード補強）**: C08〜C18 を追加しました。既存列（C01〜C07）のIDは変えていません。
  - C02 は`any(StubConfig.class)`での検証を`ArgumentCaptor`による内容の検証に強め、engineを`"graal.js"`にしました（`IN-2.8`・`OU-2.4` を追加）。
  - C04・C05・C07 はステータスだけでなく本文（`OU-1.5`〜`OU-1.7`）まで検証するよう強めました。C07 はモックの戻り値を2件（`indexOf(String)`・`indexOf(int)`）に変えています（`IN-3.10`）。
  - `OU-1.8` は見出しにして、異常系の本文を `OU-1.8.1`〜`OU-1.8.6` に分けました。行の追加: `IN-3.10`・`IN-3.11`・`OU-1.9`・`OU-2.5`・`OU-2.6`。
- **OU-2.1 の根拠**: C01 は`verify`を使っていませんが、`eq`マッチャで引数を固定したスタブが一致しない場合は本文が`"--- ok\n"`にならないため、本文の検証で委譲時の引数（既定値の補完を含む）を間接的に確認しているとみなしました。
- **失敗を200で返す挙動**: クラス未検出・メソッド未検出・評価エラーはいずれもステータス200で、本文で失敗を表します。今の挙動として固定しています（C08・C09・C11〜C14・C17・C18）。[要確認: [README](../README.md)「lib が HTTP 200 で返す失敗の扱い」]
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-3.7` のうち methodIndex範囲外: 空リストと同じ分岐（`skip`後の`findFirst`が空）のため、C08・C13 の空リストで代表させています。
- **他クラスとの分担**: APIキー認証は`ApiKeyFilter`のPCL、コントローラの有効・無効（`cherry.testtool.web.enabled`）は`TesttoolAutoConfiguration`の責務で、このPCLの対象外です（libにテストなし）。
