# ビルドとテストのまとめ

## 全体の状況

- ビルド: 成功（`./gradlew clean build`）
- テスト: 105件すべて成功（`:demo` 3、`:lib` 60、`:client:cli` 21、`:client:webconsole` 21）
- 前提: JDK 25、Node.js/npm、submodule の初期化（詳細は `build-instructions.md`）

## テストの種類

| 種類 | 内容 |
| :--- | :--- |
| 単体テスト（JUnit 5） | `ReflectionResolverTest`、`InvokerServiceTest`、`StubConfigLoaderTest`（`@SpringBootTest` で実 Bean を使用） |
| Web 層スライステスト | `TesttoolControllerTest`（`@WebMvcTest` + `@MockitoBean`） |
| HTTP クライアントのテスト | `StubConfigServiceTest`（`MockRestServiceServer`） |
| 結合寄りのテスト（Spring コンテキスト + ダミー backend） | `GatewayRouteConfigTest`、`WebSecurityConfigAuthEnabledTest`（WireMock）、`WebSecurityConfigBcryptTest` |

テスト戦略は Minimal のため、結合・性能・セキュリティの追加の手順書は作っていない（`integration-test-instructions.md` 等は対象外）。

## カバレッジの見込み

- カバレッジ計測は今回導入しない（制約 C4）。行カバレッジの目標値はない。
- 要件単位では、FR1〜FR8 のすべてのサブ要件に対応するテストまたは文書がある（`cross-unit-traceability.md`）。

## Target Verification Matrix

| Target ID | Source | Expected | Actual | Evidence | Owning Stage | Verdict |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-STRATEGY-1 | `code-generation-plan.md` Testing Contract `obligations.strategy_volume[0]` | 要件ごとに検証テストが1件以上 | FR1.1〜FR7.3 の41件すべてに対応テストあり | `cross-unit-traceability.md` | build-and-test | Met |
| TC-STRATEGY-2 | 同 `strategy_volume[1]` | 補強対象の各コンポーネントに正常系テストが1件以上 | 補強対象8テストクラスすべてに正常系あり | `code-generation/code-summary.md`「テスト件数」 | build-and-test | Met |
| TC-SCOPE-1 | 同 `scope_floor[0]` | 既存のテストがすべて成功し続ける | 105件中105件成功 | `test-results.md`（`./gradlew clean build`） | build-and-test | Met |
| NFR1 | `requirements.md` NFR1 | `./gradlew build` が成功し全テストが通る | 成功、105件すべて成功 | `test-results.md` | build-and-test | Met |
| NFR2 | `requirements.md` NFR2 | `src/main` を変更しない | 差分なし | `git diff 576d098..HEAD -- '*/src/main/*'` | build-and-test | Met |
| NFR3 | `requirements.md` NFR3 | 補強対象の各クラスで正常系1件以上・異常系/境界2件以上 | すべて満たす | `code-generation/code-summary.md`、各PCL | build-and-test | Met |
| NFR4 | `requirements.md` NFR4 | 外部プロセス・固定ポートに依存せず手作業なしで実行できる | WireMock はテスト内でランダムポート起動。`./gradlew clean build` のみで成功 | `GatewayRouteConfigTest.java`、`test-results.md` | build-and-test | Met |
| NFR5 | `requirements.md` NFR5 | 常に通るテストを作らない | 追加テストはすべて対象の戻り値・応答・送信内容・例外を検証している | `code-generation/code-summary.md` の一覧 | build-and-test | Met |

NFR・NFR Design のステージはこの作業の計画にないため、ほかの測定可能な目標はない。Testing Contract に CI の義務はない。

## 準備状況

| 観点 | 判定 |
| :--- | :--- |
| ビルド | 準備完了（`./gradlew clean build` 成功） |
| テスト | 準備完了（全105件成功、要件をすべて網羅） |
| デプロイ | 該当なし（テストコードと PCL のみの変更で、配布物の挙動は変わらない） |

## 既知の制約・残課題

- カバレッジ計測がないため、補強の効果は件数と要件の対応でのみ示している。
- 本体の挙動に関する要確認事項は記録のみ（`docs/pcl/README.md`「モジュールをまたぐ要確認事項」）:
  - lib が失敗を HTTP 200 で返し、cli が成功として数える
  - `StubConfigLoader` が数値でないインデックスで `NumberFormatException` を送出する
  - 名前解決版 `invoke` の例外情報で `type` が `InvocationTargetException` になる
  - backend で h2c を有効にしたときの転送
- 優先度「中・低」の補強は対象外（各PCLの変換メモに記録）。
