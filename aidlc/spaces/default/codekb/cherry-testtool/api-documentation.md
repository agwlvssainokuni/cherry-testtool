# API Documentation

## 1. lib REST API(`/testtool/**`、`TesttoolController`)

全エンドポイントが `@RequestMapping`(HTTPメソッド未限定。クライアントは POST を使用)で、パラメータは `@RequestParam`(クエリまたはフォーム)。失敗も含めて HTTP 200 で返す。

| パス | パラメータ | 応答 |
| :--- | :--- | :--- |
| `/testtool/invoker/invoke` | `beanName`(任意), `className`, `methodName`, `methodIndex`(既定0), `script`, `engine`(既定"") | 戻り値の YAML 文字列。クラス/メソッド未検出・スクリプトエラー・呼出し先例外は `type`/`message`/`stackTrace`/`cause` の YAML |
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

- `/testtool/**` → `backend.uri`(既定 `http://localhost:8080`)へプロキシ。`cherry.testtool.web.api-key` 設定時はヘッダを自動付与。応答に `X-Xss-Protection`, `Strict-Transport-Security`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Referrer-Policy: no-referrer`, `X-Download-Options`, `X-Permitted-Cross-Domain-Policies` を付与し、`Vary` を重複排除。
- `/**` → `classpath:/static/`(SPA)。存在しないパスは `index.html` へフォールバック。
- `cherry.testtool.web.auth.users` 設定時は全パス Basic 認証(ステートレス、CSRF 無効)。未設定時は全許可。

## 4. cli コマンド(`cherry-testtool-cli`)

| コマンド | 引数 | 呼ぶAPI |
| :--- | :--- | :--- |
| `invoke DIR...` | 共通オプション | `/testtool/invoker/invoke`(ファイルごと) |
| `stubconfig register DIR...` | 同上 | `/testtool/stubconfig/put`(script=ファイル内容) |
| `stubconfig clear DIR...` | 同上 | `/testtool/stubconfig/put`(script="") |
| `stubconfig show DIR...` | 同上 | `/testtool/stubconfig/get` |

共通オプション(継承): `--url`(既定 `http://localhost:8080`)、`--basic-auth user:pass`、`--header "Name: Value"`(複数可)。`cherry.testtool.web.api-key` が設定されていれば API キーヘッダを自動追加。サブコマンド未指定時は Usage を表示し `USAGE` 終了コード。各サブコマンドは失敗0件で0、それ以外は1。

## 5. 内部の主要Java API(lib)

| クラス | 主なメソッド |
| :--- | :--- |
| `InvokerService` | `invoke(beanName, Class, Method, script, engine)`(例外は `IllegalStateException` で送出)/ `invoke(beanName, className, methodName, methodIndex, script, engine)`(例外を YAML 化して返す) |
| `ReflectionResolver` | `resolveBeanName(String/Class)`, `resolveMethod(String/Class, methodName)`(並び順固定) |
| `ScriptProcessor` | `<T> T eval(script, engineName, Object... args)` |
| `StubRepository` | `getStubbedMethod()`, `contains`, `get`, `put`, `clear` |
| `StubResolver` | `getStubInvocation(Method / MethodInvocation / ProceedingJoinPoint)` → `Optional<StubInvocation>` |
| `StubConfigLoader` | `load(File dir, String ext)` |
| `ToMapUtil` | `fromThrowable(Throwable, maxDepth)` |
| `ReflectionUtil` | `getClassDescription`, `getMethodDescription` |
