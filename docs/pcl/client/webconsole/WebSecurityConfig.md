# PCL: WebSecurityConfig

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/webconsole/src/main/java/cherry/testtool/webconsole/WebSecurityConfig.java`（設定: `WebAuthProperties`）
- テストクラス:
  - `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigAuthDisabledTest.java`（ユーザー未設定）
  - `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigAuthEnabledTest.java`（ユーザー2件を設定、`/testtool/**`の転送先はWireMockのダミーbackend）
  - `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigBcryptTest.java`（`{bcrypt}`付きハッシュのユーザー1件を設定）

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認証ユーザー設定（cherry.testtool.web.auth.users）]** | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 未設定 | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ 2件設定（パスワードは平文） | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ `{bcrypt}`付きのハッシュで設定 | | | | | | | | ◯ | ◯ | ◯ | | | | | | |
| IN | IN-2 | **[Authorizationヘッダ]** | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ なし | ◯ | ◯ | | | | ◯ | | | | | | | ◯ | | | |
| IN | IN-2.2 | └ 1人目の正しい認証情報（testuser / testpass） | | | ◯ | | | | ◯ | | | | | | | | ◯ | |
| IN | IN-2.3 | └ 2人目の正しい認証情報（seconduser / secondpass） | | | | ◯ | | | | | | | | | | | | ◯ |
| IN | IN-2.7 | └ `{bcrypt}`設定ユーザーの正しいパスワード（bcryptuser / テスト用ダミーパスワード） | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.4 | └ 正しいユーザー名・誤ったパスワード | | | | | ◯ | | | | ◯ | | | | | ◯ | | |
| IN | IN-2.8 | └ 設定値のハッシュ文字列（`{bcrypt}...`）そのものをパスワードとして送る | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.5 | └ 存在しないユーザー名（nosuchuser / testpass） | | | | | | | | | | | ◯ | | | | | |
| IN | IN-2.6 | └ 他ユーザーのパスワード（testuser / secondpass） | | | | | | | | | | | | ◯ | | | | |
| IN | IN-3 | **[アクセス先]** | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ `/`（SPA配信） | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-3.2 | └ `/testtool/**`（APIプロキシ） | | | | | | ◯ | ◯ | | | | | | | | | ◯ |
| IN | IN-3.3 | └ POSTリクエスト（CSRFトークンなし） | | | | | | ◯ | ◯ | | | | | | | | | ◯ |
| OU | OU-1 | **[HTTPステータス]** | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 200 | ◯ | | ◯ | ◯ | | | ◯ | ◯ | | | | | | | ◯ | ◯ |
| OU | OU-1.2 | └ 401 | | ◯ | | | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | |
| OU | OU-2 | **[その他の応答]** | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ `WWW-Authenticate: Basic`ヘッダを返す（値が`Basic `で始まる） | | | | | | | | | | | | | ◯ | ◯ | | |
| OU | OU-2.2 | └ セッションを作らない（STATELESS。`JSESSIONID`のCookie・`Set-Cookie`なし） | | | | | | | | | | | | | | | ◯ | ◯ |
| OU | OU-2.3 | └ CSRFトークンなしのPOSTが拒否されない | | | | | | | ◯ | | | | | | | | | ◯ |
| OU | OU-3 | **[backendへの転送（`/testtool/**`）]** | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 認証を通過した要求だけがbackendへ転送され、応答本文が返る | | | | | | | ◯ | | | | | | | | | |
| OU | OU-3.2 | └ 認証に失敗した要求はbackendへ転送されない（受信件数が0） | | | | | | ◯ | | | | | | | | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `WebSecurityConfigAuthDisabledTest#testNoAuthHeader_AccessibleWhenCredentialsNotConfigured` — ユーザー未設定なら認証なしでアクセスできる（後方互換）
- C02: `WebSecurityConfigAuthEnabledTest#testNoAuthHeader_Returns401` — ユーザー設定ありで認証ヘッダがなければ401
- C03: `WebSecurityConfigAuthEnabledTest#testCorrectCredentials_ReturnsOk` — 1人目の正しい認証情報で200
- C04: `WebSecurityConfigAuthEnabledTest#testSecondUserCredentials_ReturnsOk` — 2人目の正しい認証情報でも200
- C05: `WebSecurityConfigAuthEnabledTest#testWrongPassword_Returns401` — 誤ったパスワードは401
- C06: `WebSecurityConfigAuthEnabledTest#testTesttoolPath_NoAuthHeader_Returns401` — `/testtool/**`へ認証ヘッダなしのPOSTは401で、backendへ転送されない
- C07: `WebSecurityConfigAuthEnabledTest#testTesttoolPath_CorrectCredentials_ForwardedToBackend` — `/testtool/**`へ正しい認証情報付きのPOST（CSRFトークンなし）は200で、backendへ転送される
- C08: `WebSecurityConfigBcryptTest#testCorrectPassword_ReturnsOk` — `{bcrypt}`ハッシュで設定したユーザーが正しいパスワードで200
- C09: `WebSecurityConfigBcryptTest#testWrongPassword_Returns401` — `{bcrypt}`ハッシュで設定したユーザーが誤ったパスワードで401
- C10: `WebSecurityConfigBcryptTest#testHashAsPassword_Returns401` — ハッシュ文字列そのものを送っても401（平文比較にならない）
- C11: `WebSecurityConfigAuthEnabledTest#testUnknownUser_Returns401` — 存在しないユーザー名は401
- C12: `WebSecurityConfigAuthEnabledTest#testOtherUsersPassword_Returns401` — 他のユーザーのパスワード（testuser / secondpass）は401
- C13: `WebSecurityConfigAuthEnabledTest#testUnauthorized_ReturnsWwwAuthenticateBasic`（認証ヘッダなし） — 401の応答に`WWW-Authenticate: Basic ...`が付く
- C14: `WebSecurityConfigAuthEnabledTest#testUnauthorized_ReturnsWwwAuthenticateBasic`（誤ったパスワード） — 同上
- C15: `WebSecurityConfigAuthEnabledTest#testAuthenticated_NoSessionCreated` — `/`で認証に成功してもセッションを作らない（`getSession(false)`がnull、`JSESSIONID`のCookie・`Set-Cookie`なし）
- C16: `WebSecurityConfigAuthEnabledTest#testAuthenticatedTesttoolPath_NoSessionCreated` — `/testtool/**`へのPOSTで認証に成功してもセッションを作らない

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。テストクラスごとの設定の違いを`IN-1`で区別して、1つのPCLにまとめています。
- **2026-12-06 補強（テストコード補強）**: C06〜C10 を追加しました。既存列（C01〜C05）のIDは変えていません。
  - `WebSecurityConfigBcryptTest`を新設しました。ハッシュはテスト専用のダミーパスワードから作った固定値（コスト4）です。
  - `WebSecurityConfigAuthEnabledTest`はbackendをWireMockに向け、`/testtool/**`への認証を確認する C06・C07 を追加しました（WireMockの平文HTTP/2を無効化する理由は[GatewayRouteConfig](GatewayRouteConfig.md)を参照）。
  - 行の追加: `IN-2.7`・`IN-2.8`・`OU-3`。`IN-3.3` に「CSRFトークンなし」を併記しました。
- **2026-12-07 補強（未確定だった付け漏れ、FR10）**: C11〜C16 を`WebSecurityConfigAuthEnabledTest`に追加しました。既存列（C01〜C10）のIDと検証内容は変えていません。
  - C13・C14 は1つのテストで2つの入力パターンを確認しているため、パターンごとに列を分けています。
  - C15・C16 は、`MockMvc`の応答に`Set-Cookie`が付かないことに加え、リクエストにセッションが作られていない（`getSession(false)`がnull）ことを確認しています（`MockMvc`はセッションのCookieを自動では付けないため、後者が主な確認です）。
  - 行の変更: `IN-2.5`・`IN-2.6`・`OU-2.1`・`OU-2.2` に具体的な入力値・確認方法を併記しました。行の追加はありません。
- **仕様由来で◯なしの行（テスト未作成）**: なし（2026-12-07の補強で解消）。
- **ユーザー未設定時**: C01 は`/`のみです。認証なしで`/testtool/**`へ届くことは、`GatewayRouteConfig`のPCL（認証ユーザー未設定で実行）で扱います。
- **設定値の読み込み**: `cherry.testtool.web.auth.users`が null のとき空リストになること（認証なしの分岐に入る前提）は、[WebAuthProperties](WebAuthProperties.md)で扱います。
