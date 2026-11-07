# 依存関係 — cherry-testtool

基準コミット `054e3c8` 時点。npm の「解決版」は `package-lock.json` の直接依存の値。

## 内部依存

| From | To | 種別 |
|---|---|---|
| `:demo` | `:lib` | Gradle `implementation(project(":lib"))` |
| `:client:webconsole` | `client/webconsole/frontend` | Gradle Exec(`npmInstall`/`npmBuild`)→ `processResources` で `static/` に同梱 |
| `client/webconsole/frontend` | `make-you-chic-ui` | npm `file:vendor/make-you-chic-ui/packages/make-you-chic-ui`(Gradle `vendorInstall`/`vendorBuild` で事前ビルド) |
| `:client:cli`、`:client:webconsole` | `:lib`(demo 内) | HTTP のみ(コンパイル依存なし) |
| `e2e` | demo / webconsole / cli の jar | `build/libs/*.jar` をプロセス起動 |

## Gradle: バージョンの記載場所

| 対象 | 版 | 記載ファイル |
|---|---|---|
| Gradle wrapper | 9.6.1 | `gradle/wrapper/gradle-wrapper.properties` |
| `io.spring.dependency-management` | 1.1.7 | `build.gradle.kts`(apply false)、`lib/`・`demo/`・`client/cli/`・`client/webconsole/build.gradle.kts` |
| `org.springframework.boot` プラグイン | 4.1.0 | `demo/`・`client/cli/`・`client/webconsole/build.gradle.kts` |
| `spring-boot-dependencies` BOM | 4.1.0 | `lib/`・`demo/`・`client/cli/`・`client/webconsole/build.gradle.kts` |
| `spring-cloud-dependencies` BOM | 2025.1.2 | `client/webconsole/build.gradle.kts` |
| `org.jspecify:jspecify` | 1.0.0 | `build.gradle.kts`(subprojects 集約) |
| `org.graalvm.js:js` | 25.2.4 | 同上 |
| `org.graalvm.js:js-scriptengine` | 25.2.4 | 同上 |
| `info.picocli:picocli-spring-boot-starter` | 4.7.7 | 同上 |

版が `lib/README.md`(Spring Boot 4.1.0、jspecify 1.0.0、GraalVM JS 25.2.4)と `README.md`(Spring Boot 4.1.0)にも記載されている。

## Gradle: モジュール別の宣言(版は BOM / 集約値に従う)

| モジュール | 依存 |
|---|---|
| lib | api `jspecify`; impl `spring-boot-starter`、`-json`、`-aspectj`、`tools.jackson.dataformat:jackson-dataformat-yaml`; compileOnly `spring-boot-starter-web`; runtimeOnly `graalvm js`・`js-scriptengine`; test `junit-jupiter`、`hamcrest`、`mockito-core`、`mockito-junit-jupiter`、`spring-boot-starter-test`、`-webmvc-test`、`-web`、`-json`; testRuntime `-aspectj`、`-actuator`、`micrometer-tracing-bridge-brave`、`junit-platform-launcher`; `javaagent` 構成に `mockito-core`(テスト JVM の `-javaagent`) |
| demo | `:lib`、`spring-boot-starter`、`-web`、`-aspectj`; test `-test`、`-webmvc-test`、`junit-platform-launcher` |
| client:cli | `jspecify`、`spring-boot-starter`、`org.springframework:spring-web`、`-json`、`picocli-spring-boot-starter`; test `-test`、`junit-platform-launcher` |
| client:webconsole | `jspecify`、`spring-boot-starter`、`-web`、`-security`、`spring-cloud-starter-gateway-server-webmvc`; test `-test`、`-webmvc-test`、`junit-platform-launcher` |

リポジトリは全モジュール `mavenCentral()`。

## npm: client/webconsole/frontend

| パッケージ | 指定 | 解決版 | 区分 |
|---|---|---|---|
| @fontsource/noto-sans-jp | ^5.3.0 | 5.3.0 | dependencies |
| @fontsource/noto-sans-mono | ^5.3.0 | 5.3.0 | dependencies |
| @fontsource/noto-serif-jp | ^5.3.0 | 5.3.0 | dependencies |
| make-you-chic-ui | file:vendor/... | (submodule) | dependencies |
| react | ^19.2.8 | 19.2.8 | dependencies |
| react-dom | ^19.2.8 | 19.2.8 | dependencies |
| react-router-dom | ^7.18.2 | 7.18.2 | dependencies |
| @testing-library/jest-dom | ^7.0.1 | 7.0.1 | dev |
| @testing-library/react | ^16.3.2 | 16.3.2 | dev |
| @testing-library/user-event | ^14.6.4 | 14.6.4 | dev |
| @types/react | ^19.2.18 | 19.2.18 | dev |
| @types/react-dom | ^19.2.4 | 19.2.4 | dev |
| @typescript-eslint/parser | ^8.67.0 | 8.67.0 | dev |
| @vitejs/plugin-react | ^6.0.5 | 6.0.5 | dev |
| eslint | ^10.8.1 | 10.8.1 | dev |
| eslint-plugin-react-hooks | ^7.1.1 | 7.1.1 | dev |
| jsdom | ^30.0.1 | 30.0.1 | dev |
| oxlint | ^1.78.0 | 1.78.0 | dev |
| prettier | ^3.9.6 | 3.9.6 | dev |
| rimraf | ^6.1.3 | 6.1.3 | dev |
| stylelint | ^17.14.1 | 17.14.1 | dev |
| stylelint-config-standard | ^40.0.0 | 40.0.0 | dev |
| typescript | ^6.0.3 | 6.0.3 | dev |
| vite | ^8.2.1 | 8.2.1 | dev |
| vitest | ^4.1.10 | 4.1.10 | dev |

## npm: e2e

| パッケージ | 指定 | 解決版 |
|---|---|---|
| @playwright/test | ^1.62.1 | 1.62.1 |
| @types/node | ^26.2.0 | 26.2.0 |
| cross-env | ^10.1.0 | 10.1.0 |
| prettier | ^3.9.6 | 3.9.6 |
| typescript | ^7.0.2 | 7.0.2 |

## make-you-chic-ui(git submodule)

- 登録: `.gitmodules`(path `client/webconsole/frontend/vendor/make-you-chic-ui`、url `https://github.com/agwlvssainokuni/make-you-chic-ui.git`)
- 固定コミット: `cde0e8bf7d52bd44d36bab775f3e564f38d131f7`(main、2026-09-01。直前の更新は `e830679` → `cde0e8b`、コミット `054e3c8`)
- ライブラリパッケージ: `make-you-chic-ui` 0.0.0(private)。peerDependencies `react`/`react-dom` ^19.0.0。成果物は `dist/`(ESM/CJS/型/`style.css`)
- ワークスペース devDependencies は frontend とほぼ同じ版(vite ^8.2.1、vitest ^4.1.10、typescript ^6.0.3、eslint ^10.8.1 等、`@testing-library/user-event` のみ ^14.6.3)。frontend の `vite.config.ts`/`vitest.config.ts` は `dedupe: ['react','react-dom']` で React の二重読込みを防いでいる
- 更新手順の要点: submodule のコミットを進める → `vendorInstall`/`vendorBuild` で再ビルド → frontend 側 `package-lock.json` への影響確認

## CI(GitHub Actions)

`actions/checkout@v7`、`actions/setup-java@v5`、`actions/setup-node@v7`、`actions/upload-artifact@v7`(`.github/workflows/e2e.yml`)。
