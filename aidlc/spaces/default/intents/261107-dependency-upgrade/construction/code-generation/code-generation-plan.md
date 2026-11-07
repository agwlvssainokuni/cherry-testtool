# コード生成計画 — 依存ライブラリ最新化

## Summary

- Builds: Gradle・Spring・Java ライブラリ・npm 依存・GitHub Actions・make-you-chic-ui を最新の安定版へ更新し、README の記載を合わせる
- Touches: `gradle/wrapper/`、ルートと4モジュールの `build.gradle.kts`、frontend と e2e の `package.json`・`package-lock.json`、submodule `vendor/make-you-chic-ui`、`.github/workflows/e2e.yml`、`README.md`、`lib/README.md`
- Tests: 新規テストは追加しない。既存の Java テスト、frontend の Vitest と lint、e2e(Playwright)を更新の前後で実行し、結果を比べる

## 更新先のバージョン(2026-11-07 に各レジストリで確認)

| 対象 | 現行 | 更新先 | 出典 | 要件 |
|---|---|---|---|---|
| Gradle wrapper | 9.6.1 | 9.9.0 | services.gradle.org/versions/current | FR1.1 |
| org.springframework.boot プラグイン | 4.1.0 | 4.1.2 | Maven Central(4.2.0 は RC2 なので対象外) | FR1.2 |
| io.spring.dependency-management | 1.1.7 | 1.1.7(最新のため変更なし) | Maven Central | FR1.3 |
| spring-boot-dependencies BOM | 4.1.0 | 4.1.2 | Maven Central | FR2.1 |
| spring-cloud-dependencies BOM | 2025.1.2 | 2025.1.4 | Maven Central(2026.0.0 は RC2 なので対象外。2025.1.x は現行の Spring Boot 4.1 系で使われている系列) | FR2.2 |
| org.jspecify:jspecify | 1.0.0 | 1.0.1 | Maven Central | FR2.3 |
| org.graalvm.js:js / js-scriptengine | 25.2.4 | 25.5.5.0.3 | Maven Central | FR2.3 |
| info.picocli:picocli-spring-boot-starter | 4.7.7 | 4.7.7(最新のため変更なし) | Maven Central | FR2.3 |
| make-you-chic-ui(submodule) | cde0e8b | d112795(upstream main の HEAD) | git ls-remote | FR6.1 |
| actions/checkout | v7 | v7(最新 v7.0.1) | GitHub Releases | FR7.1 |
| actions/setup-java | v5 | v6(最新 v6.2.0) | GitHub Releases | FR7.1 |
| actions/setup-node | v7 | v7(最新 v7.1.0) | GitHub Releases | FR7.1 |
| actions/upload-artifact | v7 | v7(最新 v7.0.2) | GitHub Releases | FR7.1 |

frontend(`client/webconsole/frontend`、`npm outdated` で確認):

| パッケージ | 現行 | 更新先 |
|---|---|---|
| react / react-dom | 19.2.8 | 19.3.1 |
| react-router-dom | 7.18.2 | 7.18.5 |
| @fontsource/noto-sans-jp / noto-serif-jp | 5.3.0 | 5.3.1 |
| @fontsource/noto-sans-mono | 5.3.0 | 5.3.0(最新) |
| @testing-library/jest-dom | 7.0.1 | 7.0.1(最新) |
| @testing-library/react | 16.3.2 | 16.3.3 |
| @testing-library/user-event | 14.6.4 | 14.6.8 |
| @types/react / @types/react-dom | 19.2.18 / 19.2.4 | 19.3.0 / 19.3.0 |
| @typescript-eslint/parser | 8.67.0 | 8.72.1 |
| @vitejs/plugin-react | 6.0.5 | 6.2.1 |
| eslint | 10.8.1 | 10.14.0 |
| eslint-plugin-react-hooks | 7.1.1 | 7.1.1(最新) |
| jsdom | 30.0.1 | 31.0.0(メジャー) |
| oxlint | 1.78.0 | 1.92.0 |
| prettier | 3.9.6 | 3.9.10 |
| rimraf | 6.1.3 | 6.1.4 |
| stylelint | 17.14.1 | 18.0.0(メジャー) |
| stylelint-config-standard | 40.0.0 | 41.0.0(メジャー) |
| typescript | 6.0.3 | 6.0.3(据え置き。下の判断を参照) |
| vite | 8.2.1 | 8.3.6 |
| vitest | 4.1.10 | 5.1.0(メジャー) |

e2e(`npm outdated` で確認):

| パッケージ | 現行 | 更新先 |
|---|---|---|
| @playwright/test | 1.62.1 | 1.65.0 |
| @types/node | 26.2.0 | 26.6.6 |
| cross-env | 10.1.0 | 10.1.0(最新) |
| prettier | 3.9.6 | 3.9.10 |
| typescript | 7.0.2 | 7.0.2(最新) |

## コード生成中の判断

- **TypeScript(FR5)**: 最新の `@typescript-eslint/parser` 8.72.1 の peerDependencies は `typescript >=4.8.4 <6.1.0` です。そのため、frontend を TypeScript 7 にすると lint 系と両立しません。確認したところ「A. frontendは6のまま」が選ばれました。frontend は 6.0.3 のまま lint 系を最新にし、e2e は 7.0.2 のままにします。FR5(メジャーを揃える)は今回は見送ります(traceability では Deferred)。
- **Spring Cloud(FR2.2)**: Spring Boot 4.1 系に対応する安定版の系列のうち、最新の 2025.1.4 を使います。ビルドとテストが通ることで互換性を確認します。

## 手順

- [x] Step 1: 更新前の基準を記録する(NFR1)。`./gradlew build`、`npm --prefix client/webconsole/frontend run test`、`npm --prefix client/webconsole/frontend run lint` を実行し、テスト件数と成否を `code-summary.md` に書く。e2e は Build and Test で実行する。
- [x] Step 2: テストランナーを確認する。Gradle の test タスク、frontend の Vitest、e2e の Playwright の設定がそのまま動くことを確かめ、使うコマンドを `unit-test-instructions.md` のとおりに固める。
- [x] Step 3: Gradle wrapper を 9.9.0 にする(FR1.1)。`./gradlew wrapper --gradle-version 9.9.0` を2回実行し、`gradle-wrapper.properties`、`gradlew`、`gradlew.bat`、`gradle-wrapper.jar` を作り直す。`distributionSha256Sum` を使っている場合は、その値も更新する。
- [x] Step 4: Spring Boot のプラグインと BOM を 4.1.2 にする(FR1.2、FR2.1)。対象は `lib/`、`demo/`、`client/cli/`、`client/webconsole/` の `build.gradle.kts`。dependency-management 1.1.7 はそのまま(FR1.3)。
- [x] Step 5: Spring Cloud BOM を 2025.1.4 にする(FR2.2)。対象は `client/webconsole/build.gradle.kts`。
- [x] Step 6: ルート `build.gradle.kts` の `subprojects` でまとめている版を更新する(FR2.3、FR2.4)。jspecify は 1.0.1、GraalVM js と js-scriptengine は 25.5.5.0.3、picocli は 4.7.7 のまま。BOM が管理している依存には版を書かない。
- [x] Step 7: Java 側をビルドしてテストする(FR8、NFR1)。`./gradlew build -x npmInstall -x npmBuild` か、frontend を含めた `./gradlew build` を実行する。非推奨 API や破壊的な変更が出たら直す。Java toolchain は 25 のまま変えない。
- [x] Step 8: make-you-chic-ui を d112795 に進める(FR6.1)。`git -C client/webconsole/frontend/vendor/make-you-chic-ui fetch origin` のあと `git -C client/webconsole/frontend/vendor/make-you-chic-ui checkout d112795` を実行し、superproject 側の submodule 参照を更新する。
- [x] Step 9: frontend の npm 依存を、上の表のとおりに更新する(FR3.1、FR6.3)。`package.json` の指定を書き換え、`npm --prefix client/webconsole/frontend install` で `package-lock.json` を作り直す(FR3.2)。react / react-dom が make-you-chic-ui の peerDependencies に収まっていることも確かめる。
- [x] Step 10: メジャー更新に合わせて frontend を直す(FR3.3)。Vitest 5、jsdom 31、Stylelint 18 / stylelint-config-standard 41 の移行内容を確かめ、`vitest.config.ts`、`vite.config.ts`、`.stylelintrc*`、`eslint.config.*`、テストのセットアップ、ソースを必要な分だけ直す。`dedupe: ['react','react-dom']` は残す。
- [x] Step 11: make-you-chic-ui と frontend を作り直して検証する(FR6.2、NFR1)。`./gradlew :client:webconsole:vendorInstall :client:webconsole:vendorBuild` のあと、frontend の `npm run build`、`npm run test`、`npm run lint` を実行し、すべて成功させる。
- [x] Step 12: e2e の npm 依存を、上の表のとおりに更新する(FR4.1)。`npm --prefix e2e install` で `package-lock.json` を作り直す(FR4.2)。Playwright のブラウザは `npx --prefix e2e playwright install` で更新する。
- [x] Step 13: GitHub Actions を更新する(FR7.1、FR7.2)。`.github/workflows/e2e.yml` の `actions/setup-java@v5` を `@v6` にする。他の actions は v7 のまま。Java 25 / temurin も変えない。v6 で入力名が変わっていれば合わせる。
- [x] Step 14: README を直す(FR9.1、FR9.2)。`README.md` と `lib/README.md` の版の表記(Spring Boot 4.1.2、jspecify 1.0.1、GraalVM JS 25.5.5.0.3 など)を更新する。「Material-UI」は make-you-chic-ui にする。「Node.js 18以上」は、更新後の Vite(`^20.19.0 || >=22.12.0`)、Vitest、jsdom などの `engines` のうち最も厳しい条件にする。
- [x] Step 15: 全体の回帰を確認する(NFR1、NFR2、NFR3)。`./gradlew clean build` を実行し、frontend の test と lint を再実行し、Step 1 の基準と比べる。frontend と e2e で `npm audit --audit-level=high` を実行し、high 以上の脆弱性が新しく増えていないことを確かめる。
- [x] Step 16: `code-summary.md` と `traceability.json` を書く。FR5 は Deferred にする。

## テストの方針

- 振る舞いを変える変更ではないので、新しいテストファイルは追加しません。既存のテスト(Java の JUnit、frontend の Vitest、e2e の Playwright)で回帰がないことを確かめます(NFR1、NFR2)。
- 各 FR はコマンドとファイルの確認で検証します。ビルドファイル、`package.json`、`package-lock.json`、submodule の参照、ワークフローファイル、README に書かれた版が、上の表と一致することを Build and Test で確かめます。
- テストの設定ファイル(`vitest.config.ts` など)は、メジャー更新で必要になった分だけ直します(Step 10)。

## Testing Contract

```json
{
  "version": 1,
  "methodology": "test-after",
  "source": "org",
  "ordering": "implement each applicable testable layer, then write and run that layer's tests.",
  "scope": "express",
  "test_strategy": "minimal",
  "project_type": "brownfield",
  "applicable_notes": [
    {
      "layer": "org",
      "text": "We treat tests as a first-class deliverable in every Bolt. The specific\nmethodology (TDD, BDD, ATDD, or classic test-after) is affirmed at\npractices-discovery and recorded in `team.md` under this heading with explicit\n`Methodology` and `Ordering` fields; Code Generation resolves those fields\nindependently from coverage, tooling, and scope notes.\n\nWhen no posture has been affirmed, our default per scope is:\n- **Methodology**: test-after\n- **Ordering**: implement each applicable testable layer, then write and run\n  that layer's tests.\n- `mvp`, `enterprise`, `feature`, `infra`, `classic` add an 80% line-coverage\n  floor and CI execution before merge.\n- `bugfix`, `security-patch` add a targeted regression for the specific\n  bug/vulnerability and require the existing suite to remain green.\n- `express` uses the Minimal strategy: requirement-driven unit tests (one per\n  requirement, with a happy-path floor per component); existing tests remain\n  green.\n- `poc`, `refactor`, `workshop` add no extra new-test floor and require the\n  existing suite to remain green.\n\nThe active `Test Strategy` still applies in every scope and determines test\nvolume/types. Scope floors are additive; they never reduce or replace the\nselected strategy.\n\nBuild and Test verifies defined coverage floors and affirmed quality targets;\nthey may not be weakened to make a step pass.\n\nAffirm a stricter posture in `team.md` if the team commits to one."
    }
  ],
  "obligations": {
    "strategy": "minimal",
    "strategy_volume": [
      "One verifiable test per requirement at the narrowest effective level.",
      "At least one happy-path unit test per component.",
      "Unit tests are the default; a bugfix/security scope floor may require an integration or E2E regression when that is the narrowest level that reproduces the defect."
    ],
    "scope_floor": [
      "Keep the existing test suite green.",
      "This scope adds no extra new-test floor beyond the selected test strategy."
    ],
    "combination_rule": "Apply every selected-strategy obligation and every scope-floor obligation; neither replaces the other, and a targeted scope regression may add the narrowest necessary test type beyond the strategy default."
  },
  "plan_profile": {
    "methodology": "test-after",
    "runner_step": "Verify the existing test runner/configuration and record the exact unit-scoped command.",
    "runner_ready_before_first_test": true,
    "testable_layers": [
      "Data model / database behavior",
      "Repository / data access",
      "Business logic",
      "API / endpoint",
      "Frontend behavior"
    ],
    "steps": [
      "Project structure and production configuration skeleton.",
      "Verify the existing test runner/configuration and record the exact unit-scoped command.",
      "Data model / database behavior - implement.",
      "Data model / database behavior - write and run its tests after implementation.",
      "Repository / data access - implement.",
      "Repository / data access - write and run its tests after implementation.",
      "Business logic - implement.",
      "Business logic - write and run its tests after implementation.",
      "API / endpoint - implement.",
      "API / endpoint - write and run its tests after implementation.",
      "Frontend behavior - implement.",
      "Frontend behavior - write and run its tests after implementation.",
      "Environment/build configuration.",
      "Documentation and traceability."
    ]
  },
  "input_sha256": "sha256:c8f84e35190e007d9863fad236154d0269ab9bf633fc2a3ff106ed965ba4a9b9",
  "contract_sha256": "sha256:bb76c1b22f8307be6e5780d50cabab891684449d5b164bd0e825e9e4e5c61e5b"
}
```
