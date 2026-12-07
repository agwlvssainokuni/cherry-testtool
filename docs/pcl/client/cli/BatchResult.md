# PCL: BatchResult

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/service/BatchResult.java`（要素: `FileProcessingResult`）
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/service/BatchResultTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[results]** | | | | |
| IN | IN-1.1 | └ 0件 | ◯ | | | |
| IN | IN-1.2 | └ すべて成功（2件） | | ◯ | | |
| IN | IN-1.3 | └ すべて失敗（3件） | | | ◯ | |
| IN | IN-1.4 | └ 成功と失敗が混在（成功3件・失敗2件、交互に並ぶ） | | | | ◯ |
| OU | OU-1 | **[failureCount()]** | | | | |
| OU | OU-1.1 | └ 0 | ◯ | ◯ | | |
| OU | OU-1.2 | └ 結果の件数と等しい（3） | | | ◯ | |
| OU | OU-1.3 | └ 失敗の数と等しい（2） | | | | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testFailureCount_EmptyResults_ReturnsZero` — 結果が0件なら失敗件数は0
- C02: `testFailureCount_AllSucceeded_ReturnsZero` — すべて成功なら失敗件数は0
- C03: `testFailureCount_AllFailed_ReturnsResultCount` — すべて失敗なら失敗件数は結果の件数と等しい
- C04: `testFailureCount_Mixed_ReturnsNumberOfFailures` — 成功と失敗が混在すると、失敗件数は失敗の数と等しい

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成（2026-12-07、未確定だった境界、FR9）**: 既存PCL・既存テストなし。テストクラスを新設し、C01〜C04 を作成しました。
- **`FileProcessingResult`**: 値を保持するだけのrecordのため、単独のテストはありません（このクラスのテストとサービスのテストで使用）。
- **仕様由来で◯なしの行（テスト未作成）**: なし。
- **終了コードとの関係**: 各コマンドは`failureCount() == 0`なら0、それ以外は1を返します（[CliCommands](CliCommands.md)）。
