# PCL: cli のコマンド層（InvokeCommand・StubConfig*Command・CliApplication）

- モード: `JUNIT_TO_MATRIX`
- 対象列: 全列
- 対象クラス:
  - `client/cli/src/main/java/cherry/testtool/cli/command/InvokeCommand.java`
  - `client/cli/src/main/java/cherry/testtool/cli/command/StubConfigRegisterCommand.java`
  - `client/cli/src/main/java/cherry/testtool/cli/command/StubConfigClearCommand.java`
  - `client/cli/src/main/java/cherry/testtool/cli/command/StubConfigShowCommand.java`
  - `client/cli/src/main/java/cherry/testtool/cli/CliApplication.java`
- テストクラス:
  - `client/cli/src/test/java/cherry/testtool/cli/command/InvokeCommandTest.java`（C01〜C06）
  - `client/cli/src/test/java/cherry/testtool/cli/command/StubConfigCommandTest.java`（C07〜C18）
  - `client/cli/src/test/java/cherry/testtool/cli/CliApplicationTest.java`（C19〜C24）
- テスト補助: `client/cli/src/test/java/cherry/testtool/cli/command/TestCommandFactory.java`（テスト用の`CommandLine.IFactory`。サービスを受け取るコマンドだけをモックのサービスで生成し、それ以外は`CommandLine.defaultFactory()`に委ねる）
- Springコンテキストは起動しない。`InvokeService`・`StubConfigService`はMockitoでモックし、`new CommandLine(new RootCommand(), factory)`（`CliApplication`はコンストラクタへ渡す）で実行

## 1. マトリクス型PCL

| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[実行するコマンド]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ invoke | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | ◯ | | | | ◯ | ◯ |
| IN | IN-1.2 | └ stubconfig register | | | | | | | ◯ | ◯ | | | | | ◯ | | | ◯ | | | | ◯ | | | | |
| IN | IN-1.3 | └ stubconfig clear | | | | | | | | | ◯ | ◯ | | | | ◯ | | | ◯ | | | | | | | |
| IN | IN-1.4 | └ stubconfig show | | | | | | | | | | | ◯ | ◯ | | | ◯ | | | ◯ | | | | | | |
| IN | IN-1.5 | └ 引数なし（`CliApplication#run()`） | | | | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-1.6 | └ 未知のオプション（`--no-such-option`） | | | | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-2 | **[DIR 引数]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 1件 | ◯ | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | ◯ | ◯ | ◯ | | | ◯ | ◯ |
| IN | IN-2.2 | └ 2件（dir1 dir2） | | | | | ◯ | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.3 | └ 指定なし | | | | ◯ | | | | | | | | | ◯ | ◯ | ◯ | | | | | | | | | |
| IN | IN-3 | **[共通オプション・APIキー]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 共通オプションを指定しない・APIキー未設定 | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ `--url`・`--basic-auth`・`--header`（複数可）を指定し、APIキー（テスト用のダミー値）を設定 | | | | | ◯ | | | | | | | | | | | ◯ | ◯ | ◯ | | | | | | |
| IN | IN-4 | **[サービスの結果（BatchResult）]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 失敗件数0 | ◯ | | | | ◯ | ◯ | ◯ | | ◯ | | ◯ | | | | | ◯ | ◯ | ◯ | ◯ | | | | | ◯ |
| IN | IN-4.2 | └ 一部失敗（失敗件数1以上、成功もあり） | | ◯ | | | | | | ◯ | | | | ◯ | | | | | | | | | | | | |
| IN | IN-4.3 | └ すべて失敗 | | | ◯ | | | | | | | ◯ | | | | | | | | | | ◯ | | | ◯ | |
| OU | OU-1 | **[終了コード]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 0 | ◯ | | | | ◯ | | ◯ | | ◯ | | ◯ | | | | | | | | ◯ | | | | | ◯ |
| OU | OU-1.2 | └ 1 | | ◯ | ◯ | | | | | ◯ | | ◯ | | ◯ | | | | | | | | ◯ | | | ◯ | |
| OU | OU-1.3 | └ 2（USAGE） | | | | ◯ | | | | | | | | | ◯ | ◯ | ◯ | | | | | | ◯ | ◯ | | |
| OU | OU-2 | **[サービス呼出し]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ `InvokeService#invokeAll`を呼ぶ | ◯ | | | | ◯ | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ `StubConfigService#registerAll`を呼ぶ | | | | | | | ◯ | | | | | | | | | ◯ | | | | | | | | |
| OU | OU-2.3 | └ `StubConfigService#clearAll`を呼ぶ | | | | | | | | | ◯ | | | | | | | | ◯ | | | | | | | |
| OU | OU-2.4 | └ `StubConfigService#showAll`を呼ぶ | | | | | | | | | | | ◯ | | | | | | | ◯ | | | | | | |
| OU | OU-2.6 | └ `StubConfigService`の他のメソッドを呼ばない | | | | | | | ◯ | | ◯ | | ◯ | | | | | | | | | | | | | |
| OU | OU-2.7 | └ `InvokeService`を呼ばない | | | | | | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2.5 | └ サービスを呼ばない | | | | ◯ | | | | | | | | | ◯ | ◯ | ◯ | | | | | | | | | |
| OU | OU-3 | **[サービスへ渡す値]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 接続先 http://localhost:8080、basicAuth null、ヘッダは空、指定したDIR | ◯ | | | | | ◯ | ◯ | | ◯ | | ◯ | | | | | | | | | | | | | |
| OU | OU-3.2 | └ `--url`の値、`--basic-auth`の値、`--header`の後ろにAPIキーヘッダを追加した一覧、指定したDIR | | | | | ◯ | | | | | | | | | | | ◯ | ◯ | ◯ | | | | | | |
| OU | OU-4 | **[エラー出力]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ "Missing required parameter: 'DIR'" を出力 | | | | ◯ | | | | | | | | | ◯ | ◯ | ◯ | | | | | | | | | |
| OU | OU-4.2 | └ Usage（"Usage: cherry-testtool-cli"）を標準エラーへ出力 | | | | | | | | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-4.3 | └ "Unknown option: '--no-such-option'" を出力 | | | | | | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-5 | **[CliApplication#getExitCode()]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-5.1 | └ `run(...)`の終了コードを返す | | | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | |
| OU | OU-5.2 | └ 直近の`run(...)`の終了コードに更新される | | | | | | | | | | | | | | | | | | | | | | | | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表

`InvokeCommandTest`:

- C01: `testInvoke_NoFailure_ExitCodeZero` — 失敗件数0なら終了コード0。既定値（接続先・basicAuth null・空のヘッダ）とDIRをサービスへ渡す
- C02: `testInvoke_OneFailure_ExitCodeOne` — 成功1件・失敗1件なら終了コード1
- C03: `testInvoke_AllFailed_ExitCodeOne` — 3件すべて失敗でも終了コードは1
- C04: `testInvoke_NoDirectory_UsageErrorWithoutCallingService` — DIRを指定しないと、サービスを呼ばずにPicocliの使い方エラー（終了コード2）になる
- C05: `testInvoke_CommonOptionsAndApiKey_PassedToService` — 共通オプション（`--header`は2件）とAPIキーを合成したヘッダ、DIR 2件をサービスへ渡す
- C06: `testInvoke_NoBasicAuth_NullPassedToService` — `--basic-auth`を指定しないとbasicAuthにnullを渡す

`StubConfigCommandTest`:

- C07: `testRegister_NoFailure_CallsRegisterAll_ExitCodeZero` — `stubconfig register`は`registerAll`だけを呼び（`InvokeService`は呼ばない）、失敗件数0なら終了コード0
- C08: `testRegister_Failure_ExitCodeOne` — `stubconfig register`で失敗件数1以上なら終了コード1
- C09: `testClear_NoFailure_CallsClearAll_ExitCodeZero` — `stubconfig clear`は`clearAll`だけを呼び、失敗件数0なら終了コード0
- C10: `testClear_Failure_ExitCodeOne` — `stubconfig clear`ですべて失敗なら終了コード1
- C11: `testShow_NoFailure_CallsShowAll_ExitCodeZero` — `stubconfig show`は`showAll`だけを呼び、失敗件数0なら終了コード0
- C12: `testShow_Failure_ExitCodeOne` — `stubconfig show`で失敗件数1以上なら終了コード1
- C13: `testNoDirectory_UsageErrorWithoutCallingService`（引数`register`） — DIRなしでサービスを呼ばずに使い方エラー
- C14: `testNoDirectory_UsageErrorWithoutCallingService`（引数`clear`） — 同上
- C15: `testNoDirectory_UsageErrorWithoutCallingService`（引数`show`） — 同上
- C16: `testRegister_CommonOptionsAndApiKey_PassedToService` — `register`へ共通オプションとAPIキーを合成したヘッダ、DIR 2件を渡す
- C17: `testClear_CommonOptionsAndApiKey_PassedToService` — `clear`へ共通オプションとAPIキーを合成したヘッダを渡す
- C18: `testShow_CommonOptionsAndApiKey_PassedToService` — `show`へ共通オプションとAPIキーを合成したヘッダを渡す

`CliApplicationTest`:

- C19: `testRun_CommandSucceeded_ExitCodeZero` — `invoke`が成功すると`getExitCode()`は0
- C20: `testRun_CommandFailed_ExitCodeOne` — `stubconfig register`が失敗すると`getExitCode()`は1
- C21: `testRun_NoArguments_ExitCodeUsage` — 引数なしで実行すると、Usageを標準エラーへ出し`getExitCode()`は2
- C22: `testRun_UnknownOption_ExitCodeUsage` — 未知のオプションで`getExitCode()`は2
- C23: `testRun_ExitCodeReflectsLatestRun`（1回目） — 失敗の`invoke`で`getExitCode()`は1
- C24: `testRun_ExitCodeReflectsLatestRun`（2回目） — 続けて成功の`invoke`を実行すると、`getExitCode()`は0に更新される（C23 の状態を引き継ぐ）

## 3. 変換メモ・抜け漏れ/要確認事項

- **初回作成（2026-12-07、優先度「中」M1）**: 既存PCL・既存テストなし。テストクラス3件とテスト補助1件を新設し、C01〜C24 を作成しました。
- **Springコンテキストを起動しない理由**: `@SpringBootTest`で`CliApplication`を起動すると、`CommandLineRunner`として引数なしで実行されUsageが出るためです。代わりに`TestCommandFactory`でコマンドを生成します。picocli-spring-boot-starterによるSpring Beanとしての生成と、`@Value`による設定値の注入は検証していません。
- **列の分け方**: C13〜C15 は1つのパラメータ化テストを、サブコマンドごとに列を分けています。C23・C24 は前の状態を引き継ぐ1つのテストを、1回目・2回目に分けています。
- **終了コード2の出どころ**: C04・C13〜C15・C22 はPicocliの使い方エラー（`ParameterException`）で、Picocliが既定の`ExitCode.USAGE`を返します。C21 は`RootCommand#call()`が返す`ExitCode.USAGE`です（[RootCommand](RootCommand.md)の C07 と同じ分岐）。
- **エラー出力の宛先**: C04・C13〜C15 は`CommandLine#setErr`で差し替えた出力を確認しています。C21・C22 は`CliApplication`が内部で`CommandLine`を作るため、`System.err`を差し替えて確認し、`finally`で元に戻しています。
- **仕様由来で◯なしの行（テスト未作成）**: なし。
- **サービスの結果の作り方**: `BatchResult`はテスト内で成功・失敗の件数を指定して作っています（サービスはモック）。失敗件数の数え方そのものは[BatchResult](BatchResult.md)で扱います。
