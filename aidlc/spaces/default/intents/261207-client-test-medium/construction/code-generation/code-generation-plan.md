# コード生成計画: client/cli・client/webconsole の優先度「中」のテスト補強

## Summary

- Builds: client/cli・client/webconsole の優先度「中」6件と未確定6件のJUnit補強（本体コードは変更しない）と、PCLの更新
- Touches: `client/cli/src/test/`、`client/webconsole/src/test/`（テスト用リソースを含む）、`docs/pcl/`
- Tests: JUnit 5 で約55件の追加（新規テストクラス約7件、既存テストクラス約8件の拡張）

## 前提と方針

- **入力**: `aidlc/spaces/default/intents/261207-client-test-medium/inception/requirements-analysis/requirements.md`（FR1〜FR13、NFR1〜NFR5、C1〜C4、A1〜A3）。express のため設計ステージはなく、要件とコード知識ベース（`aidlc/spaces/default/codekb/cherry-testtool/`、特に `code-quality-assessment.md` の3章）、各PCL（`docs/pcl/client/`）から作業範囲を決める。
- **本体コードは変更しない**（NFR2）。変更するのは `client/cli/src/test/`、`client/webconsole/src/test/`、テスト用リソース、`docs/pcl/` のみ。テスト用依存は既存のもの（JUnit 5、Mockito、Hamcrest、Spring Boot Test、WireMock 3.13.2）で足りる想定で、追加しない。
- **テストの書き方**: 既存テストの流儀に合わせる。型は FQCN を直接書かず import する（C2）。常に通るテストは作らない（NFR5）。
- **今の挙動の固定**（Q2: A、Q5: A、A1）: lib の HTTP 200 の失敗を cli が成功と数える挙動（FR3.9、FR4.5）、`ScriptFileScanner` の深い階層の className（FR7.5）、backend 停止時の応答（FR11.2）は、今の挙動を期待値にする。
- **cli のコマンド層**（C3）: `@SpringBootTest` で `CliApplication` を起動しない。サービス（`InvokeService`・`StubConfigService`）を Mockito でモックし、各コマンドのコンストラクタに渡すカスタムの `CommandLine.IFactory` を使って、`new CommandLine(new RootCommand(), factory)` で実行する。
- **影響範囲（ブラウンフィールド）**: 変更はテストコードとテスト用リソースに限られ、本体の利用者への影響はない（影響度: 低）。既存テストは拡張のみで、既存の検証は緩めない。
- **テスト方式（test-after）**: 本体の実装は既存のまま変えないため、各層の「実装」手順は該当なし（既存実装を対象とする）。各層ごとにテストを書いて実行する。

## 手順

### Step 1: 構成の確認（本体変更なし）

- [x] 対象モジュール（`:client:cli`、`:client:webconsole`）のテスト構成と、変更しないこと（各 `src/main`）を確認する。
  - 追跡: NFR2、C1

### Step 2: テストランナーの確認とベースライン実行

- [x] 既存のテストランナーが動くことを確認し、補強前のベースラインを記録する。
  - コマンド: `./gradlew :client:cli:test :client:webconsole:test --rerun`
  - 記録: テスト件数・成功・失敗・スキップ（`code-summary.md` に記載）。
  - 追跡: NFR1、NFR4

### Step 3: cli のモデル・ユーティリティ層のテスト（データモデル層）

- [x] `client/cli/src/test/java/cherry/testtool/cli/service/BatchResultTest.java` を新設する（FR9.1〜FR9.3）。
- [x] `client/cli/src/test/java/cherry/testtool/cli/client/RequestHeaderBuilderTest.java` に追加する（FR5.1〜FR5.4）。
- [x] `client/cli/src/test/java/cherry/testtool/cli/scan/ScriptFileScannerTest.java` に追加する（FR7.1〜FR7.5）。ディレクトリ構成が必要なケースは `@TempDir` で作る。
- [x] `./gradlew :client:cli:test --tests 'cherry.testtool.cli.service.BatchResultTest' --tests 'cherry.testtool.cli.client.RequestHeaderBuilderTest' --tests 'cherry.testtool.cli.scan.ScriptFileScannerTest'` を実行し、成功を確認する。

### Step 4: cli `InvokeService` の異常系テスト（業務ロジック層）

- [x] `client/cli/src/test/java/cherry/testtool/cli/service/InvokeServiceTest.java` に追加する（FR3.1〜FR3.9）。
  - 構成: 既存の `MockRestServiceServer` 方式を使う。送信パラメータは `StubConfigServiceTest` と同じく、クエリ値を URL デコードして照合する。
  - テスト用リソース: 複数ディレクトリ、methodIndex 不正（`name.bad.js`）のファイルが必要なケースは、`client/cli/src/test/resources/invokeservice/` の下に新しいディレクトリを追加するか、`@TempDir` で作る（既存テストが使うディレクトリの内容は変えない）。
  - 標準出力の検証（FR3.8）は `System.setOut` を差し替え、`finally` で元に戻す（既存の `StubConfigServiceTest` と同じ）。
- [x] `./gradlew :client:cli:test --tests 'cherry.testtool.cli.service.InvokeServiceTest'` を実行し、成功を確認する。

### Step 5: cli `StubConfigService` の残りのテスト（業務ロジック層）

- [x] `client/cli/src/test/java/cherry/testtool/cli/service/StubConfigServiceTest.java` に追加する（FR4.1〜FR4.5）。テスト用リソースは Step 4 と同じ方針。
- [x] `./gradlew :client:cli:test --tests 'cherry.testtool.cli.service.StubConfigServiceTest'` を実行し、成功を確認する。

### Step 6: cli のコマンド層と `CliApplication` のテスト（API層: CLIの入口）

- [x] `client/cli/src/test/java/cherry/testtool/cli/command/RootCommandTest.java` に追加する。
  - FR2.1: サブコマンド未指定・`stubconfig` 単独で、Usage が標準エラーに出て終了コード 2。
  - FR2.2: `--url` 省略時に接続先が `http://localhost:8080`。
  - FR2.3: 共通オプションをサブコマンドの後ろに指定しても、サービスに渡る値に反映される。
  - FR8.1・FR8.2: APIキーが空白のみ、APIキーヘッダ名の変更。
- [x] `client/cli/src/test/java/cherry/testtool/cli/command/InvokeCommandTest.java` を新設する（FR1.1、FR1.2、FR1.4、FR1.5）。
- [x] `client/cli/src/test/java/cherry/testtool/cli/command/StubConfigCommandTest.java` を新設する（`register`・`clear`・`show` について FR1.3、FR1.4、FR1.5）。
- [x] `client/cli/src/test/java/cherry/testtool/cli/CliApplicationTest.java` を新設する（FR1.6）。`CliApplication` のコンストラクタに `RootCommand` とカスタムの `IFactory` を渡し、`run(...)` 後の `getExitCode()` を検証する（Spring コンテキストは起動しない）。
- [x] `./gradlew :client:cli:test --tests 'cherry.testtool.cli.command.*' --tests 'cherry.testtool.cli.CliApplicationTest'` を実行し、成功を確認する。

### Step 7: webconsole `WebAuthProperties` のテスト（データモデル層）

- [x] `client/webconsole/src/test/java/cherry/testtool/webconsole/WebAuthPropertiesTest.java` を新設する（FR12.1、FR12.2）。
- [x] `./gradlew :client:webconsole:test --tests 'cherry.testtool.webconsole.WebAuthPropertiesTest'` を実行し、成功を確認する。

### Step 8: webconsole SPA 配信の HTTP 経由テスト（API層）

- [x] `client/webconsole/src/test/java/cherry/testtool/webconsole/SpaFallbackResourceResolverTest.java` に、読めないリソースのフォールバックを追加する（FR6.3）。
- [x] `client/webconsole/src/test/java/cherry/testtool/webconsole/SpaFallbackHttpTest.java` を新設する（`@SpringBootTest` + `@AutoConfigureMockMvc`、認証ユーザー未設定）。
  - FR6.1: SPA のルート（例: `/stubconfig`）で `src/test/resources/static/index.html` の内容が返る。
  - FR6.2: 存在する静的リソースが返る（必要ならテスト用の静的リソースを `src/test/resources/static/` に追加する）。
  - FR6.4: `/../application.yml`、`/%2e%2e/application.yml` などで `application.yml` の内容が返らない（ステータスと本文で確認。今の挙動を固定）。
  - FR6.5: `/testtool/**` は SPA のフォールバックにならない（backend は WireMock で立て、index.html が返らないことを確認）。
- [x] `./gradlew :client:webconsole:test --tests 'cherry.testtool.webconsole.SpaFallback*'` を実行し、成功を確認する。

### Step 9: webconsole `WebSecurityConfig` の残りのテスト（設定・セキュリティ層）

- [x] `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigAuthEnabledTest.java` に追加する（FR10.1〜FR10.4）。
- [x] `./gradlew :client:webconsole:test --tests 'cherry.testtool.webconsole.WebSecurityConfigAuthEnabledTest'` を実行し、成功を確認する。

### Step 10: webconsole `GatewayRouteConfig` の残りのテスト（API層）

- [x] `client/webconsole/src/test/java/cherry/testtool/webconsole/GatewayRouteConfigTest.java` に追加する。
  - FR11.1: APIキーヘッダ名を変更した設定（ネストクラスまたは別クラス）で、その名前のヘッダで設定値が届き、既定名のヘッダは付かない。
  - FR11.2: backend が停止している状態（接続先を使われていないポートに向ける）で、今の応答を確かめて期待値にする（5xx 系であることも確認）。接続待ちで長時間止まらないことも確認する。
- [x] `./gradlew :client:webconsole:test --tests 'cherry.testtool.webconsole.GatewayRouteConfigTest'` を実行し、成功を確認する。

### Step 11: 対象モジュールのテスト全体の実行

- [x] `./gradlew :client:cli:test :client:webconsole:test --rerun` を実行し、Step 2 のベースラインと比べて既存テストを含めすべて成功していることを確認する（NFR1）。
- [x] 補強対象の各クラスで、正常系1件以上と異常系・境界2件以上がそろっていることを確認する（NFR3）。

### Step 12: PCL の更新（ドキュメント）

- [x] FR13.1: 追加・変更したテストを各PCLに反映する。
  - 既存: `docs/pcl/client/cli/{RequestHeaderBuilder,RootCommand,ScriptFileScanner,InvokeService,StubConfigService}.md`、`docs/pcl/client/webconsole/{SpaFallbackResourceResolver,WebSecurityConfig,GatewayRouteConfig}.md`
  - 新設: `docs/pcl/client/cli/CliCommands.md`（`InvokeCommand`・`StubConfig*Command`・`CliApplication`）、`docs/pcl/client/cli/BatchResult.md`、`docs/pcl/client/webconsole/WebAuthProperties.md`
- [x] FR13.2: `docs/pcl/README.md`、`docs/pcl/client/cli/README.md`、`docs/pcl/client/webconsole/README.md` を補強後の状態に更新する。
- [x] FR13.3: 本体を変えずにテストで固定した挙動（FR3.9、FR4.5、FR7.5、FR11.2 など）を、PCLの要確認事項に記録する。

### Step 13: 成果の記録

- [x] `code-summary.md` と `traceability.json` を作成する（会話側で実施）。

## 要件と手順の対応

| 要件 | 手順 |
| :--- | :--- |
| FR1.1〜FR1.6 | Step 6 |
| FR2.1〜FR2.3 | Step 6 |
| FR3.1〜FR3.9 | Step 4 |
| FR4.1〜FR4.5 | Step 5 |
| FR5.1〜FR5.4 | Step 3 |
| FR6.1〜FR6.5 | Step 8 |
| FR7.1〜FR7.5 | Step 3 |
| FR8.1、FR8.2 | Step 6 |
| FR9.1〜FR9.3 | Step 3 |
| FR10.1〜FR10.4 | Step 9 |
| FR11.1、FR11.2 | Step 10 |
| FR12.1、FR12.2 | Step 7 |
| FR13.1〜FR13.3 | Step 12 |
| NFR1 | Step 2、Step 11 |
| NFR2 | Step 1、全手順 |
| NFR3 | Step 11 |
| NFR4 | Step 8、Step 10 |
| NFR5 | 全テスト手順 |

## Testing Contract

```json
{
  "version": 1,
  "methodology": "test-after",
  "source": "org",
  "ordering": "implement each applicable testable layer, then write and run that layer's tests.",
  "scope": "express",
  "test_strategy": "minimal",
  "project_type": "brownfield",
  "applicable_notes": [
    {
      "layer": "org",
      "text": "We treat tests as a first-class deliverable in every Bolt. The specific\nmethodology (TDD, BDD, ATDD, or classic test-after) is affirmed at\npractices-discovery and recorded in `team.md` under this heading with explicit\n`Methodology` and `Ordering` fields; Code Generation resolves those fields\nindependently from coverage, tooling, and scope notes.\n\nWhen no posture has been affirmed, our default per scope is:\n- **Methodology**: test-after\n- **Ordering**: implement each applicable testable layer, then write and run\n  that layer's tests.\n- `mvp`, `enterprise`, `feature`, `infra`, `classic` add an 80% line-coverage\n  floor and CI execution before merge.\n- `bugfix`, `security-patch` add a targeted regression for the specific\n  bug/vulnerability and require the existing suite to remain green.\n- `express` uses the Minimal strategy: requirement-driven unit tests (one per\n  requirement, with a happy-path floor per component); existing tests remain\n  green.\n- `poc`, `refactor`, `workshop` add no extra new-test floor and require the\n  existing suite to remain green.\n\nThe active `Test Strategy` still applies in every scope and determines test\nvolume/types. Scope floors are additive; they never reduce or replace the\nselected strategy.\n\nBuild and Test verifies defined coverage floors and affirmed quality targets;\nthey may not be weakened to make a step pass.\n\nAffirm a stricter posture in `team.md` if the team commits to one."
    }
  ],
  "obligations": {
    "strategy": "minimal",
    "strategy_volume": [
      "One verifiable test per requirement at the narrowest effective level.",
      "At least one happy-path unit test per component.",
      "Unit tests are the default; a bugfix/security scope floor may require an integration or E2E regression when that is the narrowest level that reproduces the defect."
    ],
    "scope_floor": [
      "Keep the existing test suite green.",
      "This scope adds no extra new-test floor beyond the selected test strategy."
    ],
    "combination_rule": "Apply every selected-strategy obligation and every scope-floor obligation; neither replaces the other, and a targeted scope regression may add the narrowest necessary test type beyond the strategy default."
  },
  "plan_profile": {
    "methodology": "test-after",
    "runner_step": "Verify the existing test runner/configuration and record the exact unit-scoped command.",
    "runner_ready_before_first_test": true,
    "testable_layers": [
      "Data model / database behavior",
      "Repository / data access",
      "Business logic",
      "API / endpoint",
      "Frontend behavior"
    ],
    "steps": [
      "Project structure and production configuration skeleton.",
      "Verify the existing test runner/configuration and record the exact unit-scoped command.",
      "Data model / database behavior - implement.",
      "Data model / database behavior - write and run its tests after implementation.",
      "Repository / data access - implement.",
      "Repository / data access - write and run its tests after implementation.",
      "Business logic - implement.",
      "Business logic - write and run its tests after implementation.",
      "API / endpoint - implement.",
      "API / endpoint - write and run its tests after implementation.",
      "Frontend behavior - implement.",
      "Frontend behavior - write and run its tests after implementation.",
      "Environment/build configuration.",
      "Documentation and traceability."
    ]
  },
  "input_sha256": "sha256:a6135fe2a4f63380a4f4185988712de9160223297840d34fd18047f0bcb34764",
  "contract_sha256": "sha256:a151e53721d296bcd64c2d073d96659c99bf8079f5108fe944fc8cc6847eb8d7"
}
```
