# 技術スタック — cherry-testtool

基準コミット `054e3c8` 時点の実際の版(ビルドファイル記載値)。ライブラリ単位の一覧は [dependencies.md](dependencies.md)。

## 言語・ランタイム

| 項目 | 版 | 記載箇所 |
|---|---|---|
| Java(toolchain / source / target) | 25 | 各サブプロジェクト `build.gradle.kts` の `java { toolchain }` |
| Node.js | 指定なし(CI は `lts/*`) | `.github/workflows/e2e.yml`。README は「Node.js 18以上」と記載 |
| TypeScript(frontend) | 6.0.3 | `client/webconsole/frontend/package.json` |
| TypeScript(e2e) | 7.0.2 | `e2e/package.json` |

## ビルドツール

| 項目 | 版 | 記載箇所 |
|---|---|---|
| Gradle wrapper | 9.6.1(`gradle-9.6.1-bin.zip`) | `gradle/wrapper/gradle-wrapper.properties` |
| Gradle Kotlin DSL | — | `*.gradle.kts` |
| Spring Boot Gradle プラグイン | 4.1.0 | `demo`・`client/cli`・`client/webconsole` の `build.gradle.kts` |
| io.spring.dependency-management プラグイン | 1.1.7 | ルート+全 4 サブプロジェクトの `build.gradle.kts` |
| npm(lockfileVersion 3) | 指定なし | frontend・e2e の `package-lock.json` |
| Vite | 8.2.1 | frontend `package.json` |
| @vitejs/plugin-react | 6.0.5 | frontend `package.json` |

## フレームワーク

| 項目 | 版 |
|---|---|
| Spring Boot(BOM `spring-boot-dependencies`) | 4.1.0 |
| Spring Cloud(BOM `spring-cloud-dependencies`)— Gateway Server MVC | 2025.1.2 |
| Spring Framework / Security / Jackson 3 / JUnit / Mockito ほか | Spring Boot 4.1.0 BOM 管理 |
| GraalVM JavaScript(`org.graalvm.js:js`・`js-scriptengine`) | 25.2.4 |
| picocli-spring-boot-starter | 4.7.7 |
| React / React DOM | 19.2.8 |
| React Router DOM | 7.18.2 |
| make-you-chic-ui | submodule コミット `cde0e8b`(2026-09-01、パッケージ版 0.0.0) |

## テスト・品質ツール

| 項目 | 版 |
|---|---|
| JUnit 5 / Mockito / Hamcrest / Spring Boot Test | BOM 管理 |
| Vitest | 4.1.10 |
| Testing Library(jest-dom / react / user-event) | 7.0.1 / 16.3.2 / 14.6.4 |
| jsdom | 30.0.1 |
| Playwright | 1.62.1 |
| oxlint | 1.78.0 |
| ESLint / eslint-plugin-react-hooks / @typescript-eslint/parser | 10.8.1 / 7.1.1 / 8.67.0 |
| Stylelint / stylelint-config-standard | 17.14.1 / 40.0.0 |
| Prettier | 3.9.6(frontend・e2e 共通) |

## CI

| 項目 | 版 |
|---|---|
| actions/checkout | v7(`submodules: true`) |
| actions/setup-java | v5(temurin 25) |
| actions/setup-node | v7(`lts/*`) |
| actions/upload-artifact | v7 |
| ランナー | ubuntu-latest |
