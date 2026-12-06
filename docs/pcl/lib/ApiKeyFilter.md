# PCL: ApiKeyFilter

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `lib/src/main/java/cherry/testtool/web/ApiKeyFilter.java`
- テストクラス: `lib/src/test/java/cherry/testtool/web/ApiKeyFilterTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[APIキーヘッダ（X-Cherry-Testtool-Api-Key）の値]** | | | |
| IN | IN-1.1 | └ 期待キーと一致（"secret-key"） | ◯ | | |
| IN | IN-1.2 | └ 期待キーと不一致（"wrong-key"） | | ◯ | |
| IN | IN-1.3 | └ ヘッダなし（null） | | | ◯ |
| IN | IN-1.4 | └ 空文字 | | | |
| IN | IN-1.5 | └ 期待キーの前方一致・長さ違い（例: "secret-key2"） | | | |
| OU | OU-1 | **[後続のフィルタチェーン]** | | | |
| OU | OU-1.1 | └ `chain.doFilter(request, response)`が呼ばれる | ◯ | | |
| OU | OU-1.2 | └ `chain.doFilter`が呼ばれない | | ◯ | ◯ |
| OU | OU-2 | **[レスポンス]** | | | |
| OU | OU-2.1 | └ `sendError(401)`が呼ばれる | | ◯ | ◯ |
| OU | OU-2.2 | └ `sendError(int)`が呼ばれない | ◯ | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testMatchingKey_PassesThrough` — キーが一致すればチェーンへ通し、エラーを返さない
- C02: `testMismatchedKey_Returns401` — キーが不一致なら401を返し、チェーンへ通さない
- C03: `testMissingHeader_Returns401` — ヘッダがなければ401を返し、チェーンへ通さない

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.4`（空文字）: 実装上はnullと同様に空バイト列として比較され401になりますが、テストなし。
  - `IN-1.5`（前方一致・長さ違い）: 定数時間比較（`MessageDigest.isEqual`）で長さ違いも不一致になることのテストなし。
- **OU-2.2 の検証範囲**: C01 は`verify(response, never()).sendError(any(Integer.class))`で、引数1つの`sendError(int)`のみを確認しています。`sendError(int, String)`は検証していません（実装は前者のみを使用）。
- **他クラスとの分担**: フィルタの登録（`/testtool/**`への適用、キー未設定時の無効化など）は`TesttoolAutoConfiguration`の責務で、このPCLの対象外です。lib内にそのテストはありません。webconsole側の`WebSecurityConfigAuthEnabledTest`・`WebSecurityConfigAuthDisabledTest`はwebconsoleのPCLで扱います。
