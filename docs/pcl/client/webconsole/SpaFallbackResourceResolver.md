# PCL: SpaFallbackResourceResolver

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/webconsole/src/main/java/cherry/testtool/webconsole/SpaFallbackResourceResolver.java`（HTTP経由の列は`WebConfig`のリソースハンドラ設定を含む）
- テストクラス:
  - `client/webconsole/src/test/java/cherry/testtool/webconsole/SpaFallbackResourceResolverTest.java`（C01〜C04、直接呼出し）
  - `client/webconsole/src/test/java/cherry/testtool/webconsole/SpaFallbackHttpTest.java`（C05〜C19、`@SpringBootTest` + `@AutoConfigureMockMvc`、認証ユーザー未設定、`/testtool/**`の転送先はWireMockのダミーbackend）
- テスト用リソース: `client/webconsole/src/test/resources/spa-fallback-fixture/existing.txt`、`client/webconsole/src/test/resources/spa-fallback-fixture/subdir/nested.txt`（`subdir`をディレクトリとして使う）、`client/webconsole/src/test/resources/static/index.html`、`client/webconsole/src/test/resources/static/spa-fallback-static.txt`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求パス]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ location配下に存在する静的リソース（existing.txt、spa-fallback-static.txt） | ◯ | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-1.2 | └ 存在しないパス（`no/such/path`、SPAのルート） | | ◯ | | | ◯ | ◯ | ◯ | | | | | | | | | | | | ◯ |
| IN | IN-1.3 | └ 存在するが読めない（ディレクトリ） | | | ◯ | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.5 | └ 静的リソースの外にあるファイルのパス（`/application.yml`） | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-1.4 | └ 上位ディレクトリを指すパス（`../`を含む） | | | | | | | | | | ◯ | | | | | ◯ | | | | |
| IN | IN-1.6 | └ `.`をエンコードした上位ディレクトリ参照（`%2e%2e`・`%2E%2E`） | | | | | | | | | | | ◯ | ◯ | | | | ◯ | | | |
| IN | IN-1.7 | └ `/`もエンコードした上位ディレクトリ参照（`..%2f`・`%2e%2e%2f`） | | | | | | | | | | | | | ◯ | ◯ | | | | | |
| IN | IN-1.8 | └ `/testtool/**` | | | | | | | | | | | | | | | | | ◯ | ◯ | |
| IN | IN-2 | **[経路]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ `getResource(String, Resource)`を直接呼ぶ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ HTTPリクエスト経由（WebConfigのリソースハンドラ `/**`、MockMvc） | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[location]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ クラスパス（`spa-fallback-fixture/`） | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-3.2 | └ ファイルシステム（`@TempDir`） | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ `classpath:/static/`（WebConfigの設定） | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4 | **[backend（WireMockのダミー）]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 200（本文 `["from-backend"]`） | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-4.2 | └ 404 | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-1 | **[解決結果]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 要求したリソースそのもの（存在する、ファイル名 existing.txt） | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ `classpath:/static/index.html`（存在する、ファイル名 index.html） | | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ location外のリソースは返さない | | | | | | | | | | | | | | | | | | | |
| OU | OU-2 | **[HTTP応答]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ SPAのルート（例: `/stubconfig`）にindex.htmlの内容を返す（200、text/html、テスト用リソースのindex.html） | | | | | ◯ | ◯ | ◯ | | | | | | | | | | | | |
| OU | OU-2.3 | └ 存在する静的リソースをそのまま返す（200、text/plain、index.htmlではない） | | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-2.4 | └ 静的リソースの外のファイルを返さず、index.htmlを返す（200） | | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.5 | └ 400を返し、本文に設定ファイル（application.yml）の内容を含まない | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | |
| OU | OU-2.2 | └ `/testtool/**`は対象外（backendの応答がそのまま返り、index.htmlにならない） | | | | | | | | | | | | | | | | | ◯ | ◯ | |
| OU | OU-2.6 | └ backendへ転送される（受信1件） | | | | | | | | | | | | | | | | | ◯ | ◯ | |
| OU | OU-2.7 | └ SPAのルートはbackendへ転送されない（受信0件） | | | | | | | | | | | | | | | | | | | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

`SpaFallbackResourceResolverTest`:

- C01: `testExistingResource_ReturnsAsIs` — 存在する静的リソースはそのまま返す
- C02: `testMissingResource_FallsBackToIndexHtml` — 存在しないパスではindex.htmlを返す
- C03: `testDirectoryOnClasspath_ExistsButNotReadable_FallsBackToIndexHtml` — クラスパス上のディレクトリ（`subdir`、存在するが読めない）を要求するとindex.htmlを返す
- C04: `testDirectoryOnFileSystem_ExistsButNotReadable_FallsBackToIndexHtml` — ファイルシステム上のディレクトリ（`assets`）を要求すると、`classpath:/static/index.html`を返す

`SpaFallbackHttpTest`:

- C05: `testSpaRoute_ReturnsIndexHtml`（`/stubconfig`） — SPAのルートでindex.htmlの内容が返る
- C06: `testSpaRoute_ReturnsIndexHtml`（`/invoker`） — 同上
- C07: `testSpaRoute_ReturnsIndexHtml`（`/stubconfig/detail/1`） — 階層のあるSPAのルートでも同上
- C08: `testExistingStaticResource_ReturnedAsIs` — `/spa-fallback-static.txt`はそのファイルの内容が返る（index.htmlではない）
- C09: `testConfigFileAtClasspathRoot_NotServed_FallsBackToIndexHtml` — `/application.yml`は設定ファイルではなくindex.htmlが返る
- C10: `testParentDirectoryPath_ConfigFileNotServed`（`/../application.yml`） — 400で、本文に設定ファイルの内容を含まない
- C11: 同上（`/%2e%2e/application.yml`）
- C12: 同上（`/%2E%2E/application.yml`）
- C13: 同上（`/..%2fapplication.yml`）
- C14: 同上（`/%2e%2e%2fapplication.yml`）
- C15: 同上（`/static/../application.yml`）
- C16: 同上（`/assets/%2e%2e/%2e%2e/application.yml`）
- C17: `testTesttoolPath_NotHandledBySpaFallback` — `GET /testtool/stubconfig/list`はbackendへ転送され、backendの本文が返る（index.htmlではない）
- C18: `testTesttoolPath_BackendNotFound_NotFallingBackToIndexHtml` — backendが404を返すと404のまま返る（index.htmlにフォールバックしない）
- C19: `testSpaRoute_NotForwardedToBackend` — SPAのルートはbackendへ転送されない

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **2026-12-07 補強（優先度「中」M6）**: C03〜C19 を追加しました。既存列（C01・C02）のIDは変えていません。
  - `SpaFallbackHttpTest`を新設し、`WebConfig`のリソースハンドラを通したHTTP経由の挙動を確認しています（認証ユーザー未設定、`/testtool/**`の転送先はWireMockのダミーbackend。WireMockの平文HTTP/2を無効化する理由は[GatewayRouteConfig](GatewayRouteConfig.md)を参照）。
  - パラメータ化テストは、入力パターンごとに列を分けています（C05〜C07、C10〜C16）。
  - テスト用リソースを追加しました: `spa-fallback-fixture/subdir/nested.txt`（`subdir`をディレクトリとして存在させるため）、`static/spa-fallback-static.txt`（存在する静的リソース）。
  - 行の追加: `IN-1.5`〜`IN-1.8`、`IN-3`、`IN-4`、`OU-2.3`〜`OU-2.7`。`IN-1.2` に「SPAのルート」を、`IN-2.2` に「MockMvc」を併記しました。
- **フォールバック先**: 実装は`location`に関係なく、常に`classpath:/static/index.html`を返します。テスト実行時はテスト用リソースの`static/index.html`（frontendのビルド成果物より先にクラスパス上で見つかる）が返ることを、C05〜C07 で本文の一致として確認しています。
- **上位ディレクトリ参照（C10〜C16）**: 7通りのパスとも400が返り、本文に設定ファイルの内容は含まれません。本体を変えずに、この挙動をテストで固定しました。400はリソースハンドラやこのリゾルバより手前（Spring Securityのファイアウォール`StrictHttpFirewall`と考えられます）で拒否された結果で、テストではステータスと本文だけを確認しています。[要確認: 防御がSpring Securityの既定のファイアウォールに依存している点を、仕様として許容するか]
- **仕様由来で◯なしの行（テスト未作成）**:
  - `OU-1.3`（location外のリソースは返さない）: 直接呼出しで`../`を含むパスを渡すテストはありません。親クラス`PathResourceResolver`の`getResource`は「location配下か」を確認しますが、このクラスはそれを上書きして確認を通りません。実装を読む限り、`location.createRelative("../application.yml")`がlocation外の存在するリソースを返す可能性があります（未検証）。HTTP経由では C10〜C16 のとおり手前で拒否されます。
