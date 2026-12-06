# 要件の網羅確認（Cross-Unit Final Coverage Gate）

## 判定: 合格

`aidlc engine sensor-traceability --stage build-and-test` の出力をもとに作成。Units のない作業（express）のため、所有は Code Generation のステージ単位。

出力上は `NFR1` が「未網羅」と表示されている。これは Code Generation で「`./gradlew build` 全体の確認は Build and Test で行う」として `Deferred` にしたためで、本ステージで `./gradlew clean build` を実行し、成功（105件すべて成功）を確認した（`test-results.md`）。したがって未網羅の要件はない。

## 要件ごとの対応

| 要件 | 状態 | 所有 | 対象ファイル |
| :--- | :--- | :--- | :--- |
| FR1.1〜FR1.7 | 網羅 | code-generation | `lib/src/test/java/cherry/testtool/stub/StubConfigLoaderTest.java` |
| FR2.1〜FR2.3 | 網羅 | code-generation | `lib/src/test/java/cherry/testtool/reflect/ReflectionResolverTest.java` |
| FR2.4 | 網羅 | code-generation | `lib/src/test/java/cherry/testtool/invoker/InvokerServiceTest.java` |
| FR3.1〜FR3.12 | 網羅 | code-generation | `lib/src/test/java/cherry/testtool/web/TesttoolControllerTest.java` |
| FR4.1〜FR4.5 | 網羅 | code-generation | `lib/src/test/java/cherry/testtool/invoker/InvokerServiceTest.java` |
| FR5.1〜FR5.7 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/GatewayRouteConfigTest.java` |
| FR6.1〜FR6.3 | 網羅 | code-generation | `client/cli/src/test/java/cherry/testtool/cli/service/StubConfigServiceTest.java` |
| FR7.1 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigBcryptTest.java` |
| FR7.2、FR7.3 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigAuthEnabledTest.java` |
| FR8.1 | 網羅 | code-generation | `docs/pcl/lib/StubConfigLoader.md` ほか各PCL |
| FR8.2、FR8.3 | 網羅 | code-generation | `docs/pcl/README.md` ほか各モジュールの README |
| NFR1 | 網羅（本ステージで確認） | build-and-test | `./gradlew clean build`（`test-results.md`） |
| NFR2 | N/A（変更しないことの制約。差分なしを確認） | code-generation / build-and-test | `git diff 576d098..HEAD -- '*/src/main/*'` |
| NFR3 | N/A（横断要件。各テストクラスの構成で確認） | code-generation | `code-generation/code-summary.md` |
| NFR4 | 網羅 | code-generation | `client/webconsole/src/test/java/cherry/testtool/webconsole/GatewayRouteConfigTest.java` |
| NFR5 | N/A（横断要件。各テストの検証内容で確認） | code-generation | `code-generation/code-summary.md` |

## 未網羅の要件

なし。
