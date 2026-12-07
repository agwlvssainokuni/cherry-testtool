# PCL: WebAuthProperties

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/webconsole/src/main/java/cherry/testtool/webconsole/WebAuthProperties.java`（要素: `WebAuthProperties.UserEntry`）
- テストクラス: `client/webconsole/src/test/java/cherry/testtool/webconsole/WebAuthPropertiesTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[users]** | | | |
| IN | IN-1.1 | └ null | ◯ | | |
| IN | IN-1.2 | └ 空リスト | | ◯ | |
| IN | IN-1.3 | └ 2件（平文のパスワード、`{bcrypt}`付きのパスワード） | | | ◯ |
| OU | OU-1 | **[users()]** | | | |
| OU | OU-1.1 | └ 空リスト（nullではない） | ◯ | ◯ | |
| OU | OU-1.2 | └ 指定した2件を同じ順序で保持（username・passwordとも指定どおり） | | | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testUsersNull_BecomesEmptyList` — users が null なら空リストになる
- C02: `testUsersEmpty_KeptEmpty` — users が空リストなら空のまま
- C03: `testUsersSpecified_ContentKeptInOrder` — users を指定すると、その内容が順序どおりに保持される

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成（2026-12-07、未確定だった付け漏れ、FR12）**: 既存PCL・既存テストなし。テストクラスを新設し、C01〜C03 を作成しました。
- **テストの範囲**: コンストラクタを直接呼んで検証しています。`@ConfigurationProperties`による設定値（`cherry.testtool.web.auth.users[n].username`・`password`）のバインドは、`WebSecurityConfig*Test`で間接的に確認しています（[WebSecurityConfig](WebSecurityConfig.md)）。
- **パスワードの値**: C03 の`{bcrypt}`付きの値はテスト用のダミー文字列で、実際のBCryptハッシュではありません（このクラスは値を保持するだけで、照合はしないため）。
- **仕様由来で◯なしの行（テスト未作成）**: なし。
