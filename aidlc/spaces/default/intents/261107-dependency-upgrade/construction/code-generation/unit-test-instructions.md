# テストの実行手順 — 依存ライブラリ最新化

この作業は単位(Unit)に分けていないので、対象はプロジェクト全体です。依存を更新しても、振る舞いは変わらないはずです。そのため新しいテストは追加せず、既存のテストで回帰がないことを確かめます。

## テストの構成

| 対象 | フレームワーク | 設定 |
|---|---|---|
| lib / demo / client:cli / client:webconsole | JUnit 5、Mockito、Spring Boot Test(Gradle の test タスク) | 各 `build.gradle.kts`(lib はテスト JVM に Mockito の `-javaagent` を付ける) |
| client/webconsole/frontend | Vitest + jsdom + Testing Library | `vitest.config.ts` |
| frontend の静的検査 | ESLint、oxlint、Stylelint、Prettier | `npm run lint` |
| e2e | Playwright | `e2e/playwright.config.*`(demo / webconsole / cli の jar を起動する) |

## 実行コマンド(プロジェクトのルートで実行)

1. Java のビルドとテスト:

   ```
   ./gradlew clean build
   ```

2. frontend の単体テスト:

   ```
   npm --prefix client/webconsole/frontend run test
   ```

3. frontend の lint:

   ```
   npm --prefix client/webconsole/frontend run lint
   ```

4. e2e(先に 1 で jar を作っておくこと):

   ```
   npm --prefix e2e run test:e2e
   ```

5. 既知の脆弱性(high 以上):

   ```
   npm --prefix client/webconsole/frontend audit --audit-level=high
   npm --prefix e2e audit --audit-level=high
   ```

## カバレッジの目標

カバレッジの計測は、どのモジュールにも設定されていません。express の作業にはカバレッジの下限もありません。目標は、既存のテストが更新の前と同じ件数ですべて成功することです。

## モックとスタブ

既存のテストのやり方をそのまま使います。lib のテストは、テスト JVM に Mockito を javaagent として付けて動かします。Mockito を更新したあとも、この設定が効いていることを確かめます。

## テストデータ

既存のテストが使っているデータをそのまま使います。この作業で新しいデータは追加しません。

## 要件ごとの確認方法

| 要件 | 確認方法 |
|---|---|
| FR1.1 | `gradle/wrapper/gradle-wrapper.properties` の配布物が `gradle-9.9.0-bin.zip` になっていること |
| FR1.2、FR2.1 | 4つの `build.gradle.kts` に書かれた Spring Boot の版が 4.1.2 になっていること |
| FR1.3 | dependency-management が 1.1.7(最新)のままであること |
| FR2.2 | `client/webconsole/build.gradle.kts` の Spring Cloud の版が 2025.1.4 になっていること |
| FR2.3、FR2.4 | ルート `build.gradle.kts` の版が計画の表と一致していること。BOM が管理している依存に、個別の版が書かれていないこと |
| FR3、FR6.3 | frontend の `package.json` と `package-lock.json` の版が計画の表と一致していること。frontend の test と lint が成功すること |
| FR4 | e2e の `package.json` と `package-lock.json` の版が計画の表と一致していること。e2e が成功すること |
| FR6.1、FR6.2 | `git submodule status` で d112795 になっていること。`./gradlew build` で frontend の同梱まで成功すること |
| FR7 | `e2e.yml` が setup-java@v6 になっていること。他の actions は v7 で、Java は 25 のままであること |
| FR8 | toolchain と CI の Java が 25 のままであること |
| FR9 | README の版がビルドファイルと一致していること。「Material-UI」が残っていないこと。Node.js の前提条件が、更新後のツールの `engines` と矛盾しないこと |
| NFR1、NFR2 | 上の1〜4がすべて成功し、テストの件数が更新前の基準と同じであること |
| NFR3 | 上の5で、high 以上の脆弱性が新しく増えていないこと |
