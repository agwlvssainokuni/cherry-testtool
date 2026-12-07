# client/webconsole モジュール PCL 一覧

JUnitテストから起こしたマトリクス型PCL（プログラムチェックリスト）です（モード: `JUNIT_TO_MATRIX`、作成日: 2026-12-06、同日テストコード補強を反映。2026-12-07 に優先度「中」と未確定だった付け漏れの補強を反映）。

| PCL | テストクラス | 列数 | 主な付け漏れ候補 |
| :--- | :--- | :---: | :--- |
| [SpaFallbackResourceResolver](SpaFallbackResourceResolver.md) | `SpaFallbackResourceResolverTest`、`SpaFallbackHttpTest` | 19 | 直接呼出しでの上位ディレクトリ参照（HTTP経由では400を固定、要確認） |
| [WebSecurityConfig](WebSecurityConfig.md) | `WebSecurityConfigAuthDisabledTest`、`WebSecurityConfigAuthEnabledTest`、`WebSecurityConfigBcryptTest` | 16 | なし |
| [GatewayRouteConfig](GatewayRouteConfig.md) | `GatewayRouteConfigTest`、`GatewayRouteConfigBackendDownTest` | 14 | なし（backend停止時の500を固定、要確認） |
| [WebAuthProperties](WebAuthProperties.md) | `WebAuthPropertiesTest` | 3 | なし |

列数の合計: 52（2026-12-06 時点は3PCL・20列）。

## テストのない webconsole 本体クラス

- `WebConfig`: SPA配信のリソースハンドラ設定（`SpaFallbackHttpTest`で、HTTP経由の結合テストとして間接的に確認）
- `WebconsoleApplication`: エントリポイント（`WebconsoleApplicationTests`でコンテキストのロードのみ確認）

`GatewayRouteConfig`は、テストコード補強（2026-12-06）でテストを作成しました（ダミーbackendにWireMockを使用）。`WebAuthProperties`は、2026-12-07 の補強でテストを作成しました。

## 2026-12-07 の補強で今の挙動を固定した事項

本体を変えずに、今の挙動を期待値としてテストで固定しました。変えるかどうかは別の作業で判断します（変える場合は該当するテストの期待値を変えることになります）。

- backend停止時、webconsole は500とSpring Bootの既定のJSONエラー本文を返し、gatewayのセキュリティヘッダは付かない（[GatewayRouteConfig](GatewayRouteConfig.md) C11〜C14）
- `/../application.yml`・`/%2e%2e/application.yml`など上位ディレクトリを指すパスは400になり、設定ファイルの内容は返らない。防御はリソースハンドラより手前（Spring Securityのファイアウォールと考えられる）による（[SpaFallbackResourceResolver](SpaFallbackResourceResolver.md) C10〜C16）
