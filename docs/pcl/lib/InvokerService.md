# PCL: InvokerService

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `lib/src/main/java/cherry/testtool/invoker/InvokerService.java`
- テストクラス: `lib/src/test/java/cherry/testtool/invoker/InvokerServiceTest.java`
- 呼出し対象: テスト用Bean `cherry.testtool.ToolTester`（`lib/src/test/java/cherry/testtool/ToolTester.java`）

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[Bean指定]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ beanName = null（型のみで解決） | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | ◯ |
| IN | IN-1.2 | └ beanName = "toolTester" | | ◯ | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-1.3 | └ beanName = 空文字（型のみで解決） | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2 | **[呼出し対象メソッド（ToolTester）]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 引数なし・戻り値void（toBeInvoked0） | ◯ | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ プリミティブlong引数（toBeInvoked1） | | | ◯ | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-2.3 | └ ラッパーLong引数（toBeInvoked2） | | | | ◯ | ◯ | ◯ | ◯ | | | | | | ◯ | ◯ | | | | | | | | |
| IN | IN-2.4 | └ java.time型引数 LocalDate/LocalTime（toBeInvoked3） | | | | | | | | ◯ | | | | | | | | | | | ◯ | | | ◯ |
| IN | IN-2.5 | └ フラットなDTO引数 Dto1（toBeInvoked4） | | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.6 | └ ネストしたDTO引数 Dto2（toBeInvoked5） | | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.7 | └ オーバーロードあり int版/long版（toBeInvoked6） | | | | | | | | | | | ◯ | ◯ | | | ◯ | ◯ | | | | | ◯ | |
| IN | IN-2.8 | └ 存在しないメソッド名（noSuchMethod） | | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-2.9 | └ 存在しないクラス名 | | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-2.10 | └ 呼出し先メソッドが例外を送出 | | | | | | | | | | | | | | | | | | | ◯ | | | ◯ |
| IN | IN-3 | **[引数生成スクリプト]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ script = null | ◯ | ◯ | | | | | ◯ | | | | | | | ◯ | | | ◯ | ◯ | | | | |
| IN | IN-3.2 | └ 数値配列（引数個数と一致）例: `[123, 456]` | | | ◯ | ◯ | | | | | | | ◯ | ◯ | ◯ | | ◯ | ◯ | | | | | ◯ | |
| IN | IN-3.3 | └ 配列要素にnullを含む `[null, 456]` | | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-3.4 | └ 配列でない単一値 `123`（第1引数のみ・残りはnull） | | | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-3.5 | └ 文字列配列（型変換で日付・時刻へ）`["2015-01-23", "12:34:56"]` | | | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-3.6 | └ `Java.type`でDTOを生成した配列 | | | | | | | | | ◯ | ◯ | | | | | | | | | | | | |
| IN | IN-3.7 | └ 空文字・空白のみ | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.8 | └ 評価エラーとなるスクリプト（構文エラー `[123, `） | | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-3.9 | └ すべての要素がnull `[null, null]` | | | | | | | | | | | | | | | | | | | ◯ | | | ◯ |
| IN | IN-4 | **[呼出しAPI・メソッド特定方法]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ **[Methodを直接渡す版 `invoke(beanName, Class, Method, ...)`]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1.1 | &nbsp;└ `resolveMethod`結果の先頭（単一定義メソッド） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | ◯ |
| IN | IN-4.1.2 | &nbsp;└ オーバーロードのlong版（インデックス1） | | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-4.1.3 | &nbsp;└ オーバーロードのint版（インデックス0） | | | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-4.2 | └ **[名前解決版 `invoke(beanName, className, methodName, methodIndex, ...)`]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.2.1 | &nbsp;└ methodIndex = 0 | | | | | | | | | | | | | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | | |
| IN | IN-4.2.2 | &nbsp;└ methodIndexでint版を指定（methodIndex = 0） | | | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-4.2.3 | &nbsp;└ methodIndexでlong版を指定（methodIndex = 1） | | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-4.2.4 | &nbsp;└ methodIndexが候補数以上（範囲外、methodIndex = 2） | | | | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-1 | **[戻り値（YAML文字列）]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ `"--- null\n"`（void、またはnull戻り） | ◯ | ◯ | | | ◯ | ◯ | ◯ | | | | | | | ◯ | | | | | | | | |
| OU | OU-1.2 | └ `"--- 579\n"`（123 + 456） | | | ◯ | ◯ | | | | | | | | | ◯ | | | | | | | | | |
| OU | OU-1.3 | └ `"--- \"2015-01-23T12:34:56\"\n"` | | | | | | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ `"---\nval1: 68\nval2: 112\n"`（Dto1の各項目の和） | | | | | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1.5 | └ ネストDTOのYAML（val1: {6, 8} / val2: {10, 12}） | | | | | | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-1.6 | └ `"--- -1\n"`（long版 a - b, [1, 2]） | | | | | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-1.7 | └ `"--- 1\n"`（int版 b - a, [1, 2]） | | | | | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-1.8 | └ `"--- 333\n"`（int版 b - a, [123, 456]） | | | | | | | | | | | | | | | ◯ | | | | | | | |
| OU | OU-1.9 | └ `"--- -333\n"`（long版 a - b, [123, 456]） | | | | | | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-2 | **[例外情報（名前解決版はYAMLで返却）]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ YAMLの`type`が`java.lang.NoSuchMethodException` | | | | | | | | | | | | | | | | | ◯ | | | | ◯ | |
| OU | OU-2.5 | └ YAMLの`message`が`<FQCN>#<メソッド名>() not found` | | | | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-2.2 | └ YAMLの`type`が`java.lang.ClassNotFoundException` | | | | | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-2.6 | └ YAMLの`message`が指定したクラス名 | | | | | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-2.3 | └ **[呼出し先・スクリプト評価の例外（原因例外）がYAMLで返り、呼出し元へは送出しない]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.3.1 | &nbsp;└ 呼出し先の例外: `type`が`java.lang.reflect.InvocationTargetException`、`cause.type`が`java.lang.NullPointerException` | | | | | | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-2.3.2 | &nbsp;└ スクリプト評価エラー: `type`が`javax.script.ScriptException` | | | | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-2.4 | └ Method直接版は`IllegalStateException`をスロー（原因が`InvocationTargetException`、その原因が呼出し先の例外） | | | | | | | | | | | | | | | | | | | | | | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testNoArgNoRet（1つ目のassert: beanName=null）` — 引数なしvoidメソッドを型のみで解決して呼び出し、nullのYAMLを得る
- C02: `testNoArgNoRet（2つ目のassert: beanName="toolTester"）` — 同上をBean名指定で呼び出す
- C03: `testPrimitive` — プリミティブlong引数へ数値配列を変換して加算結果を得る
- C04: `testLong（1つ目: [123, 456]）` — Long引数で加算結果579を得る
- C05: `testLong（2つ目: [null, 456]）` — null要素がそのままnull引数となり、結果がnull
- C06: `testLong（3つ目: "123"）` — 単一値が第1引数のみに入り、第2引数はnullで結果がnull
- C07: `testLong（4つ目: script=null）` — 引数なし扱いで全引数null、結果がnull
- C08: `testJavaTime` — 文字列をLocalDate/LocalTimeへ変換し、LocalDateTimeのYAMLを得る
- C09: `testFlatDto` — `Java.type`で生成したDto1を渡し、フラットなDTOのYAMLを得る
- C10: `testNestedDto` — Dto2（Dto1のネスト）を渡し、ネストしたDTOのYAMLを得る
- C11: `testMethodIndex（long版のassert: list.get(1)）` — オーバーロードのlong版をMethod直接指定で呼び出す
- C12: `testMethodIndex（int版のassert: list.get(0)）` — オーバーロードのint版をMethod直接指定で呼び出す
- C13: `testInvoke_NORMAL2_NullArgs（1つ目: [123, 456]）` — 名前解決版・methodIndex=0で加算結果を得る
- C14: `testInvoke_NORMAL2_NullArgs（2つ目: script=null）` — 名前解決版でscript=nullのときnullを得る
- C15: `testInvoke_NORMAL3_MultiMethod（1つ目: methodIndex=0）` — methodIndexでint版を選び333を得る
- C16: `testInvoke_NORMAL3_MultiMethod（2つ目: methodIndex=1）` — methodIndexでlong版を選び-333を得る
- C17: `testInvoke_NoSuchMethod` — 存在しないメソッド名で例外情報YAML（NoSuchMethodException）を得る
- C18: `testInvoke_ClassNotFound` — 存在しないクラス名で例外情報YAML（ClassNotFoundException、messageがクラス名）を得る
- C19: `testInvoke_TargetThrowsException` — `toBeInvoked3`に`[null, null]`を渡し、呼出し先の`NullPointerException`を原因に持つ`InvocationTargetException`の例外情報YAMLを得る
- C20: `testInvoke_ScriptError` — 構文エラーのスクリプトで、例外を送出せずに`ScriptException`の例外情報YAMLを得る
- C21: `testInvoke_MethodIndexOutOfRange` — `toBeInvoked6`（候補2件）にmethodIndex=2を指定し、`NoSuchMethodException`の例外情報YAMLを得る
- C22: `testInvokeMethod_TargetThrowsException` — Method直接版で呼出し先が例外を送出し、`IllegalStateException`（原因`InvocationTargetException`、その原因`NullPointerException`）がスローされる

列の分割方針: 1つの`@Test`内の複数`assertEquals`は互いに独立した入力パターン（前段の結果を引き継がない）であるため、すべて別列に分割しています。

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。IN/OUの行はテストコードと`InvokerService`のJavadoc・実装から起こしています。
- **2026-12-06 補強（テストコード補強）**: C18〜C22 を追加しました。既存列（C01〜C17）のIDは変えていません。
  - 行の追加: `IN-3.9`（全要素null）、`OU-2.5`・`OU-2.6`（例外情報のmessage）。`OU-2.3` は見出しにして、呼出し先の例外（`OU-2.3.1`）とスクリプト評価エラー（`OU-2.3.2`）に分けました。
  - C11・C12・C15・C16 は、テスト側で戻り値型からインデックスを決める分岐をやめ、`ReflectionResolver`が保証する固定インデックス（0 = int版、1 = long版）で書き直しました。入力と期待値は変えていません（`IN-4.1.2`・`IN-4.1.3`・`IN-4.2.2`・`IN-4.2.3` にインデックスを併記）。
- **呼出し先の例外の返し方（C19）**: 名前解決版が返すYAMLの`type`は、呼出し先の例外そのもの（`NullPointerException`）ではなく`InvocationTargetException`で、呼出し先の例外は`cause`に入ります。`IllegalStateException`の原因（`InvocationTargetException`）をYAML化する実装のためです。今の挙動として固定しています。[要確認: 利用者に見せる`type`を呼出し先の例外にするか]
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.3`（beanNameが空文字）: Javadocに「未指定(null/空)の場合は型のみで解決する」とあるが、空文字のケースはテストなし。
  - `IN-3.7`（scriptが空文字・空白のみ）: `StringUtils.hasText`で引数なし扱いになる分岐はテストなし（null は C07・C14 で確認済み）。
- **実装準拠の挙動**: C05・C06 は「引数リストが足りない・要素がnullの場合にnullを渡す」実装の挙動を確認しています。`ToolTester#toBeInvoked2`は`@Nonnull`宣言ですが内部の`submethod`がnullを返すため、結果がnullになります。[要確認: 引数不足時にnullで補う挙動を仕様として保証するか]
- **オーバーロードの順序**: 並び順（パラメータ型名の昇順）の保証は`ReflectionResolver`側のPCL（`OU-2.4`）で検証しています。本PCLの C11・C12・C15・C16 はその並びを前提にしています。
- **C17 の methodIndex**: `IN-4.2.1`（methodIndex=0）にも◯を付けていますが、メソッド名自体が存在しないため、範囲外判定（`IN-4.2.4`、C21）とは区別しています。
