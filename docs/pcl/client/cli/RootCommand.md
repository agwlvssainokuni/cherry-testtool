# PCL: RootCommand

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/command/RootCommand.java`
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/command/RootCommandTest.java`

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[APIキー（cherry.testtool.web.api-key）]** | | | | |
| IN | IN-1.1 | └ 未設定（null） | ◯ | | | |
| IN | IN-1.2 | └ 空文字 | | ◯ | | |
| IN | IN-1.3 | └ 空白のみ | | | | |
| IN | IN-1.4 | └ 設定あり（"secret-key"） | | | ◯ | ◯ |
| IN | IN-2 | **[--header 指定]** | | | | |
| IN | IN-2.1 | └ 1件（"X-Foo: bar"） | ◯ | ◯ | ◯ | |
| IN | IN-2.2 | └ 指定なし（空リスト） | | | | ◯ |
| IN | IN-3 | **[APIキーヘッダ名（cherry.testtool.web.api-key-header）]** | | | | |
| IN | IN-3.1 | └ 既定名 X-Cherry-Testtool-Api-Key | | | ◯ | ◯ |
| IN | IN-3.2 | └ 既定以外の名前に変更 | | | | |
| IN | IN-4 | **[コマンドライン]** | | | | |
| IN | IN-4.1 | └ サブコマンドを指定せずに実行 | | | | |
| IN | IN-4.2 | └ --url を省略 | | | | |
| IN | IN-4.3 | └ 共通オプション（--url / --basic-auth / --header）をサブコマンドの後ろに指定 | | | | |
| OU | OU-1 | **[effectiveHeaders() の戻り値]** | | | | |
| OU | OU-1.1 | └ `headers`と同一インスタンスをそのまま返す | ◯ | ◯ | | |
| OU | OU-1.2 | └ 明示ヘッダの後ろにAPIキーヘッダを追加した一覧 | | | ◯ | |
| OU | OU-1.3 | └ APIキーヘッダのみの一覧 | | | | ◯ |
| OU | OU-2 | **[副作用]** | | | | |
| OU | OU-2.1 | └ 元の`headers`は変更されない | | | | ◯ |
| OU | OU-3 | **[コマンド実行結果]** | | | | |
| OU | OU-3.1 | └ Usageを標準エラーへ出力し、終了コード USAGE を返す | | | | |
| OU | OU-3.2 | └ 接続先が http://localhost:8080 になる | | | | |
| OU | OU-3.3 | └ サブコマンドから共通オプションの値を参照できる（scope = INHERIT） | | | | |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testEffectiveHeaders_ApiKeyNotConfigured_ReturnsHeadersAsIs` — APIキー未設定なら明示ヘッダをそのまま返す
- C02: `testEffectiveHeaders_ApiKeyBlank_ReturnsHeadersAsIs` — APIキーが空文字なら明示ヘッダをそのまま返す
- C03: `testEffectiveHeaders_ApiKeyConfigured_AppendsApiKeyHeader` — APIキー設定時は明示ヘッダの後ろにAPIキーヘッダを追加する
- C04: `testEffectiveHeaders_ApiKeyConfiguredWithNoExplicitHeaders_ReturnsApiKeyHeaderOnly` — 明示ヘッダなしならAPIキーヘッダだけを返し、元の一覧は変更しない

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **テストの範囲**: 4件とも`effectiveHeaders()`だけを対象に、フィールドへ直接値を入れて検証しています。Picocliのオプション解析と、Springの`@Value`による設定値の注入は検証していません。
- **仕様由来で◯なしの行（テスト未作成）**:
  - `IN-1.3`（APIキーが空白のみ）: `StringUtils.hasText`で未設定扱いになりますが、テストなし。
  - `IN-3.2`（ヘッダ名の変更）: lib・webconsoleと同じ設定項目を使う前提（FR10.5）ですが、名前を変えたケースのテストなし。
  - `IN-4.1` / `OU-3.1`（サブコマンド未指定）: `call()`がUsageを出して`ExitCode.USAGE`を返す分岐のテストなし。
  - `IN-4.2` / `OU-3.2`（--url の既定値）、`IN-4.3` / `OU-3.3`（INHERITの効き方）: `CommandLine`を通した解析テストなし。
- **OU-2.1 の範囲**: C03 では元の一覧が変わらないことを確認していません（`List.of`は変更不可のため、変更しようとすれば例外になります）。
