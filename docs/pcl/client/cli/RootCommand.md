# PCL: RootCommand

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス: `client/cli/src/main/java/cherry/testtool/cli/command/RootCommand.java`（`stubconfig`単独実行時の`StubConfigCommand#call()`を含む）
- テストクラス: `client/cli/src/test/java/cherry/testtool/cli/command/RootCommandTest.java`
- C07〜C11 はSpringコンテキストを起動せず、モックのサービスを渡す`TestCommandFactory`（テスト用の`CommandLine.IFactory`）で`new CommandLine(rootCommand, factory)`を実行

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[APIキー（cherry.testtool.web.api-key）]** | | | | | | | | | | | |
| IN | IN-1.1 | └ 未設定（null） | ◯ | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 空文字 | | ◯ | | | | | | | | | |
| IN | IN-1.3 | └ 空白のみ（`"  \t "`） | | | | | ◯ | | | | | | |
| IN | IN-1.4 | └ 設定あり（"secret-key"） | | | ◯ | ◯ | | ◯ | | | | | |
| IN | IN-2 | **[--header 指定]** | | | | | | | | | | | |
| IN | IN-2.1 | └ 1件（"X-Foo: bar"） | ◯ | ◯ | ◯ | | ◯ | ◯ | | | | | |
| IN | IN-2.2 | └ 指定なし（空リスト） | | | | ◯ | | | ◯ | ◯ | ◯ | | |
| IN | IN-2.3 | └ コマンドラインで1件指定（`--header "X-One: 1"`） | | | | | | | | | | ◯ | ◯ |
| IN | IN-3 | **[APIキーヘッダ名（cherry.testtool.web.api-key-header）]** | | | | | | | | | | | |
| IN | IN-3.1 | └ 既定名 X-Cherry-Testtool-Api-Key | | | ◯ | ◯ | | | | | | | |
| IN | IN-3.2 | └ 既定以外の名前に変更（X-Custom-Api-Key） | | | | | | ◯ | | | | | |
| IN | IN-4 | **[コマンドライン]** | | | | | | | | | | | |
| IN | IN-4.1 | └ サブコマンドを指定せずに実行 | | | | | | | ◯ | | | | |
| IN | IN-4.4 | └ `stubconfig`を単独で実行（register / clear / show を指定しない） | | | | | | | | ◯ | | | |
| IN | IN-4.2 | └ --url を省略 | | | | | | | | | ◯ | | |
| IN | IN-4.3 | └ 共通オプション（--url / --basic-auth / --header）をサブコマンドの後ろに指定 | | | | | | | | | | ◯ | ◯ |
| IN | IN-4.5 | └ 2階層のサブコマンド（`stubconfig register`）の後ろに指定 | | | | | | | | | | | ◯ |
| OU | OU-1 | **[effectiveHeaders() の戻り値]** | | | | | | | | | | | |
| OU | OU-1.1 | └ `headers`と同一インスタンスをそのまま返す | ◯ | ◯ | | | ◯ | | | | | | |
| OU | OU-1.2 | └ 明示ヘッダの後ろにAPIキーヘッダを追加した一覧 | | | ◯ | | | | | | | | |
| OU | OU-1.3 | └ APIキーヘッダのみの一覧 | | | | ◯ | | | | | | | |
| OU | OU-1.4 | └ 明示ヘッダの後ろに、変更後の名前のAPIキーヘッダを追加した一覧（既定名では付けない） | | | | | | ◯ | | | | | |
| OU | OU-2 | **[副作用]** | | | | | | | | | | | |
| OU | OU-2.1 | └ 元の`headers`は変更されない | | | | ◯ | | | | | | | |
| OU | OU-3 | **[コマンド実行結果]** | | | | | | | | | | | |
| OU | OU-3.1 | └ Usageを標準エラーへ出力し、終了コード USAGE（2）を返す | | | | | | | ◯ | ◯ | | | |
| OU | OU-3.5 | └ Usageにサブコマンドの一覧（invoke・stubconfig / register・clear・show）が出る | | | | | | | ◯ | ◯ | | | |
| OU | OU-3.4 | └ サービスを呼ばない | | | | | | | ◯ | ◯ | | | |
| OU | OU-3.2 | └ 接続先が http://localhost:8080 になる | | | | | | | | | ◯ | | |
| OU | OU-3.3 | └ サブコマンドから共通オプションの値を参照できる（scope = INHERIT。サービスに渡る値に反映される） | | | | | | | | | | ◯ | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

- C01: `testEffectiveHeaders_ApiKeyNotConfigured_ReturnsHeadersAsIs` — APIキー未設定なら明示ヘッダをそのまま返す
- C02: `testEffectiveHeaders_ApiKeyBlank_ReturnsHeadersAsIs` — APIキーが空文字なら明示ヘッダをそのまま返す
- C03: `testEffectiveHeaders_ApiKeyConfigured_AppendsApiKeyHeader` — APIキー設定時は明示ヘッダの後ろにAPIキーヘッダを追加する
- C04: `testEffectiveHeaders_ApiKeyConfiguredWithNoExplicitHeaders_ReturnsApiKeyHeaderOnly` — 明示ヘッダなしならAPIキーヘッダだけを返し、元の一覧は変更しない
- C05: `testEffectiveHeaders_ApiKeyWhitespaceOnly_ReturnsHeadersAsIs` — APIキーが空白のみなら明示ヘッダをそのまま返す
- C06: `testEffectiveHeaders_ApiKeyHeaderNameChanged_UsesConfiguredName` — ヘッダ名を変更すると、その名前でAPIキーヘッダを付ける
- C07: `testExecute_NoSubcommand_PrintsUsageToStderr_ExitCodeUsage` — サブコマンドなしで実行すると、Usage（"Usage: cherry-testtool-cli"）を標準エラーへ出し、終了コード2を返す
- C08: `testExecute_StubconfigWithoutSubcommand_PrintsUsageToStderr_ExitCodeUsage` — `stubconfig`単独で実行すると、Usage（"Usage: cherry-testtool-cli stubconfig"）を標準エラーへ出し、終了コード2を返す
- C09: `testExecute_UrlOmitted_DefaultsToLocalhost8080` — `--url`を省略すると接続先が`http://localhost:8080`になり、その値がサービスに渡る
- C10: `testExecute_CommonOptionsAfterSubcommand_ReflectedInService` — `invoke --url ... --basic-auth ... --header ... DIR`の値がサービスに渡る
- C11: `testExecute_CommonOptionsAfterNestedSubcommand_ReflectedInService` — `stubconfig register --url ... --basic-auth ... --header ... DIR`の値がサービスに渡る

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成**: 既存PCLなし。
- **2026-12-07 補強（優先度「中」M2、未確定だったAPIキーの付け漏れ）**: C05〜C11 を追加しました。既存列（C01〜C04）のIDと検証内容は変えていません。
  - C07〜C11 は、Picocliの`CommandLine`を通して実行します。`@SpringBootTest`で`CliApplication`を起動すると引数なしで実行されUsageが出るため、Springコンテキストは起動せず、テスト用の`CommandLine.IFactory`（`TestCommandFactory`、サービスを受け取るコマンドだけをモックのサービスで生成）を使います。
  - Usageは`RootCommand`・`StubConfigCommand`が`System.err`へ直接出力するため、C07・C08 は`System.err`を差し替え、`finally`で元に戻しています。
  - テストクラスに`MockitoExtension`を付けました（C01〜C04 の検証内容は変わりません）。
  - 行の追加: `IN-2.3`・`IN-4.4`・`IN-4.5`・`OU-1.4`・`OU-3.4`・`OU-3.5`。`IN-1.3`・`IN-3.2`・`OU-3.1`・`OU-3.3` に具体的な入力値・終了コードを併記しました。
  - サブコマンドごとの終了コードとサービス呼出しは、[CliCommands](CliCommands.md)で扱います。
- **テストの範囲**: C01〜C06 は`effectiveHeaders()`だけを対象に、フィールドへ直接値を入れて検証しています。Springの`@Value`による設定値（`cherry.testtool.web.api-key`・`api-key-header`）の注入は検証していません。
- **仕様由来で◯なしの行（テスト未作成）**: なし（2026-12-07の補強で解消）。
- **OU-2.1 の範囲**: C03 では元の一覧が変わらないことを確認していません（`List.of`は変更不可のため、変更しようとすれば例外になります）。
