# API Documentation

## 1. lib REST API(`/testtool/**`、`TesttoolController`)

全エンドポイントが `@RequestMapping`(HTTPメソッド未限定。クライアントは POST を使用)で、パラメータは `@RequestParam`(クエリまたはフォーム)。失敗も含めて HTTP 200 で返す(前回の補強で `TesttoolControllerTest` が応答本文を固定済み)。

| パス | パラメータ | 応答 |
| :--- | :--- | :--- |
| `/testtool/invoker/invoke` | `beanName`(任意), `className`, `methodName`, `methodIndex`(既定0), `script`, `engine`(既定"") | 戻り値の YAML 文字列。クラス/メソッド未検出・スクリプトエラー・呼出し先例外は `type`/`message`/`stackTrace`/`cause` の YAML(呼出し先例外の `type` は `InvocationTargetException`、元の例外は `cause`) |
| `/testtool/stubconfig/put` | `className`, `methodName`, `methodIndex`(既定0), `script`, `engine` | `"true"`(登録、または script 空で解除)/ `"false"`(メソッド未検出)/ 例外メッセージ(クラス未検出) |
| `/testtool/stubconfig/get` | `className`, `methodName`, `methodIndex`(既定0) | JSON 配列 `[script, engine, 評価結果YAMLまたは例外YAML]`。未登録・未検出は `["","",""]`、クラス未検出は `["","",メッセージ]` |
| `/testtool/stubconfig/list` | `className`(空なら全件) | スタブ登録済みメソッドのシグネチャ文字列配列(`宣言クラス.メソッド(引数型)`、完全修飾) |
| `/testtool/resolve/bean` | `className` | Bean 名の配列。クラス未検出は空配列 |
| `/testtool/resolve/method` | `className`, `methodName` | オーバーロードのシグネチャ配列(`(引数型単純名)`)。並び順が `methodIndex` に対応。クラス未検出は空配列 |

### 認証・有効化

- `cherry.testtool.web.enabled`(既定 true)かつ Servlet Web アプリのときのみコントローラを登録。
- `cherry.testtool.web.api-key` 設定時、`ApiKeyFilter` を `/testtool/*` に登録。ヘッダ名は `cherry.testtool.web.api-key-header`(既定 `X-Cherry-Testtool-Api-Key`)。不一致は 401(`sendError`)。

## 2. demo サンプルAPI(`SampleController`)

| メソッド・パス | パラメータ | 応答 |
| :--- | :--- | :--- |
| `GET /api/sample/stubbed1/int` | `p1`, `p2`(Integer) | `SampleService#toBeStubbed1(Integer,Integer)` の結果 |
| `GET /api/sample/stubbed1/decimal` | `p1`, `p2`(BigDecimal) | `toBeStubbed1(BigDecimal,BigDecimal)` の結果 |
| `GET /api/sample/stubbed2` | `p1`(LocalDate), `p2`(LocalTime) | `toBeStubbed2` の結果(LocalDateTime) |

スタブの効果確認用。e2e の起動待ちにも `stubbed1/int` を使う。

## 3. webconsole(port 9090)

| 対象 | 振る舞い |
| :--- | :--- |
| `/testtool/**` | `backend.uri`(既定 `http://localhost:8080`)へプロキシ。パス・クエリ・ステータス・本文をそのまま中継。`cherry.testtool.web.api-key` 設定時はヘッダ(`api-key-header`、既定 `X-Cherry-Testtool-Api-Key`)を設定値で上書き付与。応答に `X-Xss-Protection: 1; mode=block`, `Strict-Transport-Security: max-age=631138519`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Referrer-Policy: no-referrer`, `X-Download-Options: noopen`, `X-Permitted-Cross-Domain-Policies: none` を付与し、`Vary` を重複排除 |
| `/**`(上記以外) | `classpath:/static/`(SPA)。存在しない・読めないパスは `index.html` へフォールバック |
| 認証 | `cherry.testtool.web.auth.users` 設定時は全パス Basic 認証(ステートレス、CSRF 無効、パスワードは平文または `{bcrypt}`)。未設定時は全許可(CSRF 無効) |
| backend 停止時 | 未定義(テストなし、PCL の要確認事項) |

## 4. cli コマンド(`cherry-testtool-cli`)

| コマンド | 引数 | 呼ぶAPI | 終了コード |
| :--- | :--- | :--- | :--- |
| (サブコマンドなし) | — | — | Usage を標準エラーへ出して `USAGE`(2) |
| `invoke DIR...` | 共通オプション、DIR 1件以上必須 | `/testtool/invoker/invoke`(ファイルごと、`engine=""`) | 失敗0件で0、それ以外は1 |
| `stubconfig` | — | — | Usage + `USAGE` |
| `stubconfig register DIR...` | 同上 | `/testtool/stubconfig/put`(script=ファイル内容、`engine=""`) | 同上 |
| `stubconfig clear DIR...` | 同上 | `/testtool/stubconfig/put`(script="") | 同上 |
| `stubconfig show DIR...` | 同上 | `/testtool/stubconfig/get`(応答3要素を改行連結、各件の後に空行) | 同上 |

- 共通オプション(`scope = INHERIT`): `--url`(既定 `http://localhost:8080`)、`--basic-auth user:pass`、`--header "Name: Value"`(複数可)、`--help`/`--version`(`mixinStandardHelpOptions`)。
- `cherry.testtool.web.api-key` が設定されていれば API キーヘッダ(`cherry.testtool.web.api-key-header`)を明示ヘッダの後ろに追加する。
- 失敗として数えるもの: ファイル名のインデックスが数値でない(API 未呼出し)、ファイル読込みの `IOException`、`RestClientException`(4xx/5xx・接続エラー)。存在しないディレクトリは処理開始前に `IllegalArgumentException`。
- 標準出力: `PROCESSING <dir>`、ファイルパス、`  <className>`、`  <methodName> <methodIndex>`、応答またはエラーメッセージ。

## 5. 内部の主要Java API

| クラス | 主なメソッド |
| :--- | :--- |
| lib `InvokerService` | `invoke(beanName, Class, Method, script, engine)`(例外は `IllegalStateException` で送出)/ `invoke(beanName, className, methodName, methodIndex, script, engine)`(例外を YAML 化して返す) |
| lib `ReflectionResolver` | `resolveBeanName(String/Class)`, `resolveMethod(String/Class, methodName)`(並び順固定) |
| lib `ScriptProcessor` | `<T> T eval(script, engineName, Object... args)` |
| lib `StubRepository` | `getStubbedMethod()`, `contains`, `get`, `put`, `clear` |
| lib `StubResolver` | `getStubInvocation(Method / MethodInvocation / ProceedingJoinPoint)` → `Optional<StubInvocation>` |
| lib `StubConfigLoader` | `load(File dir, String ext)` |
| lib `ToMapUtil` / `ReflectionUtil` | `fromThrowable(Throwable, maxDepth)` / `getClassDescription`, `getMethodDescription` |
| cli `InvokeService` | `invokeAll(URI, List<Path>, @Nullable String basicAuth, List<String> headers)` → `BatchResult` |
| cli `StubConfigService` | `registerAll` / `clearAll` / `showAll`(引数は `invokeAll` と同じ) |
| cli `ScriptFileScanner` | `scan(Path)` → `List<ScriptFileEntry>`(`IOException` を送出) |
| cli `RequestHeaderBuilder` | `static build(@Nullable String basicAuth, List<String> headers)` → `MultiValueMap<String,String>` |
| cli `RootCommand` | `effectiveHeaders()`(package-private) |
