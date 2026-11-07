# ビジネス概要 — cherry-testtool

## 目的

cherry-testtool は Spring Boot アプリケーション向けの動的テストツールである。稼働中のアプリケーションに組み込み、任意の Spring Bean メソッドをリフレクションで呼び出したり、AOP でメソッドの戻り値を JavaScript(GraalVM JS)で記述したスタブに差し替えたりできる。開発者・テスト担当者が、アプリを再ビルドせずに個別メソッドの挙動確認や外部依存の擬似化を行うための支援ツールである。

## 主要機能

| 機能 | 概要 | 実装の所在 |
|---|---|---|
| 動的メソッド呼出し | クラス名・メソッド名・オーバーロード番号を指定し、JS で生成した引数で Bean メソッドを呼び出し、結果を YAML で返す | `lib`(InvokerService) |
| スタブ差し替え | メソッド単位で戻り値・例外を JS で定義し、AOP で実呼出しを置き換える | `lib`(StubRepository / StubResolver)+利用側の `@Aspect` |
| スタブ一括読込み | ディレクトリ構造(親ディレクトリ=クラス名、ファイル名=メソッド名[.番号])からスタブを一括登録 | `lib`(StubConfigLoader)、`demo`(StubAutoLoadRunner) |
| Web コンソール | ブラウザから呼出し・スタブ設定を操作する SPA。任意で Basic 認証 | `client/webconsole` |
| CLI | スクリプトディレクトリを走査して一括 invoke / スタブ登録・参照・解除 | `client/cli` |
| API キー保護 | `/testtool/**` へのヘッダ型 API キー検証(任意) | `lib`(ApiKeyFilter)、webconsole/cli が自動付与 |

## 利用者

- 組み込み先アプリの開発者(`lib` を依存に追加し、自動構成で有効化)
- テスト担当者(Web コンソールまたは CLI から操作)

## 本インテントとの関係

本インテント(依存ライブラリ・ビルドツール・make-you-chic-ui の最新化)は機能追加を伴わない保守作業である。利用者から見える振る舞い(上表)が更新後も変わらないことが受入れの基準となる。版の一覧は [technology-stack.md](technology-stack.md) と [dependencies.md](dependencies.md) を参照。
