# コード生成計画: テストコード補強

## Summary

- Builds: PCL優先度「高」7箇所のJUnit補強（本体コードは変更しない）と、PCLの更新
- Touches: lib・client/cli・client/webconsole の `src/test/`、`client/webconsole/build.gradle.kts`（WireMock のテスト用依存）、`docs/pcl/`
- Tests: JUnit 5 で約45件の追加・強化（新規テストクラス2件、既存テストクラス5件の拡張、新規テストクラス1件（`{bcrypt}` 認証用））

## 前提と方針

- **入力**: `aidlc/spaces/default/intents/261206-test-reinforcement/inception/requirements-analysis/requirements.md`（FR1〜FR8、NFR1〜NFR5、C1〜C4、A1〜A3）。express のため Units Generation と設計ステージはなく、要件とコード知識ベース（`aidlc/spaces/default/codekb/cherry-testtool/`）、各PCL（`docs/pcl/`）から作業範囲を決める。
- **本体コードは変更しない**（NFR2）。変更するのは各モジュールの `src/test/`、テスト用リソース、`client/webconsole/build.gradle.kts` の `testImplementation`、`docs/pcl/` のみ。
- **テストの書き方**: 既存テストの流儀（JUnit 5、`assertEquals` 中心、必要に応じて Hamcrest・Mockito）に合わせる。型は FQCN を直接書かず import する（C2）。常に通るテストは作らない（NFR5）。
- **今の挙動の固定**: 気になる挙動（`StubConfigLoader` の数値でないインデックスで例外、lib の失敗を HTTP 200 で返す等）は今の挙動をそのまま期待値にする（Q2: A、A2）。
- **影響範囲（ブラウンフィールド）**: 変更はテストコードと webconsole のテスト用依存に限られ、本体の利用者への影響はない（影響度: 低）。既存テストの書き直しは `InvokerServiceTest` の2件（FR2.4）と `TesttoolControllerTest#testPutStubConfig_register`（FR3.8、検証を強めるのみ）。
- **テスト方式（test-after）**: 本体の実装は既存のまま変えないため、各層の「実装」手順は該当なし（既存実装を対象とする）。各層ごとにテストを書いて実行する。

## 手順

### Step 1: 構成の確認（本体変更なし）

- [x] 対象モジュール（`:lib`、`:client:cli`、`:client:webconsole`）のテスト構成と、変更しないこと（各 `src/main`）を確認する。
  - 追跡: NFR2、C1

### Step 2: テストランナーの確認とベースライン実行

- [x] 既存のテストランナー（JUnit Platform、Gradle の `test` タスク）が動くことを確認し、補強前のベースラインを記録する。
  - コマンド: `./gradlew :lib:test :client:cli:test :client:webconsole:test`
  - 記録: テスト件数・成功・失敗・スキップ（`code-summary.md` に記載）。補強後の比較に使う。
  - 注意: `:client:webconsole:test` は `processResources` 経由で frontend の npm ビルドを伴う（既存の構成どおり）。
  - 追跡: NFR1、NFR4

### Step 3: lib `ReflectionResolver` のオーバーロード順序テスト（業務ロジック層）

- [x] `lib/src/test/java/cherry/testtool/reflect/ReflectionResolverTest.java` に追加する。
  - FR2.1: `resolveMethod(ToolTester.class, "toBeInvoked6")` の並びが `(int, int)` → `(long, long)` であること（各要素のパラメータ型を検証）。
  - FR2.2: `resolveMethod(ToolTester.class, "toBeStubbed1")` の並びが `(BigDecimal, BigDecimal)` → `(Integer, Integer)` であること。
  - FR2.3: 存在しないメソッド名で空リストが返ること。
- [x] `./gradlew :lib:test --tests 'cherry.testtool.reflect.ReflectionResolverTest'` を実行し、成功を確認する。

### Step 4: lib `InvokerService` の固定インデックス化と異常系テスト（業務ロジック層）

- [x] `lib/src/test/java/cherry/testtool/invoker/InvokerServiceTest.java` を変更する。
  - FR2.4: `testMethodIndex` と `testInvoke_NORMAL3_MultiMethod` の、戻り値型を見てインデックスを決める分岐を、Step 3 で保証した固定インデックス（0 = int 版、1 = long 版）に置き換える。入力と期待値は変えない。
  - FR4.1: 名前解決版で存在しないクラス名 → 例外情報YAMLの `type` が `java.lang.ClassNotFoundException`。
  - FR4.2: 名前解決版で `toBeInvoked3` に `[null, null]` を渡す → 呼出し先の `NullPointerException` が原因例外として例外情報YAMLに返る（`type` が `java.lang.NullPointerException`）。
  - FR4.3: 名前解決版で評価エラーとなるスクリプト（構文エラー）→ 例外を送出せず、例外情報YAMLが返る（`type` は実行時の値を確認して固定する。想定は `javax.script.ScriptException`）。
  - FR4.4: 名前解決版で `methodIndex` が候補数以上 → `type` が `java.lang.NoSuchMethodException`。
  - FR4.5: Method 直接版で呼出し先が例外 → `IllegalStateException` が送出され、原因が `InvocationTargetException` であること。
- [x] `./gradlew :lib:test --tests 'cherry.testtool.invoker.InvokerServiceTest'` を実行し、成功を確認する。

### Step 5: lib `StubConfigLoader` のテスト新設（データアクセス層）

- [x] `lib/src/test/java/cherry/testtool/stub/StubConfigLoaderTest.java` を新設する。
  - 構成: 既存の lib テストと同じ `@SpringBootTest(classes = {TesttoolAutoConfiguration.class, ToolTester.class, TraceAspect.class})` で `StubConfigLoader`・`StubRepository` を取得する。`@AfterEach` で全登録を解除する。
  - テスト用ファイル: `@TempDir` に「ディレクトリ名 = `cherry.testtool.ToolTester`」のスクリプトファイルをテストごとに作る（ケースごとに独立させるため）。
  - FR1.1: `toBeStubbed1.js` → インデックス0（`(BigDecimal, BigDecimal)`）に登録される。
  - FR1.2: `toBeStubbed1.1.js` → インデックス1（`(Integer, Integer)`）に登録される。
  - FR1.3: 登録された `StubConfig` の script がファイル内容（UTF-8、日本語を含む内容で確認）と一致し、engine が空文字。
  - FR1.4: 存在しないクラス名のディレクトリのファイルはスキップされ、`ToolTester` 側は登録される（例外なし）。
  - FR1.5: 存在しないメソッド名のファイルと、インデックス範囲外（`toBeStubbed1.9.js`）のファイルはスキップされ、他は登録される。
  - FR1.6: 拡張子が違うファイル（例: `toBeInvoked0.txt`）は無視され、サブディレクトリ内のファイルも登録される。
  - FR1.7: `toBeStubbed1.bad.js` → `NumberFormatException` が送出される（今の挙動の固定）。
- [x] `./gradlew :lib:test --tests 'cherry.testtool.stub.StubConfigLoaderTest'` を実行し、成功を確認する。

### Step 6: lib `TesttoolController` の応答本文・異常系テスト（API層）

- [x] `lib/src/test/java/cherry/testtool/web/TesttoolControllerTest.java` に追加・変更する（依存サービスは既存どおり `@MockitoBean`）。
  - FR3.1: `stubconfig/get` 登録済み → 本文が `[script, engine, 評価結果YAML]` の3要素（JSON 配列の各要素を検証）。
  - FR3.2: `stubconfig/get` 未登録 → 空文字3要素。
  - FR3.3: `stubconfig/get` クラス未検出（`ClassNotFoundException` を投げるモック）→ `["", "", 例外メッセージ]`。
  - FR3.4: `stubconfig/get` メソッド未検出（空リスト）→ 空文字3要素。
  - FR3.5: `stubconfig/get` 評価エラー（`ScriptException` を投げるモック）→ 3要素目が例外情報YAML（`type` を含む）。
  - FR3.6: `stubconfig/put` メソッド未検出 → 本文 `"false"`、`put`・`clear` が呼ばれない。
  - FR3.7: `stubconfig/put` クラス未検出 → 本文が例外メッセージ。
  - FR3.8: 既存の `testPutStubConfig_register` を、`ArgumentCaptor` で `StubConfig` の script・engine まで検証する形に強める。
  - FR3.9: `methodIndex=1` を指定した put/get で、2番目のメソッドが対象になる。
  - FR3.10: `stubconfig/list` の本文がシグネチャ一覧であり、className 指定時に他クラスのメソッドが除外される。
  - FR3.11: `resolve/method` の本文がシグネチャ一覧、クラス未検出で空配列。
  - FR3.12: `resolve/bean` クラス未検出で空配列。
- [x] `./gradlew :lib:test --tests 'cherry.testtool.web.TesttoolControllerTest'` を実行し、成功を確認する。

### Step 7: cli `StubConfigService` の送信内容テスト（API クライアント層）

- [x] `client/cli/src/test/java/cherry/testtool/cli/service/StubConfigServiceTest.java` を強める。
  - FR6.1: `registerAll` の put リクエストで、className = `cherry.testtool.demo.SampleService`、methodName = `toBeStubbed1`、methodIndex = `0`、script = ファイル内容、engine = 空文字であることを `MockRestServiceServer` の照合（クエリまたはフォームの各パラメータ）で検証する。
  - FR6.2: `clearAll` の put リクエストで script が空文字であることを検証する。
  - FR6.3: `showAll` の get リクエストで className・methodName・methodIndex を検証する。
  - 既存テスト名と検証内容のずれ（テスト名は「送信内容を確認」なのに未検証）を解消する。
- [x] `./gradlew :client:cli:test --tests 'cherry.testtool.cli.service.StubConfigServiceTest'` を実行し、成功を確認する。

### Step 8: webconsole のテスト用依存に WireMock を追加（ビルド設定）

- [x] `client/webconsole/build.gradle.kts` の `dependencies` に、WireMock を `testImplementation` として追加する。
  - アーティファクト: Jetty・Jackson など Spring Boot 4 の依存と衝突しにくい shaded 版の `org.wiremock:wiremock-standalone` を第一候補とする（C3、A1）。バージョンは Maven Central の最新安定版を確認して固定する。
  - 衝突や起動不良が出た場合は、原因と選んだ代替を `code-summary.md` に記録する。
  - 追跡: C3、A1、NFR4

### Step 9: webconsole `GatewayRouteConfig` のテスト新設（API層）

- [x] `client/webconsole/src/test/java/cherry/testtool/webconsole/GatewayRouteConfigTest.java` を新設する。
  - 構成: WireMock をランダムポートで起動し、`backend.uri` をその URL に向ける（`@DynamicPropertySource` 等）。認証ユーザーは未設定（認証なし）。
  - APIキーの有無で設定が変わるため、APIキーありの検証はネストクラスまたは別テストクラスに分ける。
  - FR5.1: `/testtool/**` のリクエストが backend に転送され、backend の応答（ステータスと本文）が返る。
  - FR5.2: `/testtool/**` 以外のパス（例: `/`）は backend に転送されない（WireMock の受信件数で確認）。
  - FR5.3: APIキー設定時、backend へのリクエストに `X-Cherry-Testtool-Api-Key` が設定値で付く。
  - FR5.4: APIキー未設定時、backend へのリクエストに `X-Cherry-Testtool-Api-Key` が付かない。
  - FR5.5: APIキー設定時、クライアントが同名ヘッダに別の値を送っても、backend には設定値が届く。
  - FR5.6: 応答にセキュリティヘッダ7種が付く。
  - FR5.7: backend の応答に重複した `Vary` 値があるとき、重複が取り除かれる。
- [x] `./gradlew :client:webconsole:test --tests 'cherry.testtool.webconsole.GatewayRouteConfigTest'` を実行し、成功を確認する。

### Step 10: webconsole `WebSecurityConfig` の認証テスト補強（設定・セキュリティ層）

- [x] `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigBcryptTest.java` を新設する。
  - FR7.1: `{bcrypt}` 付きハッシュ（テスト内の固定値。パスワードはテスト専用のダミー値）で設定し、正しいパスワードで 200、誤ったパスワードで 401。
- [x] `client/webconsole/src/test/java/cherry/testtool/webconsole/WebSecurityConfigAuthEnabledTest.java` に追加する（backend は WireMock に向ける）。
  - FR7.2: `/testtool/**` に認証ヘッダなし → 401。
  - FR7.3: `/testtool/**` に正しい認証情報 → 401 にならず、backend へ転送される。
- [x] `./gradlew :client:webconsole:test --tests 'cherry.testtool.webconsole.WebSecurityConfig*'` を実行し、成功を確認する。

### Step 11: 対象モジュールのテスト全体の実行

- [x] `./gradlew :lib:test :client:cli:test :client:webconsole:test` を実行し、Step 2 のベースラインと比べて既存テストを含めすべて成功していることを確認する（NFR1）。
- [x] 補強対象の各クラスで、正常系1件以上と異常系・境界2件以上がそろっていることを確認する（NFR3）。

### Step 12: PCL の更新（ドキュメント）

- [x] FR8.1: 追加・変更したテストを、各PCLに列（`Cxx`）として追加し、◯・対応表・変換メモを更新する。
  - `docs/pcl/lib/StubConfigLoader.md`（新設）、`docs/pcl/lib/ReflectionResolver.md`、`docs/pcl/lib/InvokerService.md`、`docs/pcl/lib/TesttoolController.md`
  - `docs/pcl/client/cli/StubConfigService.md`
  - `docs/pcl/client/webconsole/GatewayRouteConfig.md`、`docs/pcl/client/webconsole/WebSecurityConfig.md`
- [x] FR8.2: `docs/pcl/README.md`、`docs/pcl/lib/README.md`、`docs/pcl/client/cli/README.md`、`docs/pcl/client/webconsole/README.md` の列数・優先度の表を補強後の状態に更新する。
- [x] FR8.3: 本体を変えずにテストで固定した気になる挙動（`StubConfigLoader` の `NumberFormatException` など）を、PCLの要確認事項に記録として残す。

### Step 13: 成果の記録

- [x] `code-summary.md`（変更ファイル、判断、テスト件数、ベースラインとの比較、計画からの差分）と `traceability.json` を作成する（会話側で実施）。

## 要件と手順の対応

| 要件 | 手順 |
| :--- | :--- |
| FR1.1〜FR1.7 | Step 5 |
| FR2.1〜FR2.3 | Step 3 |
| FR2.4 | Step 4 |
| FR3.1〜FR3.12 | Step 6 |
| FR4.1〜FR4.5 | Step 4 |
| FR5.1〜FR5.7 | Step 8、Step 9 |
| FR6.1〜FR6.3 | Step 7 |
| FR7.1〜FR7.3 | Step 10 |
| FR8.1〜FR8.3 | Step 12 |
| NFR1 | Step 2、Step 11 |
| NFR2 | Step 1、全手順 |
| NFR3 | Step 11 |
| NFR4 | Step 8、Step 9 |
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
