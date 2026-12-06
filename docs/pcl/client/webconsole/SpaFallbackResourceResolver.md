# PCL: SpaFallbackResourceResolver

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/webconsole/src/main/java/cherry/testtool/webconsole/SpaFallbackResourceResolver.java`
- テストクラス: `client/webconsole/src/test/java/cherry/testtool/webconsole/SpaFallbackResourceResolverTest.java`
- テスト用リソース: `client/webconsole/src/test/resources/spa-fallback-fixture/existing.txt`、`client/webconsole/src/test/resources/static/index.html`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[要求パス]** | | |
| IN | IN-1.1 | └ location配下に存在する静的リソース（existing.txt） | ◯ | |
| IN | IN-1.2 | └ 存在しないパス（階層あり、no/such/path） | | ◯ |
| IN | IN-1.3 | └ 存在するが読めない（ディレクトリなど） | | |
| IN | IN-1.4 | └ 上位ディレクトリを指すパス（`../`を含む） | | |
| IN | IN-2 | **[経路]** | | |
| IN | IN-2.1 | └ `getResource(String, Resource)`を直接呼ぶ | ◯ | ◯ |
| IN | IN-2.2 | └ HTTPリクエスト経由（WebConfigのリソースハンドラ `/**`） | | |
| OU | OU-1 | **[解決結果]** | | |
| OU | OU-1.1 | └ 要求したリソースそのもの（存在する、ファイル名 existing.txt） | ◯ | |
| OU | OU-1.2 | └ `classpath:/static/index.html`（存在する、ファイル名 index.html） | | ◯ |
| OU | OU-1.3 | └ location外のリソースは返さない | | |
| OU | OU-2 | **[HTTP応答]** | | |
| OU | OU-2.1 | └ SPAのルート（例: `/stubconfig`）にindex.htmlの内容を返す | | |
| OU | OU-2.2 | └ `/testtool/**`は対象外（Gatewayへ渡る） | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testExistingResource_ReturnsAsIs` — 存在する静的リソースはそのまま返す
- C02: `testMissingResource_FallsBackToIndexHtml` — 存在しないパスではindex.htmlを返す

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **フォールバック先**: 実装は`location`に関係なく、常に`classpath:/static/index.html`を返します。C02 はテスト用リソースの`static/index.html`があることを前提にしています。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.3`（読めないリソース）: `isReadable()`がfalseのときにフォールバックする分岐のテストなし。
  - `IN-2.2` / `OU-2.1` / `OU-2.2`（HTTP経由）: SPAのルートでindex.htmlが返ること、`/testtool/**`がこのリゾルバへ来ないことは、結合テストがありません（`WebSecurityConfig*Test`の`GET /`が200になることで間接的に動いているのみ）。
  - `IN-1.4` / `OU-1.3`（上位ディレクトリ参照）: 親クラス`PathResourceResolver`の`getResource`は「location配下か」を確認しますが、このクラスはそれを上書きして確認を通りません。リクエストパスの`../`はSpring MVCのリソースハンドラが手前で弾く想定です。[要確認: `/../application.yml`やエンコード済みの`%2e%2e/`を送っても設定ファイルなどが返らないことを、HTTP経由のテストで確認しておくか]
