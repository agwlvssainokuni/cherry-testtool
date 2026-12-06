# PCL: ScriptProcessor

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `lib/src/main/java/cherry/testtool/script/ScriptProcessor.java`
- テストクラス: `lib/src/test/java/cherry/testtool/script/ScriptProcessorTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[スクリプト内容]** | | | | | | | |
| IN | IN-1.1 | └ JS配列リテラル `[1, 2, 3]` | ◯ | | | | | | |
| IN | IN-1.2 | └ `Java.type`でJavaクラスを利用（`Arrays.asList`） | | ◯ | | | | | |
| IN | IN-1.3 | └ `args[0]`を参照 | | | | ◯ | | | |
| IN | IN-1.4 | └ `arg0` / `arg1`を参照 | | | | | ◯ | | |
| IN | IN-1.5 | └ オブジェクトリテラル `({name: 'test', value: 42})` | | | | | | ◯ | |
| IN | IN-1.6 | └ `appctx`（ApplicationContext）を参照 | | | | | | | ◯ |
| IN | IN-1.7 | └ 評価エラーとなるスクリプト | | | | | | | |
| IN | IN-2 | **[エンジン名]** | | | | | | | |
| IN | IN-2.1 | └ 空文字（既定エンジン） | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ null（既定エンジン） | | | | | | | |
| IN | IN-2.3 | └ 明示指定（例: "js"） | | | | | | | |
| IN | IN-3 | **[可変長引数 args]** | | | | | | | |
| IN | IN-3.1 | └ なし | ◯ | ◯ | | | | ◯ | ◯ |
| IN | IN-3.2 | └ 1個（"hello"） | | | | ◯ | | | |
| IN | IN-3.3 | └ 2個（1, 2） | | | | | ◯ | | |
| IN | IN-4 | **[実行環境]** | | | | | | | |
| IN | IN-4.1 | └ JVMに登録された"js"エンジン（ScriptProcessorを経由しない） | | | ◯ | | | | |
| OU | OU-1 | **[評価結果]** | | | | | | | |
| OU | OU-1.1 | └ `List`で`[1, 2, 3]`と等しい | ◯ | ◯ | | | | | |
| OU | OU-1.2 | └ `"hello processed"` | | | | ◯ | | | |
| OU | OU-1.3 | └ `3`（Integer） | | | | | ◯ | | |
| OU | OU-1.4 | └ `Map`で`name`が"test" | | | | | | ◯ | |
| OU | OU-1.5 | └ `Map`で`value`が42 | | | | | | ◯ | |
| OU | OU-1.6 | └ `Integer`型で0より大きい | | | | | | | ◯ |
| OU | OU-2 | **[スクリプトエンジン情報]** | | | | | | | |
| OU | OU-2.1 | └ エンジン名が"Graal.js" | | | ◯ | | | | |
| OU | OU-2.2 | └ エンジンバージョンが"25.5.5.0.3" | | | ◯ | | | | |
| OU | OU-3 | **[例外]** | | | | | | | |
| OU | OU-3.1 | └ `ScriptException`をスロー | | | | | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testJsArray` — JS配列リテラルがJavaの`List`として返る
- C02: `testJavaType` — `Java.type`で取得したJavaクラスを呼び出せる
- C03: `testEngineVersion` — GraalVM JSのエンジン名・バージョンを固定値で検証する（依存更新の検知用）
- C04: `testArgsBinding` — 可変長引数を`args[0]`で参照できる（スタブ設定の典型パターン）
- C05: `testArgNBinding` — 可変長引数を`arg0`、`arg1`で個別に参照できる
- C06: `testObjectLiteral` — オブジェクトリテラルが`Map`として返る（READMEのオブジェクト生成例）
- C07: `testAppctxBinding` — `appctx`バインディング経由でApplicationContextを呼び出せる

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **C03 の位置づけ**: `testEngineVersion`は`ScriptProcessor`を経由せず`ScriptEngineManager`を直接参照しています。そのため条件は`IN-4.1`として独立させ、`IN-2`（エンジン名指定）・`IN-3`（引数）には◯を付けていません。
- **既定エンジンの選択**: `ScriptProcessor`は「JVM上で最初に見つかったエンジン」を既定とします。C01〜C02、C04〜C07 はそれがGraal.jsであることを前提にしています。[要確認: 複数のスクリプトエンジンがクラスパスにある場合の既定エンジンの扱い]
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.7` / `OU-3.1`（評価エラー時の`ScriptException`）: テストなし。
  - `IN-2.2`（engineName = null）: Javadoc・実装上は既定エンジンになるが、テストなし（呼出し元の`InvokerServiceTest`・`StubAspectTest`も空文字のみ）。
  - `IN-2.3`（エンジン名の明示指定）: テストなし。
- **バージョン固定の検証**: C03 はGraalVM JSを更新するたびに期待値の更新が必要になります（テストコメントのとおり、変更の検知が目的）。
