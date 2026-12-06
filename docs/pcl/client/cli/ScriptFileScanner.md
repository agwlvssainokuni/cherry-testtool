# PCL: ScriptFileScanner

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/scan/ScriptFileScanner.java`
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/scan/ScriptFileScannerTest.java`
- テスト用リソース: `client/cli/src/test/resources/scriptfilescanner/`
  - `another.example.Foo/bar.js`
  - `cherry.testtool.demo.SampleService/`: `notes.txt`、`toBeInvoked0.js`、`toBeStubbed1.js`、`toBeStubbed1.1.js`、`toBeStubbed2.bad.js`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[走査対象ディレクトリ]** | | | | | |
| IN | IN-1.1 | └ クラス名ディレクトリを複数含む親ディレクトリ | ◯ | ◯ | | | |
| IN | IN-1.2 | └ クラス名ディレクトリそのもの | | | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ 存在しないディレクトリ | | | | | |
| IN | IN-1.4 | └ `*.js`が1件もない | | | | | |
| IN | IN-1.5 | └ クラス名ディレクトリの下にさらに階層がある | | | | | |
| IN | IN-2 | **[ファイル]** | | | | | |
| IN | IN-2.1 | └ `*.js`以外のファイル（notes.txt）を含む | ◯ | | | | |
| IN | IN-2.2 | └ サフィックスなし `name.js` | | | ◯ | | |
| IN | IN-2.3 | └ 数値サフィックス `name.1.js` | | | | ◯ | |
| IN | IN-2.4 | └ 数値でないサフィックス `name.bad.js` | | | | | ◯ |
| IN | IN-2.5 | └ ドットが2つ以上 `name.1.2.js` | | | | | |
| IN | IN-2.6 | └ 負の数値サフィックス `name.-1.js` | | | | | |
| OU | OU-1 | **[件数・順序]** | | | | | |
| OU | OU-1.1 | └ `*.js`のみ5件 | ◯ | | | | |
| OU | OU-1.2 | └ パス文字列の辞書順に並ぶ | ◯ | | | | |
| OU | OU-1.3 | └ 空リスト | | | | | |
| OU | OU-2 | **[className]** | | | | | |
| OU | OU-2.1 | └ ファイルの直接の親ディレクトリ名 | | ◯ | | | |
| OU | OU-3 | **[methodName / methodIndex]** | | | | | |
| OU | OU-3.1 | └ ファイル名（拡張子除く） / 0 | | | ◯ | | |
| OU | OU-3.2 | └ 最初のドットより前 / ドットより後ろの数値 | | | | ◯ | |
| OU | OU-3.3 | └ 最初のドットより前 / -1（sentinel値） | | | | | ◯ |
| OU | OU-4 | **[例外]** | | | | | |
| OU | OU-4.1 | └ `IOException`をスロー | | | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testScan_RecursiveAcrossClassDirs_SortedByPath_ExcludesNonJs` — 再帰的に走査し、`*.js`のみをパスの辞書順で返す
- C02: `testScan_ClassNameFromParentDirectory` — className が親ディレクトリ名になる
- C03: `testScan_NoDotSuffix_MethodIndexIsZero` — サフィックスなしならmethodIndexは0
- C04: `testScan_NumericSuffix_MethodIndexExtracted` — 数値サフィックスをmethodIndexとして取り出す
- C05: `testScan_NonNumericSuffix_MethodIndexIsSentinelMinusOne` — 数値でないサフィックスはmethodIndexが-1になる（例外は投げない）

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.3` / `OU-4.1`（存在しないディレクトリ）: `Files.walk`の`IOException`をそのままスローします。テストなし（呼出し側のサービスは事前に存在チェックしています）。
  - `IN-1.4` / `OU-1.3`（`*.js`なし）: 空リストを返すテストなし。
  - `IN-1.5`（深い階層）: className は「直接の親ディレクトリ名」のため、`Foo/sub/a.js`は className が`sub`になります。[要確認: この挙動を仕様として許容するか]
  - `IN-2.5`（ドットが2つ以上）: 2分割のため`"1.2"`の数値変換に失敗し、-1になる想定です。テストなし。
  - `IN-2.6`（負の数値）: `Integer.parseInt("-1")`が成功し、sentinel値と同じ-1になります。呼出し側では不正として扱われますが、`-2`などは不正値のまま通ります（呼出し側の`methodIndex < 0`判定で弾かれる）。テストなし。
- **ソート順の検証方法**: C01 は戻り値を自分でソートし直して比較しているため、「辞書順で返す」ことは確認できます。ただし期待する並びを固定値で持っていないため、どの順に並ぶかは読み取れません。
- **lib 側との仕様差**: lib の`StubConfigLoader`は数値でないサフィックスで`NumberFormatException`がそのまま出ますが、cli はこのクラスで-1にして処理を続けます。[要確認: ファイル名規則の不正時の扱いをlibと揃えるか]
