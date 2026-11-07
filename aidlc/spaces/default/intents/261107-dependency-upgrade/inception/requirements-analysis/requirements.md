# 要件定義 — 依存ライブラリ最新化

## 依頼の分析

- 依頼(原文): 「依存ライブラリ最新化。ビルドツールも含め。あとmake-you-chic-uiも。」 [desc]
- 目的: ビルドツールを含むすべての依存を最新の安定版に上げ、make-you-chic-ui を最新に追従させる。既存の動作とテストは保つ。
- 種別: 保守(依存の更新)、ブラウンフィールド、システム全体
- 複雑さ: 標準。破壊的な変更を含むメジャー更新が混ざる可能性がある。
- 現行バージョンの出典: `aidlc/spaces/default/codekb/cherry-testtool/technology-stack.md`、`dependencies.md`

用語: 「最新の安定版」とは、作業の時点で Maven Central、Gradle Plugin Portal、npm レジストリ、gradle.org、GitHub Releases が公開している最新の正式リリースを指します。プレリリース版(alpha、beta、RC、M、SNAPSHOT、npm の `next` タグなど)は含みません。

## 機能要件

### FR1 Gradle ビルドツールの更新 [desc][Q1]

- **FR1.1** Gradle wrapper(`gradle/wrapper/gradle-wrapper.properties`、現行 9.6.1)を最新の安定版に更新する。wrapper のスクリプトと jar も同じ版で作り直す。
- **FR1.2** `org.springframework.boot` Gradle プラグイン(現行 4.1.0)を最新の安定版に更新する。対象は `demo`、`client/cli`、`client/webconsole` のすべての宣言。
- **FR1.3** `io.spring.dependency-management` プラグイン(現行 1.1.7)を最新の安定版に更新する。対象はルートとサブプロジェクト4つのすべての宣言。

合否: 上の各ファイルに書かれた版が、作業時点の最新の安定版と一致すること。同じ対象の版が複数の場所に書かれている場合は、すべて同じ値であること。

### FR2 Java ライブラリと BOM の更新 [desc][Q1]

- **FR2.1** `spring-boot-dependencies` BOM(現行 4.1.0)を、FR1.2 と同じ版に更新する。対象は4モジュールすべて。
- **FR2.2** `spring-cloud-dependencies` BOM(現行 2025.1.2)を、FR2.1 の Spring Boot に対応する最新の安定版に更新する。対応関係は Spring Cloud の公式対応表に従う。
- **FR2.3** ルート `build.gradle.kts` の `subprojects` にまとめて書かれている版を、それぞれ最新の安定版に更新する。対象は `org.jspecify:jspecify`(1.0.0)、`org.graalvm.js:js`・`js-scriptengine`(25.2.4。2つは同じ版)、`info.picocli:picocli-spring-boot-starter`(4.7.7)。
- **FR2.4** BOM が版を管理している依存(Jackson、JUnit、Mockito、Spring Security など)には、個別に版を書かない。BOM の更新に任せる。

合否: 各版が最新の安定版、または対応表に従う版になっていること。`./gradlew build` が成功すること(NFR1)。

### FR3 frontend の npm 依存の更新 [desc][Q1]

- **FR3.1** `client/webconsole/frontend/package.json` の dependencies と devDependencies を、すべて最新の安定版にする。メジャー更新も含む。対象は `technology-stack.md` と `dependencies.md` に載っている全パッケージ。
- **FR3.2** `package-lock.json` を作り直し、直接依存の解決版が FR3.1 の指定と一致するようにする。
- **FR3.3** メジャー更新で設定ファイルやソースに破壊的な変更が必要になった場合は、それに合わせて直す。対象は ESLint、oxlint、Stylelint、Vite、Vitest、TypeScript などの設定と、frontend のソース。

合否: 各パッケージの指定と解決版が最新の安定版であること。frontend の `npm run build`、`npm run test`、`npm run lint` が成功すること(NFR1)。

### FR4 e2e の npm 依存の更新 [desc][Q1]

- **FR4.1** `e2e/package.json` の依存をすべて最新の安定版にする。対象は `@playwright/test`、`@types/node`、`cross-env`、`prettier`、`typescript`。
- **FR4.2** `package-lock.json` を作り直す。

合否: 各パッケージの指定と解決版が最新の安定版であること。e2e の `npm run test:e2e` が成功すること(NFR1)。

### FR5 TypeScript のメジャーバージョンを揃える [Q3]

- **FR5.1** frontend と e2e の `typescript` を、同じ最新の安定版にする。

合否: 2つの `package.json` の `typescript` の指定と、`package-lock.json` の解決版が一致すること。

### FR6 make-you-chic-ui の更新 [desc]

- **FR6.1** submodule `client/webconsole/frontend/vendor/make-you-chic-ui` の参照コミットを、upstream(`https://github.com/agwlvssainokuni/make-you-chic-ui.git`)の `main` の最新コミットに進める。現行は `cde0e8b`。
- **FR6.2** submodule 側の更新後、Gradle の `vendorInstall` / `vendorBuild` で作り直す。frontend 側の `package-lock.json` も、その結果と矛盾がないようにする。
- **FR6.3** submodule 側の devDependencies と peerDependencies に合わせて、frontend の `react` / `react-dom` の版が peerDependencies の範囲に収まるようにする。`dedupe` の前提を保つため。

合否: superproject に記録されている submodule のコミットが、作業時点の upstream `main` の HEAD と一致すること。`./gradlew build` で frontend の同梱まで成功すること。

### FR7 GitHub Actions の更新 [Q4]

- **FR7.1** `.github/workflows/e2e.yml` の actions を、それぞれ最新の安定版のメジャータグに更新する。対象は `actions/checkout`、`actions/setup-java`、`actions/setup-node`、`actions/upload-artifact`。
- **FR7.2** `setup-java` の Java は 25 のまま変えない(FR8)。

合否: ワークフローファイルの各 `uses:` が、作業時点の各 action の最新メジャータグになっていること。

### FR8 Java バージョンの据え置き [Q2]

- **FR8.1** Java toolchain(source / target)は 25(LTS)のまま変えない。CI の temurin 25 も変えない。
- **FR8.2** FR1 と FR2 で選ぶ版は、Java 25 でビルドと実行ができるものに限る。

合否: 各 `build.gradle.kts` の `toolchain` の版と CI の Java の版が 25 のままであること。

### FR9 ドキュメントの記載の更新 [Q4]

- **FR9.1** `README.md` と `lib/README.md` に直接書かれたバージョン(Spring Boot、jspecify、GraalVM JS など)を、FR1〜FR2 で更新した版に合わせる。
- **FR9.2** `README.md` の古い記述を実態に合わせて直す。技術スタックの「Material-UI」は make-you-chic-ui にする。前提条件の「Node.js 18以上」は、更新後のツールが求める Node.js のバージョンにする。

合否: 2つの README に書かれたバージョンが、ビルドファイルの値と一致すること。「Material-UI」の記述が残っていないこと。Node.js の前提条件が、更新後の Vite などの要件と矛盾しないこと。

## 非機能要件

- **NFR1 回帰なし**: 更新後、次がすべて成功すること。更新前に同じコマンドで基準を記録し、更新後と比べる。
  - `./gradlew build`(Java のテストを含む)
  - frontend の `npm run test` と `npm run lint`
  - e2e の `npm run test:e2e`
- **NFR2 動作の互換性**: lib、demo、client:cli、client:webconsole の外部に見える振る舞いを変えないこと。対象は HTTP API、CLI の引数、Web コンソールの画面と Basic 認証。NFR1 のテストと e2e で確認する。
- **NFR3 セキュリティ**: 更新後の npm 依存について、`npm audit` で high 以上の既知の脆弱性が新しく増えていないこと。

## 制約

- Java は 25 のまま変えない(FR8)。ビルドツールとライブラリは、Java 25 で動く最新版から選ぶ。 [Q2]
- Spring Cloud は Spring Boot との公式対応表に従う。 [desc]
- 版をまとめて管理する仕組み(バージョンカタログ)を新しく入れることは、今回の範囲に含めない(範囲外を参照)。

## 前提

- 「最新の安定版」は作業の時点で決める。参照した版は、コード生成の計画に明記する。 [assumption]
- make-you-chic-ui の upstream `main` は、ビルドできる状態にある。 [assumption]

## 範囲外

- Java のバージョンアップ(FR8)
- バージョンカタログの導入など、ビルド構成の作り直し
- 依存の更新に必要なもの以外の機能追加やリファクタリング
- make-you-chic-ui のリポジトリそのものへの変更

## 未解決の事項

- frontend の lint 系ツール(`@typescript-eslint/parser` など)が、最新の TypeScript に対応していない可能性があります。その場合、FR5(TypeScript を最新で揃える)と FR3(lint 系も最新にする)は同時に満たせません。どちらを優先するかは、コード生成の計画のときに相談して決めます。
- メジャー更新で大きな移行作業が必要になったときに、見送るか対応するかの判断。Q1 では「すべて最新」が選ばれているので、原則は対応します。
