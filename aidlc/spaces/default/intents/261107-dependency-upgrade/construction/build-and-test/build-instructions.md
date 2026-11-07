# ビルド手順 — 依存ライブラリ最新化

## 前提

- JDK 25(toolchain は 25。CI は temurin 25)
- Node.js: 22.22.2 以上の 22 系、24.15.0 以上の 24 系、または 26 以上(jsdom 31 と Stylelint 18 の `engines`)
- git submodule を取得済みであること: `git submodule update --init`(make-you-chic-ui は `d112795`)
- e2e を実行するときは、8080番ポートを他のプロセスが使っていないこと(下の「トラブルシューティング」を参照)

## 依存のインストール

```
git submodule update --init
npm --prefix client/webconsole/frontend install
npm --prefix e2e install
npx --prefix e2e playwright install
```

make-you-chic-ui の `npm install` とビルドは、Gradle の `vendorInstall` / `vendorBuild` が行います。

## ビルド

```
./gradlew clean build
```

この1コマンドで、次のことを行います。

- Java 4モジュールのコンパイルとテスト
- make-you-chic-ui のビルド
- frontend のビルドと、webconsole の jar への同梱

## ビルドの確認

- `BUILD SUCCESSFUL` が出ること
- `demo/build/libs/cherry-testtool-demo.jar`、`client/cli/build/libs/cherry-testtool-cli.jar`、`client/webconsole/build/libs/cherry-testtool-webconsole.jar` ができていること

## トラブルシューティング

- **`vendorInstall` が `Cannot run program "npm"` で失敗する**: Gradle デーモンに npm の PATH が渡っていません。`./gradlew --stop` でデーモンを止めてから、もう一度実行してください。
- **e2e の CLI 系テストや Web コンソール画面のテストが 405 で失敗する**: 8080番ポートを別のプロセスが `127.0.0.1` で使っています(今回は ssh のポートフォワードでした)。demo は IPv6 の `*:8080` で起動するため、curl は成功するのに、Java の HTTP クライアントは別のプロセスに接続してしまいます。確認するには `lsof -nP -iTCP:8080 -sTCP:LISTEN` を実行してください。
