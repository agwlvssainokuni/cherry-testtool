# PCL: ReflectionResolver

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `lib/src/main/java/cherry/testtool/reflect/ReflectionResolver.java`
- テストクラス: `lib/src/test/java/cherry/testtool/reflect/ReflectionResolverTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼出しAPI]** | | | | |
| IN | IN-1.1 | └ `resolveBeanName(String)`（FQCN指定） | ◯ | ◯ | | |
| IN | IN-1.2 | └ `resolveBeanName(Class)` | | | | |
| IN | IN-1.3 | └ `resolveMethod(String, String)`（FQCN指定） | | | ◯ | ◯ |
| IN | IN-1.4 | └ `resolveMethod(Class, String)` | | | | |
| IN | IN-2 | **[クラス名]** | | | | |
| IN | IN-2.1 | └ 存在し、Bean登録されたクラス（ToolTester） | ◯ | | ◯ | |
| IN | IN-2.2 | └ 存在しないクラス（ToolTester + "NotExist"） | | ◯ | | ◯ |
| IN | IN-2.3 | └ 存在するがBean登録されていないクラス | | | | |
| IN | IN-3 | **[メソッド名]** | | | | |
| IN | IN-3.1 | └ 単一定義のメソッド（toBeInvoked0） | | | ◯ | |
| IN | IN-3.2 | └ オーバーロードのあるメソッド（toBeInvoked6） | | | | |
| IN | IN-3.3 | └ 存在しないメソッド名 | | | | |
| OU | OU-1 | **[resolveBeanNameの結果]** | | | | |
| OU | OU-1.1 | └ 件数が1 | ◯ | | | |
| OU | OU-1.2 | └ 先頭要素が"toolTester" | ◯ | | | |
| OU | OU-1.3 | └ 空リスト（Bean未登録） | | | | |
| OU | OU-2 | **[resolveMethodの結果]** | | | | |
| OU | OU-2.1 | └ 件数が1 | | | ◯ | |
| OU | OU-2.2 | └ 引数の個数が0 | | | ◯ | |
| OU | OU-2.3 | └ 戻り値の型がvoid | | | ◯ | |
| OU | OU-2.4 | └ オーバーロードがパラメータ型名の昇順で並ぶ | | | | |
| OU | OU-2.5 | └ 空リスト（メソッド未検出） | | | | |
| OU | OU-3 | **[例外]** | | | | |
| OU | OU-3.1 | └ `ClassNotFoundException`をスロー | | ◯ | | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testResolveBeanName` — FQCNからBean名"toolTester"が1件解決される
- C02: `testResolveBeanName_ClassNotFound` — 存在しないクラスで`ClassNotFoundException`
- C03: `testResolveMethod` — 単一定義メソッドが1件、引数0個・戻り値voidで解決される
- C04: `testResolveMethod_ClassNotFound` — 存在しないクラスで`ClassNotFoundException`

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **C04 のメソッド名**: テストは`"toBeInvoked6"`を渡していますが、クラスのロードで先に例外となりメソッド名は評価されないため、`IN-3.2` には◯を付けていません。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.2` / `IN-1.4`（Class指定版）: 本テストでは直接呼んでいません。`IN-1.4`は`InvokerServiceTest`がテストの準備に使っていますが、その結果は検証対象ではありません。
  - `IN-2.3` / `OU-1.3`（Bean未登録クラス）: テストなし。
  - `IN-3.2` / `OU-2.4`（オーバーロードの並び順）: Javadocで「パラメータ型名でソートして決定的な順序を保証する」と明記され、`methodIndex`指定（`InvokerService`、`TesttoolController`、`StubConfigLoader`）の前提になっていますが、順序を検証するテストはありません。付け漏れの優先度が高い候補です。
  - `IN-3.3` / `OU-2.5`（メソッド未検出）: 空リストを返す挙動のテストなし。
