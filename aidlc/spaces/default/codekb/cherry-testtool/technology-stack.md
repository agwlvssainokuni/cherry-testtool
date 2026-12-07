# Technology Stack

## 言語・ランタイム

| 項目 | バージョン | 出典 |
| :--- | :--- | :--- |
| Java(toolchain / source / target) | 25 | 各 `build.gradle.kts` |
| TypeScript(frontend) | ^6.0.3 | `client/webconsole/frontend/package.json` |
| TypeScript(e2e) | ^7.0.2 | `e2e/package.json` |
| Node.js(CI) | lts/* | `.github/workflows/e2e.yml` |
| JavaScript(スクリプト言語) | GraalVM JS 25.5.5.0.3 | ルート `build.gradle.kts` |

## ビルド

| 項目 | バージョン |
| :--- | :--- |
| Gradle Wrapper | 9.9.0(`gradle-wrapper.properties`) |
| `io.spring.dependency-management` | 1.1.7 |
| `org.springframework.boot` プラグイン | 4.1.2 |
| npm(frontend・e2e・vendor) | Gradle `Exec` タスク経由で実行(webconsole) |
| Vite | ^8.3.6 |

## フレームワーク・ライブラリ(Java)

| 名称 | バージョン | 用途 | モジュール |
| :--- | :--- | :--- | :--- |
| Spring Boot | 4.1.2(BOM) | 基盤 | 全 |
| Spring AOP / AspectJ(`spring-boot-starter-aspectj`) | BOM | スタブ横取り | lib, demo |
| Spring Web MVC | BOM | REST・SPA 配信 | lib(compileOnly), demo, webconsole |
| Spring Security | BOM | Basic 認証 | webconsole |
| Spring Cloud Gateway Server MVC | Spring Cloud 2025.1.4(BOM) | プロキシ | webconsole |
| Spring Web(`RestClient`, `@HttpExchange`) | BOM | HTTP クライアント | cli |
| Picocli Spring Boot Starter | 4.7.7 | CLI | cli |
| Jackson 3(`tools.jackson`)+ YAML | BOM | 結果のシリアライズ | lib(cli は starter-json で JSON 応答の読取り) |
| GraalVM JS / js-scriptengine | 25.5.5.0.3 | スクリプト評価(JSR-223) | lib(runtimeOnly) |
| JSpecify | 1.0.1 | Nullability | lib(api), cli, webconsole |

## フロントエンド

React ^19.3.1、react-dom ^19.3.1、react-router-dom ^7.18.5、make-you-chic-ui(git submodule、`file:` 参照)、@fontsource/noto-*。

## テスト

| 名称 | バージョン | 用途 |
| :--- | :--- | :--- |
| JUnit Jupiter / junit-platform-launcher | Boot BOM | Java 単体・結合テスト |
| spring-boot-starter-test / spring-boot-starter-webmvc-test | Boot BOM | `@SpringBootTest`, `@WebMvcTest`, MockMvc, `@MockitoBean` |
| Mockito(core, junit-jupiter) | Boot BOM | モック(lib は `-javaagent` で mockito-core を指定) |
| Hamcrest | Boot BOM | マッチャ(lib) |
| `MockRestServiceServer` | spring-test | cli の HTTP クライアントテスト |
| WireMock standalone | 3.13.2 | webconsole のダミー backend(`testImplementation`、Jetty・Jackson を shade した版) |
| Vitest | ^5.1.0 | frontend 単体テスト(jsdom) |
| @testing-library/react / user-event / jest-dom | ^16.3.3 / ^14.6.8 / ^7.0.1 | frontend コンポーネントテスト |
| Playwright | ^1.65.0 | E2E(Chromium) |

## 品質ツール

- frontend: oxlint ^1.92.0、ESLint ^10.14.0(+ react-hooks)、Stylelint ^18.0.0、Prettier ^3.9.10
- e2e: Prettier ^3.9.10
- Java: ビルドに組み込んだリンタ・フォーマッタ・カバレッジツールなし

## CI

GitHub Actions(`actions/checkout@v7`(submodules)、`setup-java@v6`(temurin 25)、`setup-node@v7`、`upload-artifact@v7`)。
