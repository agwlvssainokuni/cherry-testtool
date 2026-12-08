# ビルド手順

## 前提

- JDK 25（Gradle toolchain で解決）
- Node.js / npm（`:client:webconsole` の `processResources` が frontend をビルドするため）
- git submodule の初期化（`client/webconsole/frontend/vendor/make-you-chic-ui`）: `git submodule update --init`
- 外部サービスは不要。webconsole のテストで使うダミー backend（WireMock）はテスト内でランダムポートに起動する。backend 停止時のテストは空きポートを使う。

## 依存の取得とビルド

リポジトリのルートで実行する。

```bash
./gradlew clean build
```

全モジュール（`:demo`、`:lib`、`:client:cli`、`:client:webconsole`）のコンパイル、jar/bootJar の作成、JUnit テストを実行する。今回テスト用依存の追加はない。

## ビルドの確認

- `BUILD SUCCESSFUL` で終わること。
- テスト結果は各モジュールの `build/test-results/test/*.xml` と `build/reports/tests/test/index.html` に出力される。

## よくある問題

| 症状 | 対処 |
| :--- | :--- |
| `vendorInstall` / `npmBuild` が失敗する | submodule の初期化と、npm が PATH にあるかを確認する |
| webconsole のテストが `RST_STREAM` で失敗する | WireMock の平文 HTTP/2 が有効になっている。テストは `http2PlainDisabled(true)` で無効化している |
| `GatewayRouteConfigBackendDownTest` が失敗する | 空きポートを取ってすぐ閉じる方式のため、まれに別プロセスがそのポートを使うと失敗しうる。再実行で確認する |
| すべて `UP-TO-DATE` で実行されない | `./gradlew clean build`、または対象タスクに `--rerun` を付ける |
