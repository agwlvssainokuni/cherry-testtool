# テスト結果

実施日: 2026-12-06

## ビルド

| コマンド | 結果 | 備考 |
| :--- | :--- | :--- |
| `./gradlew clean build` | 成功（終了コード 0、`BUILD SUCCESSFUL in 17s`） | `:demo`、`:lib`、`:client:cli`、`:client:webconsole` のビルドと全テスト。frontend の npm ビルドは入力に変更がなく `UP-TO-DATE` |

## テスト結果（`./gradlew clean build` の JUnit XML より）

| モジュール | 件数 | 成功 | 失敗 | エラー | スキップ |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `:demo` | 3 | 3 | 0 | 0 | 0 |
| `:lib` | 60 | 60 | 0 | 0 | 0 |
| `:client:cli` | 21 | 21 | 0 | 0 | 0 |
| `:client:webconsole` | 21 | 21 | 0 | 0 | 0 |
| 合計 | 105 | 105 | 0 | 0 | 0 |

補強前（Code Generation Step 2 のベースライン）は対象3モジュールで 61件。補強後は同3モジュールで 102件（+41件）。`:demo` の3件は今回変更していない。

## 補強対象に絞ったテストコマンド（`unit-test-instructions.md`。各1回実行）

| コマンド | 終了コード |
| :--- | :---: |
| `./gradlew :lib:test --tests 'cherry.testtool.reflect.ReflectionResolverTest' --tests 'cherry.testtool.invoker.InvokerServiceTest' --tests 'cherry.testtool.stub.StubConfigLoaderTest' --tests 'cherry.testtool.web.TesttoolControllerTest'` | 0 |
| `./gradlew :client:cli:test --tests 'cherry.testtool.cli.service.StubConfigServiceTest'` | 0 |
| `./gradlew :client:webconsole:test --tests 'cherry.testtool.webconsole.GatewayRouteConfigTest' --tests 'cherry.testtool.webconsole.WebSecurityConfigAuthEnabledTest' --tests 'cherry.testtool.webconsole.WebSecurityConfigBcryptTest'` | 0 |

## 失敗の詳細

なし。

## カバレッジ

カバレッジ計測（JaCoCo 等）は導入していない（要件 Q4: A、制約 C4）。行カバレッジは不明。要件単位の対応は `cross-unit-traceability.md` を参照。

## 本体コードの変更有無（NFR2）

`git diff 576d098..HEAD -- '*/src/main/*'` の出力は空（本体コードの変更なし）。

## 実行していないテスト

- e2e（Playwright、`e2e/`）と frontend の Vitest は、今回の変更対象外のため実行していない（CI の e2e ワークフローは従来どおり）。

## Target Verification Matrix（確定）

`build-and-test-summary.md` と同じ内容。

| Target ID | Source | Expected | Actual | Evidence | Owning Stage | Verdict |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-STRATEGY-1 | `code-generation-plan.md` Testing Contract `obligations.strategy_volume[0]` | 要件ごとに検証テストが1件以上 | FR1.1〜FR7.3 の41件すべてに対応テストあり | `cross-unit-traceability.md` | build-and-test | Met |
| TC-STRATEGY-2 | 同 `strategy_volume[1]` | 補強対象の各コンポーネントに正常系テストが1件以上 | 補強対象8テストクラスすべてに正常系あり | `code-generation/code-summary.md`「テスト件数」 | build-and-test | Met |
| TC-SCOPE-1 | 同 `scope_floor[0]` | 既存のテストがすべて成功し続ける | 105件中105件成功 | `./gradlew clean build`（本書「テスト結果」） | build-and-test | Met |
| NFR1 | `requirements.md` NFR1 | `./gradlew build` が成功し全テストが通る | 成功、105件すべて成功 | `./gradlew clean build` | build-and-test | Met |
| NFR2 | `requirements.md` NFR2 | `src/main` を変更しない | 差分なし | `git diff 576d098..HEAD -- '*/src/main/*'` | build-and-test | Met |
| NFR3 | `requirements.md` NFR3 | 補強対象の各クラスで正常系1件以上・異常系/境界2件以上 | すべて満たす | `code-generation/code-summary.md`、各PCL | build-and-test | Met |
| NFR4 | `requirements.md` NFR4 | 外部プロセス・固定ポートに依存せず手作業なしで実行できる | WireMock はテスト内でランダムポート起動。`./gradlew clean build` のみで成功 | `GatewayRouteConfigTest.java`、本書「ビルド」 | build-and-test | Met |
| NFR5 | `requirements.md` NFR5 | 常に通るテストを作らない | 追加テストはすべて対象の戻り値・応答・送信内容・例外を検証している | 追加テストのコード（`code-summary.md` の一覧） | build-and-test | Met |
