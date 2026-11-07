# API ドキュメント — cherry-testtool

## lib REST API(`TesttoolController`)

`@RequestMapping` で HTTP メソッド無指定(GET/POST いずれも可)。パラメータはクエリまたはフォーム(`application/x-www-form-urlencoded`)。有効化条件: Servlet Web アプリかつ `cherry.testtool.web.enabled`(既定 true)。

| パス | パラメータ | 応答 |
|---|---|---|
| `/testtool/invoker/invoke` | `beanName`(任意)、`className`、`methodName`、`methodIndex`(既定 0)、`script`、`engine`(既定 "") | 結果または例外情報の YAML 文字列(例外時も 200) |
| `/testtool/stubconfig/put` | `className`、`methodName`、`methodIndex`、`script`(空なら解除)、`engine` | `"true"` / `"false"`(メソッド未検出)/ 例外メッセージ(クラス未検出) |
| `/testtool/stubconfig/get` | `className`、`methodName`、`methodIndex` | JSON 配列 `[script, engine, 評価結果YAML]`(未登録は空文字 3 要素) |
| `/testtool/stubconfig/list` | `className`(空なら全件) | スタブ登録済みメソッドシグネチャの JSON 配列 |
| `/testtool/resolve/bean` | `className` | Bean 名の JSON 配列 |
| `/testtool/resolve/method` | `className`、`methodName` | メソッドシグネチャの JSON 配列 |

### 認証

- `cherry.testtool.web.api-key` 設定時のみ `ApiKeyFilter` が `/testtool/*` に適用され、ヘッダ `cherry.testtool.web.api-key-header`(既定 `X-Cherry-Testtool-Api-Key`)を定数時間比較。不一致は 401。

## demo REST API(`SampleController`、`/api/sample`)

| メソッド・パス | パラメータ | 応答 |
|---|---|---|
| GET `/stubbed1/int` | `p1`,`p2`(Integer) | Integer |
| GET `/stubbed1/decimal` | `p1`,`p2`(BigDecimal) | BigDecimal |
| GET `/stubbed2` | `p1`(LocalDate),`p2`(LocalTime) | LocalDateTime |

スタブ適用の確認用(E2E で利用)。

## webconsole

- `/testtool/**` を `backend.uri`(既定 `http://localhost:8080`)へプロキシ。API キー設定時はヘッダを自動付与、応答にセキュリティヘッダを付与、`Vary` を重複排除。
- それ以外のパスは `classpath:/static/` を配信し、存在しないパスは `index.html` へフォールバック(SPA ルーティング: `/`、`/invoker`、`/stubconfig`)。
- `cherry.testtool.web.auth.users` 設定時は全パスに Basic 認証(STATELESS、CSRF 無効)。パスワードは平文または `{bcrypt}` 等の委譲形式。

## 内部 API(クライアント)

- `client/cli` の `TesttoolApiClient`(`@HttpExchange("/testtool")`): `invoke`、`putStub`、`getStub` の 3 メソッド(POST)。`--basic-auth`、`--header`、API キーをヘッダとして付与。
- frontend `src/api/`: `invoke`、`putStub`、`getStub`、`getStubbedMethod`、`resolveBeanName`、`resolveMethod`(相対パス `/testtool/...` へ POST)。

## 本インテントへの影響

依存更新(特に Spring Boot / Spring Cloud Gateway / Spring Security / Jackson 3)で上記契約が変わらないこと(パス・パラメータ・応答形式・401 応答・プロキシヘッダ)を E2E(`e2e/tests/`)で確認できる。
