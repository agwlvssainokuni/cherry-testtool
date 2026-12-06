# PCL: StubConfigLoader

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `lib/src/main/java/cherry/testtool/stub/StubConfigLoader.java`
- テストクラス: `lib/src/test/java/cherry/testtool/stub/StubConfigLoaderTest.java`（`@SpringBootTest`、実Beanの`StubConfigLoader`・`StubRepository`を使用）
- スタブ対象: テスト用Bean `cherry.testtool.ToolTester`（スクリプトファイルはテストごとに`@TempDir`へ作成）

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[親ディレクトリ（ディレクトリ名 = クラス名）]** | | | | | | | |
| IN | IN-1.1 | └ 存在するクラス（`cherry.testtool.ToolTester`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 存在しないクラス（`cherry.testtool.ToolTesterNotExist`） | | | | ◯ | | | |
| IN | IN-1.3 | └ 走査ルートからさらに深いサブディレクトリにある | | | | | | ◯ | |
| IN | IN-1.4 | └ 走査・読込み中に`IOException`が発生する | | | | | | | |
| IN | IN-2 | **[ファイル名（メソッド名[.インデックス] + 拡張子）]** | | | | | | | |
| IN | IN-2.1 | └ サフィックスなし・オーバーロードあり（`toBeStubbed1.js`） | ◯ | | ◯ | | | | |
| IN | IN-2.2 | └ 数値サフィックス（`toBeStubbed1.1.js`） | | ◯ | | | | | |
| IN | IN-2.3 | └ サフィックスなし・単一定義（`toBeStubbed2.js`） | | | | ◯ | ◯ | ◯ | |
| IN | IN-2.4 | └ 存在しないメソッド名（`noSuchMethod.js`） | | | | | ◯ | | |
| IN | IN-2.5 | └ インデックスが範囲外（`toBeStubbed1.9.js`） | | | | | ◯ | | |
| IN | IN-2.6 | └ 数値でないサフィックス（`toBeStubbed1.bad.js`） | | | | | | | ◯ |
| IN | IN-2.7 | └ 指定した拡張子以外（`toBeInvoked0.txt`、ext = `.js`） | | | | | | ◯ | |
| IN | IN-3 | **[ファイル内容]** | | | | | | | |
| IN | IN-3.1 | └ 日本語を含むUTF-8のスクリプト | | | ◯ | | | | |
| OU | OU-1 | **[StubRepositoryへの登録]** | | | | | | | |
| OU | OU-1.1 | └ インデックス0（`(BigDecimal, BigDecimal)`版）に登録される | ◯ | | ◯ | | | | |
| OU | OU-1.2 | └ インデックス1（`(Integer, Integer)`版）に登録される | | ◯ | | | | | |
| OU | OU-1.3 | └ `StubConfig`のscriptがファイルの内容と一致する | | | ◯ | | | | |
| OU | OU-1.4 | └ `StubConfig`のengineが空文字 | | | ◯ | | | | |
| OU | OU-1.5 | └ 解決できないファイルはスキップされ、ほかのファイルは登録される | | | | ◯ | ◯ | | |
| OU | OU-1.6 | └ 指定外の拡張子のファイルは登録されない | | | | | | ◯ | |
| OU | OU-1.7 | └ サブディレクトリのファイルも登録される | | | | | | ◯ | |
| OU | OU-1.8 | └ 登録されたメソッドが期待したものだけ（余計な登録がない） | ◯ | ◯ | | ◯ | ◯ | ◯ | |
| OU | OU-2 | **[例外]** | | | | | | | |
| OU | OU-2.1 | └ 例外を送出しない | | | | ◯ | ◯ | | |
| OU | OU-2.2 | └ `NumberFormatException`を呼出し元へ送出する | | | | | | | ◯ |
| OU | OU-2.3 | └ `IOException`を呼出し元へ送出する | | | | | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testLoad_NoSuffix_RegistersIndex0` — サフィックスなしのファイルが、`ReflectionResolver`の並びで先頭（BigDecimal版）に登録される
- C02: `testLoad_NumericSuffix_RegistersThatIndex` — `.1`のファイルが、インデックス1（Integer版）に登録される
- C03: `testLoad_ScriptIsFileContentAndEngineIsEmpty` — 登録されたscriptがファイル内容（日本語を含むUTF-8）と一致し、engineが空文字
- C04: `testLoad_ClassNotFound_SkipsAndContinues` — 存在しないクラス名のディレクトリはスキップされ、`ToolTester`側は登録される
- C05: `testLoad_MethodNotFoundOrIndexOutOfRange_SkipsAndContinues` — 存在しないメソッド名・範囲外インデックスのファイルはスキップされ、ほかは登録される
- C06: `testLoad_OtherExtensionIgnored_SubdirectoryLoaded` — `.txt`は無視され、深いサブディレクトリの`.js`は登録される
- C07: `testLoad_NonNumericSuffix_ThrowsNumberFormatException` — 数値でないサフィックスで`NumberFormatException`が送出される

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 2026-12-06（テストコード補強）。テストクラスの新設に合わせて作成しました。IN/OUの行はテストコードと`StubConfigLoader`のJavadoc・実装から起こしています。
- **今の挙動の固定（C07）**: 数値でないサフィックスは`Long.parseLong`の`NumberFormatException`がそのまま送出され、読込み全体が止まります（それより前に処理したファイルは登録済みのまま）。cli の`ScriptFileScanner`は同じファイルをインデックス-1として扱って処理を続けるため、挙動が揃っていません。本体は変えず、今の挙動をテストで固定しました。[要確認: [README](../README.md)「ファイル名規則の違反の扱い」]
- **メソッド未検出の扱い（C05）**: Javadocは「クラス未検出の場合は空」とだけ書いていますが、メソッド未検出・インデックス範囲外も空（スキップ、ログなし）になります。クラス未検出は警告ログを出しますが、メソッド未検出はログを出しません。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.4` / `OU-2.3`（`IOException`）: 走査・読込みの失敗はテストなし（優先度「高」の対象外）。
- **他クラスとの分担**: インデックスの並び順そのものは`ReflectionResolver`のPCL（`OU-2.4`）で検証しています。登録後のスタブの働き（呼出し時に戻り値を差し替える）は`StubAspect`のPCLの対象です。
