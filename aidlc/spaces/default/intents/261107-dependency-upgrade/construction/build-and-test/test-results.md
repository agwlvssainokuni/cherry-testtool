# テスト結果 — 依存ライブラリ最新化

実行日: 2026-11-07。対象コミット: `652c4eb`。

## ビルド

| コマンド | 結果 |
|---|---|
| `./gradlew clean build` | 成功(BUILD SUCCESSFUL、Gradle 9.9.0) |

## テスト

| 対象 | コマンド | 実行環境 | 合計 | 成功 | 失敗 | スキップ |
|---|---|---|---|---|---|---|
| Java(lib / demo / cli / webconsole) | `./gradlew clean build` | JVM(Java 25) | 64 | 64 | 0 | 0 |
| frontend 単体テスト | `npm --prefix client/webconsole/frontend run test` | Node + jsdom(Vitest 5.1.0) | 32 | 32 | 0 | 0 |
| frontend lint | `npm --prefix client/webconsole/frontend run lint` | Node(oxlint、ESLint) | — | 成功 | — | — |
| e2e(no-key) | `npm --prefix e2e run test:e2e` | 実ブラウザ(Chromium、Playwright 1.65.0) | 16 | 15 | 0 | 1 |
| e2e(with-key) | 同上 | 実ブラウザ(Chromium、Playwright 1.65.0) | 16 | 8 | 0 | 8 |

e2e のスキップは、テストの中で `test.skip` により APIキーあり・なしのどちらか一方のモードでだけ実行するよう指定されているためです。失敗ではありません。

Java のテスト件数は、`build/test-results/test/*.xml` を集計した値です。更新前の基準(Code Generation の Step 1)は Java 64件、frontend 32件で、件数は変わっていません。

## 既知の脆弱性(NFR3)

| 対象 | コマンド | 更新前 | 更新後 |
|---|---|---|---|
| frontend | `npm --prefix client/webconsole/frontend audit --audit-level=high` | 18件(moderate 11、high 7) | 6件(moderate 5、high 1) |
| e2e | `npm --prefix e2e audit --audit-level=high` | 0件 | 0件 |

- 残っている high は zod(4.6.6 未満)の1件で、更新前からあったものです。新しく増えた high 以上はありません。npm audit によると、`npm audit fix`(破壊的変更なし)で直せます。計画に含まれていないため、今回は適用していません。
- 残っている moderate 5件は minimatch 経由です。npm audit が示す修正はダウングレード(`--force`)なので、適用していません。

## カバレッジ

カバレッジの計測は、どのモジュールにも設定されていません。express の作業にはカバレッジの下限もありません。

## 失敗と対処

1回目の e2e で5件が失敗しました。内訳は CLI の3件と、Web コンソール画面の2件です。

- 症状: CLI が `/testtool/invoker/invoke` を呼ぶと、`405 Method Not Allowed` が返った。
- 原因: 実行環境の問題で、依存の更新とは関係ありません。8080番ポートを ssh のポートフォワード(`127.0.0.1:8080`)と demo(IPv6 `*:8080`)の両方が使っていました。Java の HTTP クライアントが `127.0.0.1` に接続したため、リクエストが ssh の転送先の別のサーバーに届いていました。curl で demo を直接呼ぶと 200 が返ったので、demo 側は正常でした。
- 対処: ユーザーがポートフォワードを止めてから再実行し、すべて成功しました。
