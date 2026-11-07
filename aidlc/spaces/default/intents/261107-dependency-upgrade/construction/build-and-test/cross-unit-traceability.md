# 要件の網羅確認 — 依存ライブラリ最新化

判定: **FAIL(未対応 1件)**。未対応は FR5.1 だけで、ユーザーの判断で今回は見送ったものです。

この作業は単位(Unit)に分けていないので、どの要件も Code Generation のステージ単位で担当しています。

| ID | 対応 | 担当 | 対象ファイル |
|---|---|---|---|
| FR1.1 | 済 | code-generation | `gradle/wrapper/gradle-wrapper.properties` |
| FR1.2 | 済 | code-generation | `client/webconsole/build.gradle.kts` ほか |
| FR1.3 | 済 | code-generation | `build.gradle.kts` |
| FR2.1 | 済 | code-generation | `lib/build.gradle.kts` ほか |
| FR2.2 | 済 | code-generation | `client/webconsole/build.gradle.kts` |
| FR2.3 | 済 | code-generation | `build.gradle.kts` |
| FR2.4 | 済 | code-generation | `lib/build.gradle.kts` |
| FR3.1 | 済 | code-generation | `client/webconsole/frontend/package.json` |
| FR3.2 | 済 | code-generation | `client/webconsole/frontend/package-lock.json` |
| FR3.3 | 済 | code-generation | `client/webconsole/frontend/vitest.config.ts`(変更は不要だった) |
| FR4.1 | 済 | code-generation | `e2e/package.json` |
| FR4.2 | 済 | code-generation | `e2e/package-lock.json` |
| FR5.1 | **未対応(Deferred)** | code-generation | なし。ユーザーの判断「A. frontendは6のまま」による。最新の `@typescript-eslint/parser` 8.72.1 が TypeScript 7 に対応していないため |
| FR6.1 | 済 | code-generation | `.gitmodules`(submodule は `d112795`) |
| FR6.2 | 済 | code-generation | `client/webconsole/build.gradle.kts` |
| FR6.3 | 済 | code-generation | `client/webconsole/frontend/package-lock.json` |
| FR7.1 | 済 | code-generation | `.github/workflows/e2e.yml` |
| FR7.2 | 済 | code-generation | `.github/workflows/e2e.yml` |
| FR8.1 | 済 | code-generation | `lib/build.gradle.kts` ほか |
| FR8.2 | 済 | code-generation | `build.gradle.kts` |
| FR9.1 | 済 | code-generation | `lib/README.md` |
| FR9.2 | 済 | code-generation | `README.md` |
| NFR1 | 済 | code-generation / build-and-test | `test-results.md` |
| NFR2 | 済 | code-generation / build-and-test | `test-results.md`(e2e は実ブラウザの Chromium で実行) |
| NFR3 | 済 | code-generation / build-and-test | `test-results.md` |
