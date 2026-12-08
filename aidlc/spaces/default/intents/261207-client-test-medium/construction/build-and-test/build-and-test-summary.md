# ビルドとテストのまとめ

## 全体の状況

- ビルド: 成功（`./gradlew clean build`）
- テスト: 196件すべて成功（`:demo` 3、`:lib` 60、`:client:cli` 81、`:client:webconsole` 52）
- 前提: JDK 25、Node.js/npm、submodule の初期化（`build-instructions.md`）

## テストの種類

| 種類 | 内容 |
| :--- | :--- |
| 単体テスト（JUnit 5） | `BatchResultTest`、`RequestHeaderBuilderTest`、`ScriptFileScannerTest`、`WebAuthPropertiesTest`、`SpaFallbackResourceResolverTest` |
| CLI の入口のテスト（Picocli + Mockito、Spring 非起動） | `RootCommandTest`、`InvokeCommandTest`、`StubConfigCommandTest`、`CliApplicationTest` |
| HTTP クライアントのテスト | `InvokeServiceTest`、`StubConfigServiceTest`（`MockRestServiceServer`） |
| Spring コンテキスト + MockMvc + WireMock | `SpaFallbackHttpTest`、`WebSecurityConfigAuthEnabledTest`、`GatewayRouteConfigTest` |
| 組込みサーバ（ランダムポート） | `GatewayRouteConfigBackendDownTest` |

テスト戦略は Minimal のため、結合・性能・セキュリティの追加の手順書は作っていない。

## カバレッジの見込み

カバレッジ計測は導入しない（制約 C4）。要件単位では FR1〜FR13 のすべてのサブ要件に対応するテストまたは文書がある（`cross-unit-traceability.md`）。

## Target Verification Matrix

| Target ID | Source | Expected | Actual | Evidence | Owning Stage | Verdict |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-STRATEGY-1 | `code-generation-plan.md` Testing Contract `strategy_volume[0]` | 要件ごとに検証テストが1件以上 | FR1.1〜FR12.2 の50件すべてに対応テストあり | `cross-unit-traceability.md` | build-and-test | Met |
| TC-STRATEGY-2 | 同 `strategy_volume[1]` | 補強対象の各コンポーネントに正常系テストが1件以上 | 補強対象のすべてのテストクラスに正常系あり | `code-generation/code-summary.md` | build-and-test | Met |
| TC-SCOPE-1 | 同 `scope_floor[0]` | 既存のテストがすべて成功し続ける | 196件中196件成功 | `test-results.md` | build-and-test | Met |
| NFR1 | `requirements.md` NFR1 | `./gradlew build` が成功し全テストが通る | 成功、196件すべて成功 | `test-results.md` | build-and-test | Met |
| NFR2 | `requirements.md` NFR2 | `src/main`・ビルド設定を変更しない | 差分なし | `git diff 7bae0e2..HEAD -- '*/src/main/*' '*build.gradle.kts'` | build-and-test | Met |
| NFR3 | `requirements.md` NFR3 | 補強対象の各クラスで正常系1件以上・異常系/境界2件以上 | すべて満たす | `code-generation/code-summary.md`、各PCL | build-and-test | Met |
| NFR4 | `requirements.md` NFR4 | 外部プロセス・固定ポートに依存しない | WireMock はランダムポート、backend 停止は空きポート | `test-results.md` | build-and-test | Met |
| NFR5 | `requirements.md` NFR5 | 常に通るテストを作らない | 追加テストはすべて具体的な結果を検証 | `code-generation/code-summary.md` | build-and-test | Met |

NFR・NFR Design のステージはこの作業の計画にないため、ほかの測定可能な目標はない。Testing Contract に CI の義務はない。

## 準備状況

| 観点 | 判定 |
| :--- | :--- |
| ビルド | 準備完了 |
| テスト | 準備完了（全196件成功、要件をすべて網羅） |
| デプロイ | 該当なし（テストコードとPCLのみの変更） |

## 既知の制約・残課題

- カバレッジ計測がないため、補強の効果は件数と要件の対応でのみ示している。
- `GatewayRouteConfigBackendDownTest` は空きポートを取って閉じる方式のため、ごくまれに他プロセスと競合しうる。
- 要確認事項（PCLに記録）: 上位ディレクトリ参照の防御が手前の層（Spring Security の既定のファイアウォールと推定）に依存している点、backend 停止時に 500 が返りセキュリティヘッダが付かない点、lib の HTTP 200 の失敗を cli が成功と数える点、`ScriptFileScanner` の深い階層の className。
