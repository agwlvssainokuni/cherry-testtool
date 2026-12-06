# Business Overview

## 目的

cherry-testtool は、Spring Boot アプリケーションの開発・テストを支援する動的テストツールである。稼働中のアプリケーションに対して、次の2つの操作を外部から行えるようにする。

- **動的メソッド呼出し(invoker)**: 任意の Spring Bean のメソッドを、JavaScript で組み立てた引数でリフレクション呼出しし、結果を YAML で返す。
- **スタブ差し替え(stubconfig)**: AOP で横取りしたメソッドの戻り値を、JavaScript で記述したスクリプトの評価結果に差し替える。登録・解除・確認は実行時に行える。

## 利用者と利用形態

| 利用者 | 利用手段 | 主な用途 |
| :--- | :--- | :--- |
| 開発者・テスト担当者 | Webコンソール(`client/webconsole`、ブラウザ) | 対話的なメソッド呼出し、スタブの登録・確認・解除 |
| 自動化・CI | CLI(`client/cli`) | ディレクトリ配下のスクリプトファイルを一括で invoke / stub 登録・解除・表示 |
| ライブラリ利用者(他プロジェクト) | `lib`(`cherry-testtool-core`)の組込み | 自分のアプリへ `/testtool/**` API とスタブ機構を追加 |
| 組込み例を参照する人 | `demo` | 最小構成のリファレンス実装、webconsole・cli の接続先 |

## 主要な業務トランザクション

1. **メソッド呼出し**: クラス名・メソッド名・オーバーロード番号(`methodIndex`)・引数スクリプトを指定 → lib が Bean を解決して呼出し → 戻り値(または例外情報)を YAML で返す。
2. **スタブ登録・解除**: クラス名・メソッド名・`methodIndex`・スクリプトを指定 → `StubRepository` へ登録(スクリプトが空なら解除)→ 以降そのメソッド呼出しはアスペクトがスクリプト評価値を返す。
3. **スタブ確認**: 登録済みスクリプト・エンジン・現在の評価結果、または登録済みメソッド一覧を取得する。
4. **Bean名・メソッドシグネチャの解決**: 画面入力補助として、クラスに対応する Bean 名と、同名メソッドのシグネチャ一覧を返す。
5. **起動時スタブ自動ロード**(demo): 設定で有効にすると、`stub-samples/` 配下のスクリプトを起動時に登録する。

## 業務ルール(コードから読み取れるもの)

- スクリプトファイルの配置規約: 親ディレクトリ名 = 対象クラスの完全修飾名、ファイル名 = `メソッド名[.インデックス].js`(cli `ScriptFileScanner`、lib `StubConfigLoader`、demo の `stub-samples/`・`invoke-samples/` 共通)。
- オーバーロードの番号は `ReflectionResolver` の並び順(引数型の単純名 → 完全修飾名で辞書順)で決まり、invoker・stubconfig・ファイル名規約のすべてがこれを前提にしている。
- `/testtool/**` は任意で API キー(既定ヘッダ `X-Cherry-Testtool-Api-Key`)で保護できる。lib が検証、cli と webconsole が同じ設定項目 `cherry.testtool.web.api-key` で自動付与する。
- webconsole は `cherry.testtool.web.auth.users` を1件以上設定すると全パスに Basic 認証をかける(平文または `{bcrypt}` 付きハッシュ)。
- cli は1ファイルの失敗で処理を止めず、全件処理後に失敗が1件でもあれば終了コード1を返す。ただし lib は「メソッド未検出」や「呼出し先の例外」も HTTP 200 で返すため、cli はこれらを成功として数える(`docs/pcl/README.md` の要確認事項)。

## 用語

| 用語 | 意味 |
| :--- | :--- |
| invoker | 動的メソッド呼出し機能 |
| stubconfig | スタブ設定(登録・取得・一覧・解除)機能 |
| methodIndex | 同名オーバーロードの中での番号(0始まり) |
| engine | スクリプトエンジン名。空なら既定(GraalVM JS) |
| PCL | プログラムチェックリスト。`docs/pcl/` に JUnit から起こしたマトリクス型PCLがある |
