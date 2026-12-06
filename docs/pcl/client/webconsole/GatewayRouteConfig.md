# PCL: GatewayRouteConfig

- モード: `JUNIT_TO_MATRIX`
- 対象列: なし（テスト未作成）
- 対象クラス: `client/webconsole/src/main/java/cherry/testtool/webconsole/GatewayRouteConfig.java`
- テストクラス: なし

## 1. マトリクス型PCL

テストがないため列（`Cxx`）はありません。Javadocと実装から、確認すべき行だけを起こしています。

| 区分 | パターンID | 条件(IN) / 確認事項(OU) |
| :--- | :--- | :--- |
| IN | IN-1 | **[要求パス]** |
| IN | IN-1.1 | └ `/testtool/**` |
| IN | IN-1.2 | └ それ以外（SPA・静的リソース） |
| IN | IN-2 | **[APIキー（cherry.testtool.web.api-key）]** |
| IN | IN-2.1 | └ 未設定 |
| IN | IN-2.2 | └ 設定あり |
| IN | IN-2.3 | └ 設定あり、ヘッダ名（api-key-header）を変更 |
| IN | IN-2.4 | └ 設定あり、ブラウザ側も同名ヘッダを送ってくる |
| IN | IN-3 | **[backendの状態]** |
| IN | IN-3.1 | └ 正常に応答 |
| IN | IN-3.2 | └ 応答に`Vary`ヘッダが重複 |
| IN | IN-3.3 | └ 停止中（接続できない） |
| OU | OU-1 | **[転送]** |
| OU | OU-1.1 | └ `backend.uri`へ転送し、応答をそのまま返す |
| OU | OU-1.2 | └ 転送しない（SpaFallbackResourceResolverが処理） |
| OU | OU-2 | **[backendへのリクエストヘッダ]** |
| OU | OU-2.1 | └ APIキーヘッダを付与する |
| OU | OU-2.2 | └ APIキーヘッダを付与しない |
| OU | OU-2.3 | └ ブラウザが送った同名ヘッダを設定値で上書きする |
| OU | OU-3 | **[応答ヘッダ]** |
| OU | OU-3.1 | └ セキュリティヘッダ7種（X-Xss-Protection、Strict-Transport-Security、X-Frame-Options、X-Content-Type-Options、Referrer-Policy、X-Download-Options、X-Permitted-Cross-Domain-Policies） |
| OU | OU-3.2 | └ `Vary`の重複を排除する |
| OU | OU-4 | **[異常時]** |
| OU | OU-4.1 | └ backend停止時のエラー応答 [要確認: 期待するステータス] |

## 2. 列（チェック項目）とJUnitテストの対応表

- なし（テスト未作成）

## 3. 変換メモ・抜け漏れ/要確認事項

- **テストがない**: webconsoleの中核機能（APIプロキシ）ですが、テストが1件もありません。
- **優先度が高い確認事項**:
  - `IN-1.1` / `OU-1.1` と `IN-1.2` / `OU-1.2`: プロキシ対象を`/testtool/**`に限定したこと（旧gatewayからの変更点）。
  - `IN-2.2` / `OU-2.1` と `IN-2.1` / `OU-2.2`: APIキーをwebconsoleが内部で持ち、backendへの要求に自動で付けること（FR10.4）。鍵の扱いに関わるため、付く場合と付かない場合の両方を確認すべきです。
  - `IN-2.4` / `OU-2.3`: `setRequestHeader`は上書きのため、ブラウザから別の値を送っても設定値が使われる想定です。
  - `OU-3.1`: 旧`SecureHeaders`相当を自前で実装しているため、7種がそろって付くことを固定しておく価値があります。
- **テストの書き方の案**: `@SpringBootTest(webEnvironment = RANDOM_PORT)`で起動し、`backend.uri`をWireMockや`MockWebServer`（または`HttpServer`）で立てたダミーbackendに向けると、転送先で受けたヘッダを確認できます。[要確認: テスト用の依存（WireMock等）を追加してよいか]
