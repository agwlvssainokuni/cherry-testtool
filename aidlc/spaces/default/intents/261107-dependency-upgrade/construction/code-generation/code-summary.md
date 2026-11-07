# コード生成サマリー — 依存ライブラリ最新化

単位(Unit)に分けない express の作業として、計画の 16 手順を順に実行しました。振る舞いを変える変更ではないので、新しいテストファイルは追加していません。

## 変更したファイル

| ファイル | 内容 | 要件 |
|---|---|---|
| `gradle/wrapper/gradle-wrapper.properties` | 配布物を `gradle-9.9.0-bin.zip` に変更 | FR1.1 |
| `gradle/wrapper/gradle-wrapper.jar`、`gradlew.bat` | `./gradlew wrapper --gradle-version 9.9.0` を2回実行して作り直し(`gradlew` は結果が同じで差分なし) | FR1.1 |
| `lib/build.gradle.kts` | spring-boot-dependencies BOM を 4.1.2 に変更 | FR2.1 |
| `demo/build.gradle.kts`、`client/cli/build.gradle.kts` | Spring Boot プラグインと BOM を 4.1.2 に変更 | FR1.2、FR2.1 |
| `client/webconsole/build.gradle.kts` | Spring Boot プラグインと BOM を 4.1.2、spring-cloud-dependencies を 2025.1.4 に変更 | FR1.2、FR2.1、FR2.2 |
| `build.gradle.kts` | jspecify を 1.0.1、GraalVM js / js-scriptengine を 25.5.5.0.3 に変更(picocli 4.7.7 と dependency-management 1.1.7 は最新のため変更なし) | FR1.3、FR2.3 |
| `lib/src/test/java/cherry/testtool/script/ScriptProcessorTest.java` | `testEngineVersion` の期待値を `25.5.5.0.3` に変更(下の判断を参照) | FR2.3、NFR1 |
| `client/webconsole/frontend/vendor/make-you-chic-ui`(submodule の参照) | cde0e8b から d112795 に変更(superproject の作業ツリー上の参照。コミットはしていない) | FR6.1 |
| `client/webconsole/frontend/package.json`、`package-lock.json` | 計画の表のとおりに更新して lock を作り直し(typescript は 6.0.3 のまま) | FR3.1、FR3.2、FR6.3 |
| `e2e/package.json`、`package-lock.json` | @playwright/test 1.65.0、@types/node 26.6.6、prettier 3.9.10 に更新して lock を作り直し | FR4.1、FR4.2 |
| `.github/workflows/e2e.yml` | `actions/setup-java@v5` を `@v6` に変更(他は v7 のまま、temurin / Java 25 も変更なし) | FR7.1、FR7.2 |
| `README.md` | Spring Boot 4.1.2、GraalVM JavaScript 25.5.5.0.3、「Material-UI」を make-you-chic-ui に、Node.js の前提条件を更新 | FR9.1、FR9.2 |
| `lib/README.md` | BOM の版を 4.1.2、jspecify 1.0.1、GraalVM js / js-scriptengine 25.5.5.0.3 に更新 | FR9.1 |

Playwright のブラウザは `npx --prefix e2e playwright install` で、ユーザーのキャッシュ(`~/Library/Caches/ms-playwright/`)に入れ直しました。リポジトリ内のファイルは変わりません。

## 主な判断

- **GraalVM JS の版を固定しているテスト**: `ScriptProcessorTest.testEngineVersion` は、テストのコメントにあるとおり「依存更新時に変化し、破壊的変更の有無を再確認するきっかけとする」ための版の固定です。更新後に `expected: <25.2.4> but was: <25.5.5.0.3>` で失敗しました。GraalVM JS の動きを確かめる他のテスト(JS 配列、`Java.type`、`args` / `argN` の受け渡しなど)はすべて成功したので、期待値だけを新しい版にしました。基準を緩めたのではなく、版の固定値を更新しただけです。
- **frontend のメジャー更新(Step 10)**: Vitest 5、jsdom 31、Stylelint 18、stylelint-config-standard 41 の移行ガイドを確認しました。Vitest 5 の破壊的変更(`clearMocks` の既定が true になる、ブロック内の `vi.mock` が例外になる、親ディレクトリの設定を探さなくなるなど)と、Stylelint 18 の削除・変更されたルール(`declaration-block-single-line-max-declarations`、`selector-max-specificity` の `ignoreSelectors` など)は、このプロジェクトの設定では使っていません。設定を変えずに test、lint、lint:css がすべて成功したので、`vitest.config.ts`、`vite.config.ts`、`.stylelintrc.json`、`eslint.config.js`、ソースは変更していません。`dedupe: ['react','react-dom']` はそのままです。
- **react の peerDependencies(FR6.3)**: make-you-chic-ui d112795 の peerDependencies は `react` / `react-dom` が `^19.0.0` で、19.3.1 は範囲内です。`npm ls` でも react / react-dom は 1 つにまとまっています(deduped)。
- **Node.js の前提条件(FR9.2)**: 更新後のツールの `engines` のうち最も厳しいのは jsdom 31 と Stylelint 18 / stylelint-config-standard 41 の `^22.22.2 || ^24.15.0 || >=26.0.0` です(Vitest 5 は `^22.12.0 || ^24.0.0 || >=26.0.0`、Vite 8.3.6 は `^20.19.0 || >=22.12.0`)。README には「Node.js 22.22.2以上の22系、24.15.0以上の24系、または26以上」と書き、23 系と 25 系は対象外であることも書きました。CI は `node-version: lts/*` なので、この条件を満たします。
- **setup-java v6(FR7.1)**: v6 の変更は、旧 Adopt ディストリビューションの削除や `jdkFile` 入力の改名などです。`distribution: temurin` と `java-version` はそのまま使えるので、入力は変更していません。
- **TypeScript(FR5)**: 計画のとおり、frontend は 6.0.3、e2e は 7.0.2 のままです(「A. frontendは6のまま」)。

## テスト結果(更新前と更新後)

| 対象 | コマンド | 更新前 | 更新後 |
|---|---|---|---|
| lib | `./gradlew clean build` | 34 件成功 | 34 件成功 |
| demo | 同上 | 3 件成功 | 3 件成功 |
| client:cli | 同上 | 19 件成功 | 19 件成功 |
| client:webconsole | 同上 | 8 件成功 | 8 件成功(jar に frontend の `static/` を同梱) |
| Java 合計 | 同上 | 64 件成功、失敗 0、スキップ 0 | 64 件成功、失敗 0、スキップ 0 |
| frontend 単体テスト | `npm --prefix client/webconsole/frontend run test` | 9 ファイル 32 件成功(Vitest 4.1.10) | 9 ファイル 32 件成功(Vitest 5.1.0) |
| frontend lint | `npm --prefix client/webconsole/frontend run lint` | 成功 | 成功 |
| frontend CSS lint(参考) | `npm --prefix client/webconsole/frontend run lint:css` | 成功 | 成功 |
| frontend build | `npm --prefix client/webconsole/frontend run build` | (`./gradlew build` 内で成功) | 成功 |
| frontend audit | `npm --prefix client/webconsole/frontend audit --audit-level=high` | 18 件(moderate 11、high 7) | 6 件(moderate 5、high 1) |
| e2e audit | `npm --prefix e2e audit --audit-level=high` | 0 件 | 0 件 |

audit の補足(NFR3):

- 更新後に残る high は zod 4.4.3 の 1 件だけで、更新前からあったものです。eslint-plugin-react-hooks 7.1.1(最新版)が依存しています。新しく増えた high 以上の脆弱性はありません。
- 残る moderate 5 件は minimatch 経由(eslint、@typescript-eslint/parser)です。npm audit が示す修正は eslint 9 や @typescript-eslint/parser 6 へのダウングレードなので、適用していません。
- `npm audit fix` は計画にないため実行していません。

カバレッジの計測は、どのモジュールにも設定されていません(`unit-test-instructions.md` のとおり)。

## この段階で実行していないテスト

- **e2e(Playwright)**: `npm --prefix e2e run test:e2e` は計画のとおり Build and Test で実行します。依存の更新と、ブラウザの入れ直しまでは済んでいます。NFR1 と NFR2 のうち e2e で確かめる部分(HTTP API、CLI の引数、Web コンソールの画面と Basic 認証)は、Build and Test での確認が残っています。
- **CI(GitHub Actions)**: `e2e.yml` の setup-java@v6 は、ローカルでは実行していません。push か pull request で CI が動いたときに確かめることになります。

## 計画との違い

- **Step 1**: 計画では `./gradlew build` ですが、キャッシュで全タスクが UP-TO-DATE になり件数を取れなかったため、`./gradlew clean build` で基準を取り直しました。参考に、lint:css と両方の audit の基準も取りました。
- **Step 7**: 計画どおり、frontend を除いて実行しました(`-x npmInstall -x npmBuild` に加えて `-x vendorInstall -x vendorBuild`)。frontend を含めた確認は Step 15 の `./gradlew clean build` で行いました。
- **Step 10**: 修正が必要な箇所がなかったため、ファイルは変更していません。
- **Step 11**: 1 回目の `./gradlew :client:webconsole:vendorInstall` が `Cannot run program "npm" ... error: 2 (No such file or directory)` で失敗しました。`--no-daemon` では成功し、`./gradlew --stop` でデーモンを再起動したあとは通常の起動でも成功しました。wrapper の更新中に起動した 9.9.0 のデーモンが npm の PATH(Volta の `~/.volta/bin`)を持っていなかったためと見られ、ビルドの定義の問題ではありません。ビルドファイルは変更していません。
