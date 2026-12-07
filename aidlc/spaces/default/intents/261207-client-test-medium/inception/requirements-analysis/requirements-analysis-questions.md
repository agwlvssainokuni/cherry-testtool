# 要件分析の質問: client/cli・client/webconsole の優先度「中」のテスト補強

コード知識ベース（`aidlc/spaces/default/codekb/cherry-testtool/code-quality-assessment.md` の3章）で整理した補強候補をもとに、範囲と進め方を決めるための質問です。

## Q1. [プロダクトオーナー] 補強の範囲

「中」として示していた6件は次のとおりです。
- M1: cli のコマンド層と `CliApplication`（失敗0件なら終了コード0、1件以上なら1、DIR引数は必須）
- M2: cli `RootCommand`・`StubConfigCommand`（サブコマンド未指定で Usage、`--url` の既定値、共通オプションの引き継ぎ）
- M3: cli `InvokeService` の異常系（送信パラメータとヘッダ、methodIndex 不正、接続エラー、ディレクトリなし、複数ディレクトリ）
- M4: cli `StubConfigService` の残り（methodIndex 不正、複数ファイル、4xx・接続エラー後の続行、show の空行）
- M5: cli `RequestHeaderBuilder`（値にコロンを含むヘッダ、同名ヘッダ、basicAuth が空文字）
- M6: webconsole `SpaFallbackResourceResolver`（HTTP 経由で index.html へフォールバック、`/testtool/**` が対象外）

ほかに、「中」か「低」か文書上は決まっていない6件があります。
- cli: `ScriptFileScanner` の付け漏れ、`RootCommand` のAPIキー（空白のみ・ヘッダ名変更）、`BatchResult` の境界
- webconsole: `WebSecurityConfig` の残り（存在しないユーザー、`WWW-Authenticate`、STATELESS）、`GatewayRouteConfig` の残り（ヘッダ名変更、backend 停止時）、`WebAuthProperties` の null 処理

どこまで補強しますか？

A. M1〜M6 の6件のみ
B. M1〜M6 に加え、未確定の6件もすべて
C. M1〜M6 に加え、未確定のうち期待値がはっきりしているもの（`ScriptFileScanner`、`RootCommand` のAPIキー、`BatchResult`、`WebSecurityConfig` の残り、`WebAuthProperties`。`GatewayRouteConfig` の backend 停止時は除く）
X. Other (please specify)

[Answer]: B

## Q2. [プロダクトオーナー] 本体コードの挙動を変えるか

M3・M4 で、lib が失敗を HTTP 200 で返す（put の `"false"`、invoke の例外情報）ため、cli がそれを成功として数え、終了コードが0になる挙動に触れます。前回は本体を変えず、今の挙動をテストで固定しました。今回はどうしますか？

A. 本体は変えない。今の挙動をテストで固定し、要確認事項として記録だけする（前回と同じ）
B. cli が lib の `"false"` 応答を失敗として数えるよう本体を修正し、その挙動をテストする（呼出し先の例外を 200 で返す扱いはテストツールとしての仕様のため変えない）
X. Other (please specify)

[Answer]: A

## Q3. [開発者] SPA配信の上位ディレクトリ参照の確認

M6 で HTTP 経由のテストを書く際、`/../application.yml` やエンコード済みの `%2e%2e/` を送っても設定ファイルなどが返らないこと（パストラバーサルの防止）も確認できます。`SpaFallbackResourceResolver` は親クラスの「location 配下か」の確認を通らないため、手前の Spring MVC の防止に頼っている状態です。

A. 含める（今の挙動として、設定ファイルが返らないことをテストで固定する）
B. 含めない（M6 は通常のフォールバックだけにする）
X. Other (please specify)

[Answer]: A

## Q4. [開発者] PCL の更新

A. 追加したテストを各PCLに反映する（列の追加と変換メモの更新。cli のコマンド層は新しいPCLを作る）
B. PCL は今回は更新しない
X. Other (please specify)

[Answer]: A

## Q5. [開発者] backend 停止時の期待値（Q1 で B を選んだための追加質問）

Q1 で `GatewayRouteConfig` の backend 停止時も範囲に入りました。期待するステータスは決まっていません。Q2 では「本体は変えず今の挙動を固定する」方針を選んでいます。

A. 今の挙動を固定する（テストで実際の応答を確かめ、それを期待値にする。5xx 系であることも確認する）
B. 502 Bad Gateway を期待値にする（違っていれば本体は変えず、要確認として記録してテストは今の挙動で固定する）
C. backend 停止時は今回の対象外にする
X. Other (please specify)

[Answer]: A
