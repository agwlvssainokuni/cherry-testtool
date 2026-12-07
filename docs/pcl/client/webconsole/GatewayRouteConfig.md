# PCL: GatewayRouteConfig

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/webconsole/src/main/java/cherry/testtool/webconsole/GatewayRouteConfig.java`
- テストクラス:
  - `client/webconsole/src/test/java/cherry/testtool/webconsole/GatewayRouteConfigTest.java`（C01〜C11。`@SpringBootTest` + `@AutoConfigureMockMvc`。APIキー設定時はネストクラス`ApiKeyConfigured`、ヘッダ名変更時は`ApiKeyHeaderRenamed`、backend停止時は`BackendDown`）
  - `client/webconsole/src/test/java/cherry/testtool/webconsole/GatewayRouteConfigBackendDownTest.java`（C12〜C14。`@SpringBootTest(webEnvironment = RANDOM_PORT)`で組込みサーバを起動し、JDK HttpClientで要求）
- ダミーbackend: WireMock（`org.wiremock:wiremock-standalone`、ランダムポート）。`backend.uri`を`@DynamicPropertySource`で向ける。backend停止時は、使われていないポート（`ServerSocket(0)`で取得して閉じたもの）へ向ける。認証ユーザーは未設定

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求パス]** | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ `/testtool/**` | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ それ以外（`/`、`/other/path`、`/testtoolx/invoke`） | | | ◯ | | | | | | | | | | | |
| IN | IN-2 | **[APIキー（cherry.testtool.web.api-key）]** | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 未設定 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 設定あり | | | | | | | ◯ | | | | | | | |
| IN | IN-2.3 | └ 設定あり、ヘッダ名（api-key-header）を変更（X-Custom-Api-Key） | | | | | | | | | ◯ | ◯ | | | | |
| IN | IN-2.4 | └ 設定あり、ブラウザ側も同名ヘッダを別の値で送ってくる | | | | | | | | ◯ | | ◯ | | | | |
| IN | IN-3 | **[backendの状態]** | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 正常に応答（200、本文 `--- ok\n`） | ◯ | | | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | | | | |
| IN | IN-3.4 | └ エラーステータスで応答（404、本文 `not found`） | | ◯ | | | | | | | | | | | | |
| IN | IN-3.2 | └ 応答に`Vary`ヘッダが重複（`Origin`×3、`Accept-Encoding`） | | | | | | ◯ | | | | | | | | |
| IN | IN-3.3 | └ 停止中（接続先のポートで誰も待ち受けていない） | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4 | **[検証方法]** | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ MockMvc | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-4.2 | └ 組込みサーバ（ランダムポート）へJDK HttpClientで要求 | | | | | | | | | | | | ◯ | ◯ | ◯ |
| OU | OU-1 | **[転送]** | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ `backend.uri`へ転送し、応答（ステータス・本文）をそのまま返す | ◯ | ◯ | | | | | | | | | | | | |
| OU | OU-1.3 | └ 要求のパス・クエリパラメータがそのままbackendへ届く | ◯ | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 転送しない（backendの受信件数が0） | | | ◯ | | | | | | | | | | | |
| OU | OU-2 | **[backendへのリクエストヘッダ]** | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ APIキーヘッダ（`X-Cherry-Testtool-Api-Key`）を設定値で付与する | | | | | | | ◯ | ◯ | | | | | | |
| OU | OU-2.4 | └ 変更後の名前のヘッダで設定値を付与し、既定名のヘッダは付けない | | | | | | | | | ◯ | ◯ | | | | |
| OU | OU-2.2 | └ APIキーヘッダを付与しない | | | | ◯ | | | | | | | | | | |
| OU | OU-2.3 | └ ブラウザが送った同名ヘッダを設定値で上書きする（値は設定値の1件のみ） | | | | | | | | ◯ | | ◯ | | | | |
| OU | OU-3 | **[応答ヘッダ]** | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ セキュリティヘッダ7種（X-Xss-Protection、Strict-Transport-Security、X-Frame-Options、X-Content-Type-Options、Referrer-Policy、X-Download-Options、X-Permitted-Cross-Domain-Policies）が、それぞれ想定値の1件だけ付く | | | | | ◯ | | | | | | | | | |
| OU | OU-3.2 | └ `Vary`の重複を排除する（`Origin`、`Accept-Encoding`の順で各1件） | | | | | | ◯ | | | | | | | | |
| OU | OU-4 | **[異常時（backend停止）]** | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ gatewayは接続エラーを応答に変換せず、`ServletException`（原因 `ResourceAccessException` ← `ConnectException`）として送出する | | | | | | | | | | | ◯ | | | |
| OU | OU-4.2 | └ 500、`Content-Type: application/json`、本文 `{"timestamp":…,"status":500,"error":"Internal Server Error","path":"<要求パス>"}`（Spring Bootの既定のエラー応答） | | | | | | | | | | | | ◯ | | |
| OU | OU-4.3 | └ 本文に例外の型・メッセージ・接続先（backend.uri）を含まない | | | | | | | | | | | | | ◯ | |
| OU | OU-4.4 | └ gatewayのセキュリティヘッダ（Referrer-Policy・X-Download-Options・X-Permitted-Cross-Domain-Policies）は付かず、Spring Securityの既定のヘッダ（X-Xss-Protection: 0、X-Frame-Options: DENY、X-Content-Type-Options: nosniff）だけが付く | | | | | | | | | | | | | | ◯ |
| OU | OU-4.5 | └ 接続待ちで止まらず、10秒以内に応答（または例外）が返る | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testTesttoolPath_ForwardedToBackend` — `/testtool/invoker/invoke`がbackendへ転送され（クエリパラメータを含む）、応答の200・本文がそのまま返る
- C02: `testTesttoolPath_BackendStatusReturnedAsIs` — backendの404と本文がそのまま返る
- C03: `testOtherPath_NotForwarded` — `/testtool/**`以外のパスはbackendへ転送されない
- C04: `testApiKeyNotConfigured_NoApiKeyHeader` — APIキー未設定ならbackendへのリクエストにAPIキーヘッダが付かない
- C05: `testSecurityHeaders_Added` — 応答にセキュリティヘッダ7種が付く
- C06: `testVaryHeader_Deduplicated` — backendの応答の`Vary`の重複が取り除かれる
- C07: `ApiKeyConfigured#testApiKeyHeader_Added` — APIキー設定時、backendへのリクエストに設定値のAPIキーヘッダが付く
- C08: `ApiKeyConfigured#testApiKeyHeader_ClientValueOverwritten` — クライアントが同名ヘッダに別の値を送っても、backendには設定値だけが届く
- C09: `ApiKeyHeaderRenamed#testApiKeyHeader_SentWithConfiguredName_DefaultNameNotSent` — ヘッダ名を`X-Custom-Api-Key`に変更すると、その名前で設定値が届き、既定名のヘッダは付かない
- C10: `ApiKeyHeaderRenamed#testApiKeyHeader_ClientValueForRenamedHeaderOverwritten` — クライアントが変更後の名前のヘッダに別の値を送っても、backendには設定値だけが届く（既定名のヘッダは付かない）
- C11: `BackendDown#testBackendDown_ConnectionErrorPropagated_WithoutLongWait` — backend停止時、`MockMvc`の`perform`は10秒以内に`ServletException`（原因`ResourceAccessException` ← `ConnectException`）で終わる
- C12: `GatewayRouteConfigBackendDownTest#testBackendDown_Returns500WithJsonErrorBody` — backend停止時、クライアントには500とJSONのエラー本文が返る
- C13: `GatewayRouteConfigBackendDownTest#testBackendDown_ErrorDetailsNotExposed` — 500の本文に例外の型・メッセージ（"Connection refused"）・接続先は含まれない（要求パスは`/testtool/stubconfig/list`）
- C14: `GatewayRouteConfigBackendDownTest#testBackendDown_GatewaySecurityHeadersNotApplied` — 500の応答にgatewayのセキュリティヘッダは付かず、Spring Securityの既定のヘッダだけが付く

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし（行のみ作成）。
- **2026-12-06 補強（テストコード補強）**: テストクラスを新設し、C01〜C08 を追加しました。
  - 行の追加: `IN-3.4`（エラーステータス）、`OU-1.3`（パス・クエリの転送）。`OU-1.2` は「SpaFallbackResourceResolverが処理」から「backendの受信件数が0」に改めました（SPA側の処理は[SpaFallbackResourceResolver](SpaFallbackResourceResolver.md)の対象）。
  - テスト用依存として`org.wiremock:wiremock-standalone:3.13.2`を`client/webconsole/build.gradle.kts`の`testImplementation`に追加しました（Jetty・Jackson等をshadeした版。4.xはbetaのため3.x系の最新安定版）。
  - テストは`webEnvironment = RANDOM_PORT`ではなく、既存のwebconsoleテストに合わせて`MockMvc`で行っています。gatewayのハンドラは`MockMvc`経由でも実際にbackendへHTTPで転送します。
- **2026-12-07 補強（未確定だった付け漏れ、FR11）**: C09〜C14 を追加しました。既存列（C01〜C08）のIDと検証内容は変えていません。
  - `GatewayRouteConfigTest`にネストクラス`ApiKeyHeaderRenamed`（C09・C10）と`BackendDown`（C11）を追加しました。`BackendDown`は、ネストクラス側の`@DynamicPropertySource`で`backend.uri`を使われていないポートへ向け直しています。
  - `MockMvc`はサーブレットコンテナのエラー処理（/errorへのディスパッチ）を行わないため、backend停止時にクライアントへ返るステータスは確認できません。そこで、組込みサーバを起動する`GatewayRouteConfigBackendDownTest`を新設し、C12〜C14 で実際のHTTP応答を確認しています（計画では`GatewayRouteConfigTest`への追加としていましたが、検証方法の違いからクラスを分けました）。
  - 行の追加: `IN-4`（検証方法）、`OU-2.4`、`OU-4.2`〜`OU-4.5`。`IN-2.3`・`IN-2.4`・`IN-3.3` に具体的な条件を併記し、`OU-4.1`（「backend停止時のエラー応答 [要確認: 期待するステータス]」）を、確認した挙動に置き換えました。
- **backend停止時の応答（C11〜C14）**: 本体を変えずに、今の挙動をテストで固定しました。gatewayは接続エラーを応答に変換せず例外を送出し、Spring Bootの既定のエラー処理で500とJSONのエラー本文（`timestamp`・`status`・`error`・`path`）が返ります。応答は直ちに返り（実測で数十ミリ秒）、接続待ちで止まることはありません。[要確認: 502 Bad Gateway・503 Service Unavailable など、backend停止を表すステータスを返すべきか。また、エラー応答にgatewayのセキュリティヘッダ（Referrer-Policy等）が付かない点を許容するか。変える場合は C11〜C14 の期待値を変えることになります]
- **WireMockの平文HTTP/2**: gatewayのHTTPクライアント（JDK HttpClient）は平文HTTP/2（h2c）へのアップグレードを試み、WireMock（Jetty）が応じるとストリームがリセット（RST_STREAM）されて転送に失敗しました。テスト側でWireMockの平文HTTP/2を無効化（`http2PlainDisabled(true)`）し、HTTP/1.1で応答させています。h2cを有効にしたbackendへ転送したときに同じ失敗が起きるかは未確認です。[要確認: backendでh2cを有効にする運用があるか]
- **使われていないポートの取得**: `ServerSocket(0)`で空いているポートを得て、すぐに閉じたものを使います。テストの実行中に別のプロセスが同じポートを使い始めると前提が崩れますが、通常の実行環境では起きにくいと考えています。
- **仕様由来で◯なしの行（テスト未作成）**: なし（2026-12-07の補強で解消）。
