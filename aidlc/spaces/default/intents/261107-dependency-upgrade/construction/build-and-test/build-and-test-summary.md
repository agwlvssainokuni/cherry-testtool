# Build and Test のまとめ — 依存ライブラリ最新化

## 全体の状況

- ビルド: 成功(`./gradlew clean build`、Gradle 9.9.0、Java 25)
- テスト:
  - Java 64件はすべて成功
  - frontend 32件はすべて成功し、lint も成功
  - e2e は実ブラウザ(Chromium)で、no-key 15件と with-key 8件がすべて成功。スキップはモード別の指定によるもの
- テスト戦略は Minimal なので、追加のテスト手順書(結合、性能、セキュリティ)は作っていません。

## 実行したテストの種類

| 種類 | 実行環境 | 手順書 |
|---|---|---|
| Java 単体・結合テスト(JUnit、Spring Boot Test) | JVM | `../code-generation/unit-test-instructions.md` |
| frontend 単体テスト(Vitest) | Node + jsdom | 同上 |
| frontend の静的検査(oxlint、ESLint) | Node | 同上 |
| e2e(Playwright) | 実ブラウザ(Chromium) | 同上 |
| 依存の脆弱性検査(npm audit) | Node | 同上 |

## カバレッジの期待値

カバレッジの計測と下限は、どちらも設定されていません。期待値は、既存のテストが更新前と同じ件数ですべて成功することです。この作業は単位(Unit)に分けていないので、単位ごとの目標はありません。

## Target Verification Matrix

| Target ID | Source | Expected | Actual | Evidence | Owning Stage | Verdict |
|---|---|---|---|---|---|---|
| TC-SCOPE-1 | `code-generation-plan.md` の Testing Contract(scope_floor) | 既存のテストがすべて成功する | Java 64/64、frontend 32/32、lint 成功、e2e 23件成功・失敗 0 | `test-results.md` | build-and-test | Met |
| TC-CI-1 | Testing Contract / org.md の Testing Posture | CI で実行してからマージする | CI Pipeline のステージを計画に含めていない | `aidlc-state.md`(ci-pipeline は SKIP) | — | N/A(the plan runs no CI Pipeline) |
| NFR1 | `requirements.md` | `./gradlew build`、frontend の test と lint、e2e がすべて成功し、件数が更新前と同じ | すべて成功。Java 64件と frontend 32件は更新前と同数 | `test-results.md` | build-and-test | Met |
| NFR2 | `requirements.md` | HTTP API、CLI、Web コンソールの画面、Basic 認証の振る舞いが変わらない | e2e の CLI、API プロキシ、画面(Invoker、Stubconfig)、Basic 認証、APIキーのテストがすべて成功 | `test-results.md`(Chromium) | build-and-test | Met |
| NFR3 | `requirements.md` | high 以上の脆弱性が新しく増えていない | frontend の high は 7件から 1件(更新前からある zod)に減った。e2e は 0件 | `test-results.md` | build-and-test | Met |

## 準備状況の評価

- ビルド: 準備完了
- テスト: 準備完了
- デプロイ: ローカルでの確認は完了。CI(setup-java@v6)は push まで確認できない

## 未解決の事項と制約

- **FR5.1(TypeScript のメジャーバージョンを揃える)は見送り**: ユーザーの判断です。最新の `@typescript-eslint/parser` が TypeScript 7 に対応したら、改めて対応します。
- **zod の high 1件**: 更新前からあるものです。`npm audit fix`(破壊的変更なし)で直せますが、今回の計画には含めていません。
- **CI**: `e2e.yml`(setup-java@v6)は、GitHub Actions ではまだ実行していません。
- **e2e の実行環境**: 8080番ポートを他のプロセスが `127.0.0.1` で使っていると、CLI 系と画面のテストが 405 で失敗します(`build-instructions.md` を参照)。
