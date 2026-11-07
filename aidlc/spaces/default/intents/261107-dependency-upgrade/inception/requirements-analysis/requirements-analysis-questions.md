# 要件分析の質問 — 依存ライブラリ最新化

依頼: 「依存ライブラリ最新化。ビルドツールも含め。あとmake-you-chic-uiも。」

前提: make-you-chic-ui は submodule `client/webconsole/frontend/vendor/make-you-chic-ui` の参照コミットを main の最新へ進めるものとします。現行のバージョンは `aidlc/spaces/default/codekb/cherry-testtool/dependencies.md` と `technology-stack.md` にまとめてあります。

## Q1. [開発者] 更新する範囲

メジャーバージョンが上がると、破壊的な変更への対応が必要になることがあります。たとえば Spring Boot、Gradle、TypeScript、ESLint などです。どこまで上げるかで作業量が変わります。

A. メジャーバージョンも含め、すべて最新の安定版に上げる。破壊的な変更にはその都度対応する
B. マイナーとパッチの範囲だけ上げる。メジャーは据え置く
C. 基本はすべて最新にする。ただし対応が大きくなりそうなメジャー更新は、見送るかどうかを個別に相談する
X. Other (please specify)

[Answer]: A

## Q2. [開発者] Java のバージョン

いまの Java toolchain は 25(LTS)で、CI も temurin 25 です。Java もビルド環境の一部として上げるかどうかを決めておきたいです。

A. 25(LTS)のまま据え置く
B. 最新の Java(非LTSを含む)に上げる
X. Other (please specify)

[Answer]: A

## Q3. [開発者] TypeScript のメジャーバージョン差

TypeScript のバージョンが frontend(6.0.3)と e2e(7.0.2)で違います。

A. どちらも最新に上げ、メジャーバージョンを揃える
B. それぞれを最新にするだけで、揃えることにはこだわらない
X. Other (please specify)

[Answer]: A

## Q4. [開発者] ビルドファイル以外の更新

次の2つを、今回の作業に含めるかどうかを決めたいです。

- GitHub Actions の actions のバージョン(checkout@v7 など)
- ドキュメントに直接書かれたバージョン。`README.md` と `lib/README.md` に Spring Boot 4.1.0 などが書かれていて、「Material-UI」「Node.js 18以上」といった古い記述もあります。

A. 両方とも含める。README の古い記述も実態に合わせて直す
B. GitHub Actions だけ含める
C. README だけ含める
D. どちらも含めない。ビルドファイルと package.json と submodule だけにする
X. Other (please specify)

[Answer]: A
