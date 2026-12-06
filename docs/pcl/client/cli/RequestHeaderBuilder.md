# PCL: RequestHeaderBuilder

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/client/RequestHeaderBuilder.java`
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/client/RequestHeaderBuilderTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[basicAuth]** | | | | | | |
| IN | IN-1.1 | └ `"user:pass"` | ◯ | | | ◯ | | |
| IN | IN-1.2 | └ null | | ◯ | ◯ | | ◯ | ◯ |
| IN | IN-1.3 | └ 空文字・空白のみ | | | | | | |
| IN | IN-1.4 | └ 非ASCII文字を含む（UTF-8でエンコード） | | | | | | |
| IN | IN-2 | **[追加ヘッダ headers]** | | | | | | |
| IN | IN-2.1 | └ 空リスト | ◯ | | | | ◯ | |
| IN | IN-2.2 | └ `Name: Value`形式が1件 | | | | ◯ | | |
| IN | IN-2.3 | └ 値の前後に空白あり `"X-Custom:  value  "` | | ◯ | | | | |
| IN | IN-2.4 | └ 複数件 `"X-One: 1"`, `"X-Two: 2"` | | | ◯ | | | |
| IN | IN-2.5 | └ コロンなし `"foo"` | | | | | | ◯ |
| IN | IN-2.6 | └ 値にコロンを含む（例: `"X-Url: http://a:8080"`） | | | | | | |
| IN | IN-2.7 | └ 同名ヘッダを複数指定 | | | | | | |
| OU | OU-1 | **[Authorizationヘッダ]** | | | | | | |
| OU | OU-1.1 | └ `"Basic " + Base64("user:pass")` | ◯ | | | ◯ | | |
| OU | OU-1.2 | └ 設定されない（null） | | | | | ◯ | |
| OU | OU-2 | **[追加ヘッダ]** | | | | | | |
| OU | OU-2.1 | └ 指定した名前で値が設定される | | ◯ | ◯ | ◯ | | |
| OU | OU-2.2 | └ 名前・値の前後の空白がtrimされる | | ◯ | | | | |
| OU | OU-2.3 | └ 複数ヘッダがそれぞれ設定される | | | ◯ | | | |
| OU | OU-2.4 | └ コロンなしはヘッダ名として扱い、値は空文字 | | | | | | ◯ |
| OU | OU-2.5 | └ 最初のコロンで分割し、値側のコロンは保持 | | | | | | |
| OU | OU-2.6 | └ 同名ヘッダの値がすべて保持される | | | | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testBuild_BasicAuthEncoded` — BASIC認証情報がBase64エンコードされたAuthorizationヘッダになる
- C02: `testBuild_HeaderParsed_TrimmedNameAndValue` — 値の前後の空白がtrimされる
- C03: `testBuild_MultipleHeaders` — 複数の追加ヘッダがそれぞれ設定される
- C04: `testBuild_BasicAuthAndHeadersCombined` — BASIC認証と追加ヘッダを同時に指定できる
- C05: `testBuild_NullBasicAuth_NoAuthorizationHeader` — basicAuthがnullならAuthorizationヘッダを付けない
- C06: `testBuild_HeaderWithoutColon_TreatedAsNameWithEmptyValue` — コロンなしの指定は値が空文字のヘッダになる

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.3`（basicAuthが空文字・空白のみ）: 実装は`StringUtils.hasText`で判定し、Authorizationを付けません。テストなし。
  - `IN-1.4`（非ASCII）: 実装はUTF-8でエンコードしますが、テストの期待値は`getBytes()`（既定文字コード）で作っています。ASCIIのみのため現状は一致しますが、非ASCIIのテストはありません。
  - `IN-2.6` / `OU-2.5`（値にコロンを含む）: Javadocの「最初の`:`で分割」を確認するテストがありません。URLやポート番号を値に持つヘッダで重要なため、付け漏れ候補です。
  - `IN-2.7` / `OU-2.6`（同名ヘッダの複数指定）: `MultiValueMap`への追加で両方保持される想定ですが、テストなし。
- **C02 の検証範囲**: テスト名は「名前と値のtrim」ですが、入力`"X-Custom:  value  "`は名前側に空白がないため、実際に確認しているのは値のtrimだけです。
