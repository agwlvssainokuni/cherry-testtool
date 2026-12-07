# PCL: RequestHeaderBuilder

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/client/RequestHeaderBuilder.java`
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/client/RequestHeaderBuilderTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[basicAuth]** | | | | | | | | | | | |
| IN | IN-1.1 | └ `"user:pass"` | ◯ | | | ◯ | | | | | | | |
| IN | IN-1.2 | └ null | | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-1.3 | └ 空文字 | | | | | | | | | ◯ | | |
| IN | IN-1.5 | └ 空白のみ（`"   "`） | | | | | | | | | | ◯ | |
| IN | IN-1.4 | └ 非ASCII文字を含む（`"ユーザー:パスワード"`） | | | | | | | | | | | ◯ |
| IN | IN-2 | **[追加ヘッダ headers]** | | | | | | | | | | | |
| IN | IN-2.1 | └ 空リスト | ◯ | | | | ◯ | | | | ◯ | | ◯ |
| IN | IN-2.2 | └ `Name: Value`形式が1件 | | | | ◯ | | | | | | ◯ | |
| IN | IN-2.3 | └ 値の前後に空白あり `"X-Custom:  value  "` | | ◯ | | | | | | | | | |
| IN | IN-2.4 | └ 複数件 `"X-One: 1"`, `"X-Two: 2"` | | | ◯ | | | | | | | | |
| IN | IN-2.5 | └ コロンなし `"foo"` | | | | | | ◯ | | | | | |
| IN | IN-2.6 | └ 値にコロンを含む（`"X-Url: http://a:8080"`） | | | | | | | ◯ | | | | |
| IN | IN-2.7 | └ 同名ヘッダを複数指定（`"X-Multi: first"`, `"X-Multi: second"`） | | | | | | | | ◯ | | | |
| OU | OU-1 | **[Authorizationヘッダ]** | | | | | | | | | | | |
| OU | OU-1.1 | └ `"Basic " + Base64("user:pass")` | ◯ | | | ◯ | | | | | | | |
| OU | OU-1.2 | └ 設定されない（null） | | | | | ◯ | | | | ◯ | ◯ | |
| OU | OU-1.3 | └ `"Basic " + Base64(UTF-8のバイト列)`（ISO-8859-1でエンコードした値とは一致しない） | | | | | | | | | | | ◯ |
| OU | OU-2 | **[追加ヘッダ]** | | | | | | | | | | | |
| OU | OU-2.1 | └ 指定した名前で値が設定される | | ◯ | ◯ | ◯ | | | | | | ◯ | |
| OU | OU-2.2 | └ 名前・値の前後の空白がtrimされる | | ◯ | | | | | | | | | |
| OU | OU-2.3 | └ 複数ヘッダがそれぞれ設定される | | | ◯ | | | | | | | | |
| OU | OU-2.4 | └ コロンなしはヘッダ名として扱い、値は空文字 | | | | | | ◯ | | | | | |
| OU | OU-2.5 | └ 最初のコロンで分割し、値側のコロンは保持（値は`http://a:8080`の1件、ヘッダは1種類） | | | | | | | ◯ | | | | |
| OU | OU-2.6 | └ 同名ヘッダの値がすべて、指定順に保持される | | | | | | | | ◯ | | | |
| OU | OU-2.7 | └ ヘッダが1つも設定されない | | | | | | | | | ◯ | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testBuild_BasicAuthEncoded` — BASIC認証情報がBase64エンコードされたAuthorizationヘッダになる
- C02: `testBuild_HeaderParsed_TrimmedNameAndValue` — 値の前後の空白がtrimされる
- C03: `testBuild_MultipleHeaders` — 複数の追加ヘッダがそれぞれ設定される
- C04: `testBuild_BasicAuthAndHeadersCombined` — BASIC認証と追加ヘッダを同時に指定できる
- C05: `testBuild_NullBasicAuth_NoAuthorizationHeader` — basicAuthがnullならAuthorizationヘッダを付けない
- C06: `testBuild_HeaderWithoutColon_TreatedAsNameWithEmptyValue` — コロンなしの指定は値が空文字のヘッダになる
- C07: `testBuild_HeaderValueContainsColon_SplitAtFirstColon` — 値にコロンを含むヘッダを最初のコロンで分割し、値側のコロンを保持する
- C08: `testBuild_SameHeaderNameRepeated_AllValuesKept` — 同名ヘッダを複数指定すると、値がすべて指定順に保持される
- C09: `testBuild_EmptyBasicAuth_NoAuthorizationHeader` — basicAuthが空文字ならAuthorizationヘッダを付けない（ヘッダは空）
- C10: `testBuild_BlankBasicAuth_NoAuthorizationHeader` — basicAuthが空白のみならAuthorizationヘッダを付けない（追加ヘッダは設定される）
- C11: `testBuild_NonAsciiBasicAuth_EncodedAsUtf8` — 非ASCII文字を含むbasicAuthをUTF-8でエンコードする

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **2026-12-07 補強（優先度「中」M5）**: C07〜C11 を追加しました。既存列（C01〜C06）のIDは変えていません。
  - 行の追加: `IN-1.5`（`IN-1.3`「空文字・空白のみ」から空白のみを分離し、`IN-1.3`は空文字に限定）、`OU-1.3`（UTF-8でのエンコード）、`OU-2.7`（ヘッダが1つもない）。`IN-1.4`・`IN-2.6`・`IN-2.7`・`OU-2.6` に具体的な入力値・指定順を併記しました。
  - C11 は、期待値をUTF-8のバイト列から作るだけでなく、ISO-8859-1でエンコードした値（非ASCII文字が`?`になる）と一致しないことも確認しています。既定文字コードに依存しない検証です。
- **仕様由来で◯なしの行（テスト未作成）**: なし（2026-12-07の補強で解消）。
- **C02 の検証範囲**: テスト名は「名前と値のtrim」ですが、入力`"X-Custom:  value  "`は名前側に空白がないため、実際に確認しているのは値のtrimだけです。
- **C01・C04 の期待値**: 既存のテストは期待値を`getBytes()`（既定文字コード）で作っています。ASCIIのみのため結果は同じです（UTF-8であることは C11 で確認）。
