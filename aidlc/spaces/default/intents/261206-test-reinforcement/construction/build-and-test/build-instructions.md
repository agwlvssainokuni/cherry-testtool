# ビルド手順

## 前提

- JDK 25（Gradle toolchain で解決。`./gradlew` が必要に応じて取得）
- Node.js / npm（`:client:webconsole` の `processResources` が frontend をビルドするため）
- git submodule の初期化（`client/webconsole/frontend/vendor/make-you-chic-ui`）: `git submodule update --init`
- 外部サービスは不要。テストで使うダミー backend（WireMock）はテスト内でランダムポートに起動する。

## 依存の取得とビルド

リポジトリのルートで実行する。

```bash
./gradlew clean build
```

- 全モジュール（`:demo`、`:lib`、`:client:cli`、`:client:webconsole`）のコンパイル、jar/bootJar の作成、JUnit テストを実行する。
- `:client:webconsole` は `vendorInstall` → `vendorBuild` → `npmInstall` → `npmBuild` の順に frontend をビルドし、成果物を jar の `static/` に組み込む。
- 今回追加したテスト用依存 `org.wiremock:wiremock-standalone:3.13.2` は、初回ビルド時に Maven Central から取得される。

## ビルドの確認

- `BUILD SUCCESSFUL` で終わること。
- テスト結果は各モジュールの `build/test-results/test/*.xml`（JUnit XML）と `build/reports/tests/test/index.html` に出力される。

## よくある問題

| 症状 | 対処 |
| :--- | :--- |
| `vendorInstall` / `npmBuild` が失敗する | submodule が初期化されているか、npm が PATH にあるかを確認する |
| `GatewayRouteConfigTest` が数分かかった末に `RST_STREAM` で失敗する | WireMock 側の平文 HTTP/2 が有効になっている。テストは `http2PlainDisabled(true)` で無効化している（テストを書き換えた場合は設定が残っているか確認） |
| すべて `UP-TO-DATE` で実行されない | `./gradlew clean build`、または対象タスクに `--rerun` を付ける |
