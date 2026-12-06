# PCL: GatewayRouteConfig

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/webconsole/src/main/java/cherry/testtool/webconsole/GatewayRouteConfig.java`
- テストクラス: `client/webconsole/src/test/java/cherry/testtool/webconsole/GatewayRouteConfigTest.java`（`@SpringBootTest` + `@AutoConfigureMockMvc`。APIキー設定時はネストクラス`ApiKeyConfigured`）
- ダミーbackend: WireMock（`org.wiremock:wiremock-standalone`、ランダムポート）。`backend.uri`を`@DynamicPropertySource`で向ける。認証ユーザーは未設定

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求パス]** | | | | | | | | |
| IN | IN-1.1 | └ `/testtool/**` | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ それ以外（`/`、`/other/path`、`/testtoolx/invoke`） | | | ◯ | | | | | |
| IN | IN-2 | **[APIキー（cherry.testtool.web.api-key）]** | | | | | | | | |
| IN | IN-2.1 | └ 未設定 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | |
| IN | IN-2.2 | └ 設定あり | | | | | | | ◯ | |
| IN | IN-2.3 | └ 設定あり、ヘッダ名（api-key-header）を変更 | | | | | | | | |
| IN | IN-2.4 | └ 設定あり、ブラウザ側も同名ヘッダを別の値で送ってくる | | | | | | | | ◯ |
| IN | IN-3 | **[backendの状態]** | | | | | | | | |
| IN | IN-3.1 | └ 正常に応答（200、本文 `--- ok\n`） | ◯ | | | ◯ | ◯ | | ◯ | ◯ |
| IN | IN-3.4 | └ エラーステータスで応答（404、本文 `not found`） | | ◯ | | | | | | |
| IN | IN-3.2 | └ 応答に`Vary`ヘッダが重複（`Origin`×3、`Accept-Encoding`） | | | | | | ◯ | | |
| IN | IN-3.3 | └ 停止中（接続できない） | | | | | | | | |
| OU | OU-1 | **[転送]** | | | | | | | | |
| OU | OU-1.1 | └ `backend.uri`へ転送し、応答（ステータス・本文）をそのまま返す | ◯ | ◯ | | | | | | |
| OU | OU-1.3 | └ 要求のパス・クエリパラメータがそのままbackendへ届く | ◯ | | | | | | | |
| OU | OU-1.2 | └ 転送しない（backendの受信件数が0） | | | ◯ | | | | | |
| OU | OU-2 | **[backendへのリクエストヘッダ]** | | | | | | | | |
| OU | OU-2.1 | └ APIキーヘッダ（`X-Cherry-Testtool-Api-Key`）を設定値で付与する | | | | | | | ◯ | ◯ |
| OU | OU-2.2 | └ APIキーヘッダを付与しない | | | | ◯ | | | | |
| OU | OU-2.3 | └ ブラウザが送った同名ヘッダを設定値で上書きする（値は設定値の1件のみ） | | | | | | | | ◯ |
| OU | OU-3 | **[応答ヘッダ]** | | | | | | | | |
| OU | OU-3.1 | └ セキュリティヘッダ7種（X-Xss-Protection、Strict-Transport-Security、X-Frame-Options、X-Content-Type-Options、Referrer-Policy、X-Download-Options、X-Permitted-Cross-Domain-Policies）が、それぞれ想定値の1件だけ付く | | | | | ◯ | | | |
| OU | OU-3.2 | └ `Vary`の重複を排除する（`Origin`、`Accept-Encoding`の順で各1件） | | | | | | ◯ | | |
| OU | OU-4 | **[異常時]** | | | | | | | | |
| OU | OU-4.1 | └ backend停止時のエラー応答 [要確認: 期待するステータス] | | | | | | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testTesttoolPath_ForwardedToBackend` — `/testtool/invoker/invoke`がbackendへ転送され（クエリパラメータを含む）、応答の200・本文がそのまま返る
- C02: `testTesttoolPath_BackendStatusReturnedAsIs` — backendの404と本文がそのまま返る
- C03: `testOtherPath_NotForwarded` — `/testtool/**`以外のパスはbackendへ転送されない
- C04: `testApiKeyNotConfigured_NoApiKeyHeader` — APIキー未設定ならbackendへのリクエストにAPIキーヘッダが付かない
- C05: `testSecurityHeaders_Added` — 応答にセキュリティヘッダ7種が付く
- C06: `testVaryHeader_Deduplicated` — backendの応答の`Vary`の重複が取り除かれる
- C07: `ApiKeyConfigured#testApiKeyHeader_Added` — APIキー設定時、backendへのリクエストに設定値のAPIキーヘッダが付く
- C08: `ApiKeyConfigured#testApiKeyHeader_ClientValueOverwritten` — クライアントが同名ヘッダに別の値を送っても、backendには設定値だけが届く

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし（行のみ作成）。
- **2026-12-06 補強（テストコード補強）**: テストクラスを新設し、C01〜C08 を追加しました。
  - 行の追加: `IN-3.4`（エラーステータス）、`OU-1.3`（パス・クエリの転送）。`OU-1.2` は「SpaFallbackResourceResolverが処理」から「backendの受信件数が0」に改めました（SPA側の処理は[SpaFallbackResourceResolver](SpaFallbackResourceResolver.md)の対象）。
  - テスト用依存として`org.wiremock:wiremock-standalone:3.13.2`を`client/webconsole/build.gradle.kts`の`testImplementation`に追加しました（Jetty・Jackson等をshadeした版。4.xはbetaのため3.x系の最新安定版）。
  - テストは`webEnvironment = RANDOM_PORT`ではなく、既存のwebconsoleテストに合わせて`MockMvc`で行っています。gatewayのハンドラは`MockMvc`経由でも実際にbackendへHTTPで転送します。
- **WireMockの平文HTTP/2**: gatewayのHTTPクライアント（JDK HttpClient）は平文HTTP/2（h2c）へのアップグレードを試み、WireMock（Jetty）が応じるとストリームがリセット（RST_STREAM）されて転送に失敗しました。テスト側でWireMockの平文HTTP/2を無効化（`http2PlainDisabled(true)`）し、HTTP/1.1で応答させています。h2cを有効にしたbackendへ転送したときに同じ失敗が起きるかは未確認です。[要確認: backendでh2cを有効にする運用があるか]
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-2.3`（ヘッダ名の変更）: テストなし（[README](../../README.md)「APIキーの扱い」を参照）。
  - `IN-3.3` / `OU-4.1`（backend停止時）: 期待するステータスが決まっていないため、テストなし。
