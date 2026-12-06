# PCL: ReflectionResolver

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `lib/src/main/java/cherry/testtool/reflect/ReflectionResolver.java`
- テストクラス: `lib/src/test/java/cherry/testtool/reflect/ReflectionResolverTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼出しAPI]** | | | | | | | |
| IN | IN-1.1 | └ `resolveBeanName(String)`（FQCN指定） | ◯ | ◯ | | | | | |
| IN | IN-1.2 | └ `resolveBeanName(Class)` | | | | | | | |
| IN | IN-1.3 | └ `resolveMethod(String, String)`（FQCN指定） | | | ◯ | ◯ | | | |
| IN | IN-1.4 | └ `resolveMethod(Class, String)` | | | | | ◯ | ◯ | ◯ |
| IN | IN-2 | **[クラス名]** | | | | | | | |
| IN | IN-2.1 | └ 存在し、Bean登録されたクラス（ToolTester） | ◯ | | ◯ | | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 存在しないクラス（ToolTester + "NotExist"） | | ◯ | | ◯ | | | |
| IN | IN-2.3 | └ 存在するがBean登録されていないクラス | | | | | | | |
| IN | IN-3 | **[メソッド名]** | | | | | | | |
| IN | IN-3.1 | └ 単一定義のメソッド（toBeInvoked0） | | | ◯ | | | | |
| IN | IN-3.2 | └ オーバーロードのあるメソッド・プリミティブ型の引数（toBeInvoked6: `long,long` / `int,int`） | | | | | ◯ | | |
| IN | IN-3.4 | └ オーバーロードのあるメソッド・参照型の引数（toBeStubbed1: `Integer,Integer` / `BigDecimal,BigDecimal`。宣言順は`Integer`版が先） | | | | | | ◯ | |
| IN | IN-3.3 | └ 存在しないメソッド名 | | | | | | | ◯ |
| OU | OU-1 | **[resolveBeanNameの結果]** | | | | | | | |
| OU | OU-1.1 | └ 件数が1 | ◯ | | | | | | |
| OU | OU-1.2 | └ 先頭要素が"toolTester" | ◯ | | | | | | |
| OU | OU-1.3 | └ 空リスト（Bean未登録） | | | | | | | |
| OU | OU-2 | **[resolveMethodの結果]** | | | | | | | |
| OU | OU-2.1 | └ 件数が1 | | | ◯ | | | | |
| OU | OU-2.2 | └ 引数の個数が0 | | | ◯ | | | | |
| OU | OU-2.3 | └ 戻り値の型がvoid | | | ◯ | | | | |
| OU | OU-2.6 | └ 件数が2（オーバーロードをすべて含む） | | | | | ◯ | ◯ | |
| OU | OU-2.4 | └ オーバーロードがパラメータ型名の昇順で並ぶ | | | | | ◯ | ◯ | |
| OU | OU-2.4.1 | 　└ `int,int`（インデックス0）→ `long,long`（インデックス1）。戻り値型も各版のもの | | | | | ◯ | | |
| OU | OU-2.4.2 | 　└ `BigDecimal,BigDecimal`（インデックス0）→ `Integer,Integer`（インデックス1） | | | | | | ◯ | |
| OU | OU-2.5 | └ 空リスト（メソッド未検出） | | | | | | | ◯ |
| OU | OU-3 | **[例外]** | | | | | | | |
| OU | OU-3.1 | └ `ClassNotFoundException`をスロー | | ◯ | | ◯ | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testResolveBeanName` — FQCNからBean名"toolTester"が1件解決される
- C02: `testResolveBeanName_ClassNotFound` — 存在しないクラスで`ClassNotFoundException`
- C03: `testResolveMethod` — 単一定義メソッドが1件、引数0個・戻り値voidで解決される
- C04: `testResolveMethod_ClassNotFound` — 存在しないクラスで`ClassNotFoundException`
- C05: `testResolveMethod_OverloadOrder_Primitive` — `toBeInvoked6`の2件が`(int, int)`→`(long, long)`の順で並ぶ（各要素のパラメータ型・戻り値型を検証）
- C06: `testResolveMethod_OverloadOrder_Reference` — `toBeStubbed1`の2件が`(BigDecimal, BigDecimal)`→`(Integer, Integer)`の順で並ぶ（宣言順とは逆）
- C07: `testResolveMethod_MethodNotFound` — 存在しないメソッド名で空リスト

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **2026-12-06 補強（テストコード補強）**: C05〜C07 を追加しました。既存列（C01〜C04）のIDは変えていません。
  - `IN-3.2` の表記を「プリミティブ型の引数」に絞り、参照型のオーバーロードを `IN-3.4` として追加しました（IDは追加順のため `IN-3.3` の前に置いています）。
  - `OU-2.4` の下に並びの具体値（`OU-2.4.1`・`OU-2.4.2`）を、件数の確認として `OU-2.6` を追加しました。
  - この並び（0 = `int`版、1 = `long`版）を前提に、`InvokerServiceTest` の `testMethodIndex`・`testInvoke_NORMAL3_MultiMethod` を固定インデックスに書き直しています（[InvokerService](InvokerService.md)を参照）。
- **C04 のメソッド名**: テストは`"toBeInvoked6"`を渡していますが、クラスのロードで先に例外となりメソッド名は評価されないため、`IN-3.2` には◯を付けていません。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.2`（`resolveBeanName(Class)`）: 本テストでは直接呼んでいません。
  - `IN-2.3` / `OU-1.3`（Bean未登録クラス）: テストなし。
