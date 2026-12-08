# テスト結果

実施日: 2026-12-09

## ビルド

| コマンド | 結果 |
| :--- | :--- |
| `./gradlew clean build` | 成功（終了コード 0、`BUILD SUCCESSFUL in 37s`） |

## テスト結果（`./gradlew clean build` の JUnit XML より）

| モジュール | 件数 | 成功 | 失敗 | エラー | スキップ |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `:demo` | 3 | 3 | 0 | 0 | 0 |
| `:lib` | 60 | 60 | 0 | 0 | 0 |
| `:client:cli` | 81 | 81 | 0 | 0 | 0 |
| `:client:webconsole` | 52 | 52 | 0 | 0 | 0 |
| 合計 | 196 | 196 | 0 | 0 | 0 |

補強前（Code Generation Step 2）は対象2モジュールで 42件、補強後は 133件（+91件）。`:demo`・`:lib` は今回変更していない（前回と同じ件数）。

## 補強対象に絞ったテストコマンド（`unit-test-instructions.md`。各1回実行）

| コマンド | 終了コード |
| :--- | :---: |
| `./gradlew :client:cli:test --tests 'cherry.testtool.cli.service.BatchResultTest' --tests 'cherry.testtool.cli.client.RequestHeaderBuilderTest' --tests 'cherry.testtool.cli.scan.ScriptFileScannerTest' --tests 'cherry.testtool.cli.service.InvokeServiceTest' --tests 'cherry.testtool.cli.service.StubConfigServiceTest' --tests 'cherry.testtool.cli.command.*' --tests 'cherry.testtool.cli.CliApplicationTest'` | 0 |
| `./gradlew :client:webconsole:test --tests 'cherry.testtool.webconsole.WebAuthPropertiesTest' --tests 'cherry.testtool.webconsole.SpaFallback*' --tests 'cherry.testtool.webconsole.WebSecurityConfigAuthEnabledTest' --tests 'cherry.testtool.webconsole.GatewayRouteConfigTest'` | 0 |

## 失敗の詳細

なし。

## カバレッジ

カバレッジ計測は導入していない（制約 C4）。要件単位の対応は `cross-unit-traceability.md` を参照。

## 本体コード・ビルド設定の変更有無（NFR2）

`git diff 7bae0e2..HEAD -- '*/src/main/*' '*build.gradle.kts'` の出力は空。

## 実行していないテスト

e2e（Playwright）と frontend の Vitest は、今回の変更対象外のため実行していない。

## Target Verification Matrix（確定）

| Target ID | Source | Expected | Actual | Evidence | Owning Stage | Verdict |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-STRATEGY-1 | `code-generation-plan.md` Testing Contract `strategy_volume[0]` | 要件ごとに検証テストが1件以上 | FR1.1〜FR12.2 の50件すべてに対応テストあり | `cross-unit-traceability.md` | build-and-test | Met |
| TC-STRATEGY-2 | 同 `strategy_volume[1]` | 補強対象の各コンポーネントに正常系テストが1件以上 | 補強対象のすべてのテストクラスに正常系あり | `code-generation/code-summary.md` | build-and-test | Met |
| TC-SCOPE-1 | 同 `scope_floor[0]` | 既存のテストがすべて成功し続ける | 196件中196件成功 | 本書「テスト結果」 | build-and-test | Met |
| NFR1 | `requirements.md` NFR1 | `./gradlew build` が成功し全テストが通る | 成功、196件すべて成功 | `./gradlew clean build` | build-and-test | Met |
| NFR2 | `requirements.md` NFR2 | `src/main`・ビルド設定を変更しない | 差分なし | `git diff 7bae0e2..HEAD -- '*/src/main/*' '*build.gradle.kts'` | build-and-test | Met |
| NFR3 | `requirements.md` NFR3 | 補強対象の各クラスで正常系1件以上・異常系/境界2件以上 | すべて満たす | `code-generation/code-summary.md`、各PCL | build-and-test | Met |
| NFR4 | `requirements.md` NFR4 | 外部プロセス・固定ポートに依存せず手作業なしで実行できる | WireMock はランダムポート、backend 停止は空きポート。`./gradlew clean build` のみで成功 | 本書「ビルド」 | build-and-test | Met |
| NFR5 | `requirements.md` NFR5 | 常に通るテストを作らない | 追加テストはすべて終了コード・送信内容・応答・例外を検証している | `code-generation/code-summary.md` の一覧 | build-and-test | Met |
