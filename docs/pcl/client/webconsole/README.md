# client/webconsole モジュール PCL 一覧

JUnitテストから起こしたマトリクス型PCL（プログラムチェックリスト）です（モード: `JUNIT_TO_MATRIX`、作成日: 2026-12-06、同日テストコード補強を反映）。

| PCL | テストクラス | 列数 | 主な付け漏れ候補 |
| :--- | :--- | :---: | :--- |
| [SpaFallbackResourceResolver](SpaFallbackResourceResolver.md) | `SpaFallbackResourceResolverTest` | 2 | HTTP経由のフォールバック、上位ディレクトリ参照 |
| [WebSecurityConfig](WebSecurityConfig.md) | `WebSecurityConfigAuthDisabledTest`、`WebSecurityConfigAuthEnabledTest`、`WebSecurityConfigBcryptTest` | 10 | 存在しないユーザー、`WWW-Authenticate`、STATELESS |
| [GatewayRouteConfig](GatewayRouteConfig.md) | `GatewayRouteConfigTest` | 8 | APIキーのヘッダ名変更、backend停止時 |

## テストのない webconsole 本体クラス

- `WebConfig`: SPA配信のリソースハンドラ設定（`SpaFallbackResourceResolver`の結合テストで扱う想定）
- `WebAuthProperties`: users が null のとき空リストにする（`WebSecurityConfigAuthDisabledTest`で間接的に使用）
- `WebconsoleApplication`: エントリポイント

`GatewayRouteConfig`は、テストコード補強（2026-12-06）でテストを作成しました（ダミーbackendにWireMockを使用）。
