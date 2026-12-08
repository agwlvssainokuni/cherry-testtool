# 要件の網羅確認（Cross-Unit Final Coverage Gate）

## 判定: 合格

`aidlc engine sensor-traceability --stage build-and-test` の出力をもとに作成。Units のない作業（express）のため、所有は Code Generation のステージ単位。

出力上は `NFR1` が「未網羅」と表示される。これは Code Generation で「`./gradlew build` 全体の確認は Build and Test で行う」として `Deferred` にしたためで、本ステージで `./gradlew clean build` を実行し成功（196件すべて成功）を確認した（`test-results.md`）。したがって未網羅の要件はない。

## 要件ごとの対応

| 要件 | 状態 | 所有 | 対象ファイル |
| :--- | :--- | :--- | :--- |
| FR1.1、FR1.2、FR1.4 | 網羅 | code-generation | `client/cli/src/test/java/cherry/testtool/cli/command/InvokeCommandTest.java` |
| FR1.3、FR1.5 | 網羅 | code-generation | `client/cli/src/test/java/cherry/testtool/cli/command/StubConfigCommandTest.java`（FR1.4・FR1.5 は `InvokeCommandTest` でも確認） |
| FR1.6 | 網羅 | code-generation | `client/cli/src/test/java/cherry/testtool/cli/CliApplicationTest.java` |
| FR2.1〜FR2.3、FR8.1、FR8.2 | 網羅 | code-generation | `client/cli/src/test/java/cherry/testtool/cli/command/RootCommandTest.java` |
| FR3.1〜FR3.9 | 網羅 | code-generation | `client/cli/src/test/java/cherry/testtool/cli/service/InvokeServiceTest.java` |
| FR4.1〜FR4.5 | 網羅 | code-generation | `client/cli/src/test/java/cherry/testtool/cli/service/StubConfigServiceTest.java` |
| FR5.1〜FR5.4 | 網羅 | code-generation | `client/cli/src/test/java/cherry/testtool/cli/client/RequestHeaderBuilderTest.java` |
| FR6.1、FR6.2、FR6.4、FR6.5 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/SpaFallbackHttpTest.java` |
| FR6.3 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/SpaFallbackResourceResolverTest.java` |
| FR7.1〜FR7.5 | 網羅 | code-generation | `client/cli/src/test/java/cherry/testtool/cli/scan/ScriptFileScannerTest.java` |
| FR9.1〜FR9.3 | 網羅 | code-generation | `client/cli/src/test/java/cherry/testtool/cli/service/BatchResultTest.java` |
| FR10.1〜FR10.4 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigAuthEnabledTest.java` |
| FR11.1 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/GatewayRouteConfigTest.java` |
| FR11.2 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/GatewayRouteConfigBackendDownTest.java`（`GatewayRouteConfigTest` でも確認） |
| FR12.1、FR12.2 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/WebAuthPropertiesTest.java` |
| FR13.1〜FR13.3 | 網羅 | code-generation | `docs/pcl/client/cli/CliCommands.md`、`docs/pcl/README.md`、各PCL |
| NFR1 | 網羅（本ステージで確認） | build-and-test | `./gradlew clean build`（`test-results.md`） |
| NFR2 | N/A（変更しないことの制約。差分なしを確認） | code-generation / build-and-test | `git diff 7bae0e2..HEAD -- '*/src/main/*' '*build.gradle.kts'` |
| NFR3 | N/A（横断要件） | code-generation | `code-generation/code-summary.md` |
| NFR4 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/GatewayRouteConfigBackendDownTest.java` |
| NFR5 | N/A（横断要件） | code-generation | `code-generation/code-summary.md` |

## 未網羅の要件

なし。
