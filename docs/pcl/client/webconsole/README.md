# client/webconsole モジュール PCL 一覧

JUnitテストから起こしたマトリクス型PCL（プログラムチェックリスト）です（モード: `JUNIT_TO_MATRIX`、作成日: 2026-12-06）。

| PCL | テストクラス | 列数 | 主な付け漏れ候補 |
| :--- | :--- | :---: | :--- |
| [SpaFallbackResourceResolver](SpaFallbackResourceResolver.md) | `SpaFallbackResourceResolverTest` | 2 | HTTP経由のフォールバック、上位ディレクトリ参照 |
| [WebSecurityConfig](WebSecurityConfig.md) | `WebSecurityConfigAuthDisabledTest`、`WebSecurityConfigAuthEnabledTest` | 5 | `{bcrypt}`パスワード、`/testtool/**`への認証、CSRF無効 |
| [GatewayRouteConfig](GatewayRouteConfig.md) | なし | 0 | プロキシ対象の限定、APIキーの自動付与、セキュリティヘッダ |

## テストのない webconsole 本体クラス

- `GatewayRouteConfig`: PCLの行のみ作成（[GatewayRouteConfig](GatewayRouteConfig.md)）
- `WebConfig`: SPA配信のリソースハンドラ設定（`SpaFallbackResourceResolver`の結合テストで扱う想定）
- `WebAuthProperties`: users が null のとき空リストにする（`WebSecurityConfigAuthDisabledTest`で間接的に使用）
- `WebconsoleApplication`: エントリポイント
