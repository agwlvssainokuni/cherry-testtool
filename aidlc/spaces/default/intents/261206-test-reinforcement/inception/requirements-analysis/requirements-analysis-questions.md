# 要件分析の質問: テストコード補強

PCL（`docs/pcl/`）とコード知識ベース（`aidlc/spaces/default/codekb/cherry-testtool/code-quality-assessment.md`）で洗い出した補強候補をもとに、補強の範囲と進め方を決めるための質問です。

## Q1. [プロダクトオーナー] 補強するテストの範囲

PCLでは補強候補を優先度「高・中・低」に分けています。優先度「高」は7件です（lib の `StubConfigLoader`・`ReflectionResolver`・`TesttoolController`・`InvokerService`、webconsole の `GatewayRouteConfig`・`WebSecurityConfig`、cli の `StubConfigService`）。今回どこまで補強しますか？

A. 優先度「高」の7件のみ
B. 優先度「高」と「中」（cli のコマンドと終了コード、各サービスの異常系、`RequestHeaderBuilder` のコロンを含む値、`SpaFallbackResourceResolver` のHTTP経由確認、`ScriptProcessor`・`StubRepository` の異常系など）
C. 優先度「高・中・低」のすべて（`ApiKeyFilter` の空文字・長さ違い、`TesttoolAutoConfiguration` の登録条件なども含む）
X. Other (please specify)

[Answer]: A

## Q2. [プロダクトオーナー] 本体コードの挙動を変えるか

PCLで見つかった気になる挙動が3つあります。
- lib の `StubConfigLoader` は、ファイル名のインデックスが数値でないと（例: `name.bad.js`）例外になり、読み込み全体が止まる。cli は同じ場合に -1 として失敗扱いにし、処理を続ける。
- lib はメソッドが見つからないときの `"false"` や呼出し先の例外を HTTP 200 で返すため、cli はこれらを成功として数え、終了コードが0になる。
- オーバーロードの並び順は `ReflectionResolver` が保証しているが、テストで固定されていない。

テストを足すにあたり、本体の挙動をどう扱いますか？

A. 本体は変えない。今の挙動をそのままテストで固定し、気になる挙動は要確認事項として記録だけする
B. 明らかな不具合だけ直す（`StubConfigLoader` が数値でないインデックスで止まる件を、警告を出してそのファイルだけスキップするよう修正）。HTTP 200 の扱いは変えない
C. B に加えて、cli が lib の `"false"` 応答を失敗として数えるよう修正する（呼出し先の例外を 200 で返す扱いは、テストツールとしての意図的な仕様のため変えない）
X. Other (please specify)

[Answer]: A

## Q3. [開発者] webconsole `GatewayRouteConfig` のテスト方法

`GatewayRouteConfig`（`/testtool/**` を backend へ転送し、APIキーとセキュリティヘッダを付ける）には JUnit がありません。転送先で受け取ったヘッダを確認するには、テスト内でダミーの backend を立てる必要があります。

A. WireMock をテスト用依存として追加して使う
B. 依存を増やさず、JDK 標準の `com.sun.net.httpserver.HttpServer` でダミー backend を立てる
C. `GatewayRouteConfig` は e2e に任せ、今回の JUnit 補強の対象外にする
X. Other (please specify)

[Answer]: A

## Q4. [開発者] カバレッジ計測と CI

今はカバレッジ計測（JaCoCo など）がなく、補強の効果を数値で示せません。frontend の Vitest も CI で動いていません。今回どこまで手を入れますか？

A. テストの追加だけにする（計測・CI には手を入れない）
B. JaCoCo を導入してレポートを出す（閾値は設けない）
C. B に加えて、frontend の Vitest を CI で実行するようにする
X. Other (please specify)

[Answer]: A

## Q5. [開発者] PCL の更新

テストを追加すると、`docs/pcl/` の各PCLに列（`Cxx`）と◯が増えます。

A. 追加したテストを各PCLに反映する（列の追加と、変換メモの更新）
B. PCL は今回は更新しない
X. Other (please specify)

[Answer]: A
