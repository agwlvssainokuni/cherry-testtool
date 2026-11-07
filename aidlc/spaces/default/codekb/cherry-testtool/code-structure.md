# コード構成 — cherry-testtool

## ディレクトリ構成

```
cherry-testtool/
├── settings.gradle.kts / build.gradle.kts / gradlew   # ルート(Gradle 9.6.1 wrapper)
├── gradle/wrapper/                                   # wrapper 設定
├── lib/            # :lib  パッケージ cherry.testtool.*
│   └── src/main/java/cherry/testtool/{invoker,reflect,script,stub,util,web}/
├── demo/           # :demo パッケージ cherry.testtool.demo(.aspect)
│   ├── invoke-samples/ , stub-samples/                # サンプル JS(<FQCN>/<method>[.n].js)
├── client/
│   ├── cli/        # :client:cli パッケージ cherry.testtool.cli.{client,command,service,scan}
│   └── webconsole/ # :client:webconsole パッケージ cherry.testtool.webconsole
│       └── frontend/                                  # React SPA(npm)
│           ├── src/{api,lib,layouts,pages/{Home,Invoker,Stubconfig}}/
│           └── vendor/make-you-chic-ui/              # git submodule
├── e2e/            # Playwright(npm)  tests/ , support/
└── .github/workflows/e2e.yml
```

## ファイル分類(主要)

| 分類 | 代表ファイル |
|---|---|
| Configuration | `lib/.../TesttoolAutoConfiguration.java`、`client/webconsole/.../WebConfig.java`・`WebSecurityConfig.java`・`GatewayRouteConfig.java`、`client/cli/.../ApiClientConfig.java`、各 `application.yml` |
| Controller/Handler | `lib/.../web/TesttoolController.java`、`demo/.../SampleController.java`、`client/cli/.../command/*Command.java` |
| Middleware | `lib/.../web/ApiKeyFilter.java`、`demo/.../aspect/StubAspect.java`・`TraceAspect.java`、`client/webconsole/.../SpaFallbackResourceResolver.java` |
| Service/UseCase | `lib/.../invoker/InvokerService.java`、`script/ScriptProcessor.java`、`stub/StubResolver.java`・`StubConfigLoader.java`、`client/cli/.../service/*Service.java` |
| Repository | `lib/.../stub/StubRepository.java`(インメモリ) |
| Model | `lib/.../stub/StubConfig.java`(record)、`client/webconsole/.../WebAuthProperties.java`、`client/cli/.../service/BatchResult.java` 等 |
| Utility | `lib/.../util/ReflectionUtil.java`・`ToMapUtil.java`、`reflect/ReflectionResolver.java`、`client/cli/.../client/RequestHeaderBuilder.java` |
| Static/Asset | `client/webconsole/frontend/src/pages/**`、`public/`、`*.css` |
| Test | 各モジュール `src/test/`、frontend `*.test.ts(x)`、`e2e/tests/*.spec.ts`(一覧は [code-quality-assessment.md](code-quality-assessment.md)) |

## コードパターン

- 各 Java パッケージに `package-info.java` で `@NullMarked`(JSpecify)を付与し、null 許容は `@Nullable` で明示。
- コンストラクタインジェクション。`lib` は `@Bean` 明示登録、アプリ側は `@Component`/`@Service`。
- Java は record・`var`・テキストブロックを多用(Java 25)。FQCN のインライン記述をせず import を使う。
- frontend の API 層は「URL を束縛した即時関数が async 関数を返す」形で統一(`src/api/*.ts`)。
- コメント・Javadoc は日本語、ライセンスヘッダ(Apache-2.0)付き。
