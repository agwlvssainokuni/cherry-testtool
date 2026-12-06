# PCL: StubAspect（スタブ介入: StubResolver / StubInvocation）

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象: テスト用アスペクト `lib/src/test/java/cherry/testtool/aspect/StubAspect.java` 経由で、
  `lib/src/main/java/cherry/testtool/stub/StubResolver.java`・`StubInvocation.java` によるスタブ介入を検証
- テストクラス: `lib/src/test/java/cherry/testtool/stub/StubAspectTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[スタブ対象メソッド]** | | | | | | |
| IN | IN-1.1 | └ `toBeStubbed1(Integer, Integer)` | ◯ | ◯ | ◯ | | | |
| IN | IN-1.2 | └ `toBeStubbed1(BigDecimal, BigDecimal)`（同名オーバーロードの別シグネチャ） | | | | ◯ | ◯ | ◯ |
| IN | IN-2 | **[スタブ登録状態]** | | | | | | |
| IN | IN-2.1 | └ 未登録 | ◯ | | | ◯ | | |
| IN | IN-2.2 | └ 登録済み: 値を返すスクリプト `"1"` | | ◯ | | | | |
| IN | IN-2.3 | └ 登録済み: 例外を送出するスクリプト（IllegalArgumentException） | | | | | ◯ | |
| IN | IN-2.4 | └ 登録後に`clear`で解除済み | | | ◯ | | | ◯ |
| IN | IN-2.5 | └ 登録済み: 引数（`args`/`argN`）を参照するスクリプト | | | | | | |
| IN | IN-2.6 | └ 同名オーバーロードの別シグネチャだけを登録済み | | | | | | |
| IN | IN-3 | **[呼出し回数]** | | | | | | |
| IN | IN-3.1 | └ 1回 | ◯ | | | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 連続2回 | | ◯ | ◯ | | | |
| OU | OU-1 | **[戻り値]** | | | | | | |
| OU | OU-1.1 | └ 本来の処理結果（1030 + 204 = 1234） | ◯ | | ◯ | ◯ | | ◯ |
| OU | OU-1.2 | └ スタブスクリプトの評価結果（Integer 1） | | ◯ | | | | |
| OU | OU-2 | **[例外]** | | | | | | |
| OU | OU-2.1 | └ スクリプトで送出した`IllegalArgumentException`が呼出し元へ伝わる | | | | | ◯ | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testMethodInt_RETURN（登録前）` — 未登録時は本来の処理結果1234を返す
- C02: `testMethodInt_RETURN（put後の2回呼出し）` — 登録後はスクリプト評価結果1を返し、2回目も同じ結果
- C03: `testMethodInt_RETURN（clear後の2回呼出し）` — 解除後は本来の処理結果1234に戻り、2回目も同じ結果
- C04: `testMethodBigDecimal_THROWABLE（登録前）` — 未登録時は本来の処理結果BigDecimal 1234を返す
- C05: `testMethodBigDecimal_THROWABLE（put後）` — 例外を送出するスクリプトでIllegalArgumentExceptionが伝わる
- C06: `testMethodBigDecimal_THROWABLE（clear後）` — 解除後は本来の処理結果に戻る

列の分割方針: 各テストは「登録前 → put → clear」と状態を引き継ぐシナリオです。状態ごとに期待結果が異なるため、段階ごとに列を分割しました。C02・C03 の連続2回呼出しは、同じ状態で同じ結果が続くことの確認として1列にまとめています（`IN-3.2`）。

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **検証対象の範囲**: `StubAspect`はテスト側のクラス（`ToolTester`の全メソッドに`@Around`で介入）です。実質的な検証対象は、lib本体の`StubResolver`（登録判定）と`StubInvocation`（スクリプト実行）です。demoモジュールにも同名の`StubAspect`がありますが、本PCLの対象外です。廃止予定（`@Deprecated`）の`StubInterceptor`のテストはありません。
- **事前状態**: `@AfterEach`で全登録を解除しています。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-2.5`（引数を参照するスタブスクリプト）: `ScriptProcessorTest`の`testArgsBinding`・`testArgNBinding`でバインディング自体は確認済みですが、スタブ経由で実際のメソッド引数が渡ることはテストなし。付け漏れ候補です。
  - `IN-2.6`（オーバーロードの片方だけ登録）: 登録していない別シグネチャに影響しないことのテストなし。
- **戻り値の型**: C02 はスクリプト`"1"`の評価結果が`Integer`の1として返ることを確認しています。戻り値型への変換有無は`StubInvocation`の実装に依存します。[要確認: スクリプトの評価結果と戻り値型が一致しない場合の扱い（例: BigDecimal戻りのメソッドに数値スクリプト）]
