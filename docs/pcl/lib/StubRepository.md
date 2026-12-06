# PCL: StubRepository

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `lib/src/main/java/cherry/testtool/stub/StubRepository.java`
- テストクラス: `lib/src/test/java/cherry/testtool/stub/StubRepositoryTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[操作前のリポジトリ状態]** | | | |
| IN | IN-1.1 | └ 対象メソッドは未登録（登録なし） | ◯ | ◯ | |
| IN | IN-1.2 | └ 対象メソッドを登録済み | | | ◯ |
| IN | IN-1.3 | └ 対象外の別メソッドを登録済み | | | |
| IN | IN-2 | **[操作]** | | | |
| IN | IN-2.1 | └ 操作なし（状態の参照のみ） | ◯ | | |
| IN | IN-2.2 | └ `put(method, new StubConfig("123", ""))` | | ◯ | |
| IN | IN-2.3 | └ `clear(method)` | | | ◯ |
| IN | IN-2.4 | └ 同一メソッドへ再度`put`（上書き） | | | |
| IN | IN-2.5 | └ 未登録メソッドを`clear` | | | |
| OU | OU-1 | **[contains(method)]** | | | |
| OU | OU-1.1 | └ false | ◯ | | ◯ |
| OU | OU-1.2 | └ true | | ◯ | |
| OU | OU-2 | **[get(method)]** | | | |
| OU | OU-2.1 | └ nullでない | | ◯ | |
| OU | OU-2.2 | └ 登録したStubConfigと同じ内容（script / engine） | | | |
| OU | OU-2.3 | └ null（未登録） | | | |
| OU | OU-3 | **[getStubbedMethod()]** | | | |
| OU | OU-3.1 | └ 空 | ◯ | | ◯ |
| OU | OU-3.2 | └ 1件で、要素が対象メソッドと一致 | | ◯ | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `test（事前検証: 定義なし）` — 初期状態で未登録であること
- C02: `test（put後の検証: 定義あり）` — 登録後に参照系がすべて登録ありを返すこと
- C03: `test（clear後の検証: 定義なし）` — 解除後に未登録へ戻ること

列の分割方針: `test`は「事前 → put → clear」と前段の状態を引き継ぐ一連のシナリオです。状態ごとに確認内容が異なるため、段階ごとに3列へ分割しました（C02 は C01 の、C03 は C02 の結果を前提にします）。

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **事前状態**: `@AfterEach`で全登録を解除しているため、各テストは未登録の状態から始まります。対象メソッドは`@BeforeEach`で取得する`ToolTester#toBeStubbed1(Integer, Integer)`です。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.3`（他メソッドが登録済み）: 複数メソッドの登録・個別解除のテストなし。
  - `IN-2.4`（上書き）: Javadocに「登録（または上書き）する」とあるが、テストなし。
  - `IN-2.5`（未登録メソッドのclear）: 例外にならないことのテストなし。
  - `OU-2.2`（登録内容の一致）: C02 は`assertNotNull`のみで、script・engineの内容は検証していません。付け漏れ候補です。
  - `OU-2.3`（未登録時にnull）: Javadocで`@Nullable`と明記されているが、未登録時の`get`はテストなし。
- **スレッド安全性**: 実装は`HashMap`です。並行アクセスはPCLの対象外としました。[要確認: Webからの同時更新を考慮する必要があるか]
