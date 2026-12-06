# PCL: WebSecurityConfig

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/webconsole/src/main/java/cherry/testtool/webconsole/WebSecurityConfig.java`（設定: `WebAuthProperties`）
- テストクラス:
  - `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigAuthDisabledTest.java`（ユーザー未設定）
  - `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigAuthEnabledTest.java`（ユーザー2件を設定）

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認証ユーザー設定（cherry.testtool.web.auth.users）]** | | | | | |
| IN | IN-1.1 | └ 未設定 | ◯ | | | | |
| IN | IN-1.2 | └ 2件設定（パスワードは平文） | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ `{bcrypt}`付きのハッシュで設定 | | | | | |
| IN | IN-2 | **[Authorizationヘッダ]** | | | | | |
| IN | IN-2.1 | └ なし | ◯ | ◯ | | | |
| IN | IN-2.2 | └ 1人目の正しい認証情報（testuser / testpass） | | | ◯ | | |
| IN | IN-2.3 | └ 2人目の正しい認証情報（seconduser / secondpass） | | | | ◯ | |
| IN | IN-2.4 | └ 正しいユーザー名・誤ったパスワード | | | | | ◯ |
| IN | IN-2.5 | └ 存在しないユーザー名 | | | | | |
| IN | IN-2.6 | └ 他ユーザーのパスワード（testuser / secondpass） | | | | | |
| IN | IN-3 | **[アクセス先]** | | | | | |
| IN | IN-3.1 | └ `/`（SPA配信） | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ `/testtool/**`（APIプロキシ） | | | | | |
| IN | IN-3.3 | └ POSTリクエスト | | | | | |
| OU | OU-1 | **[HTTPステータス]** | | | | | |
| OU | OU-1.1 | └ 200 | ◯ | | ◯ | ◯ | |
| OU | OU-1.2 | └ 401 | | ◯ | | | ◯ |
| OU | OU-2 | **[その他の応答]** | | | | | |
| OU | OU-2.1 | └ `WWW-Authenticate: Basic`ヘッダを返す | | | | | |
| OU | OU-2.2 | └ セッションを作らない（STATELESS） | | | | | |
| OU | OU-2.3 | └ CSRFトークンなしのPOSTが拒否されない | | | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `WebSecurityConfigAuthDisabledTest#testNoAuthHeader_AccessibleWhenCredentialsNotConfigured` — ユーザー未設定なら認証なしでアクセスできる（後方互換）
- C02: `WebSecurityConfigAuthEnabledTest#testNoAuthHeader_Returns401` — ユーザー設定ありで認証ヘッダがなければ401
- C03: `WebSecurityConfigAuthEnabledTest#testCorrectCredentials_ReturnsOk` — 1人目の正しい認証情報で200
- C04: `WebSecurityConfigAuthEnabledTest#testSecondUserCredentials_ReturnsOk` — 2人目の正しい認証情報でも200
- C05: `WebSecurityConfigAuthEnabledTest#testWrongPassword_Returns401` — 誤ったパスワードは401

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。2つのテストクラスを1つのPCLにまとめています（設定の有無を`IN-1`で区別）。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.3`（`{bcrypt}`付きパスワード）: Javadocと`application.yml`のコメントで「平文、または`{bcrypt}`付きのBCryptハッシュ」と案内していますが、BCrypt側のテストがありません。`DelegatingPasswordEncoder`の設定を誤ると気づけないため、付け漏れの優先度が高い候補です。
  - `IN-2.5`（存在しないユーザー）、`IN-2.6`（他ユーザーのパスワード）: テストなし。
  - `IN-3.2`（`/testtool/**`）: Javadocは「`/testtool/**`を含む全パス」に認証をかけるとしていますが、テストは`/`のみです。APIプロキシ側にも認証がかかることの確認がありません。
  - `IN-3.3` / `OU-2.3`（CSRF無効）: SPAからのPOSTに必要な設定ですが、テストなし。
  - `OU-2.1`（`WWW-Authenticate`）、`OU-2.2`（STATELESS）: テストなし。
- **ユーザー未設定時**: C01 は`/`のみです。認証なしで`/testtool/**`へ届くことは、`GatewayRouteConfig`のPCLで扱います。
