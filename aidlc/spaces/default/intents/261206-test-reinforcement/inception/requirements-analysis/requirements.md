# 要件定義: テストコード補強

## 意図の分析

- **依頼（原文）**: 「PCLを使ってテストコードの現状を分析してください。またテストを補強した方が良い部位を抽出して、補強方針を策定、テストコード補強をお願いします。」
- **目的**: `docs/pcl/` のPCLで見えたテストの抜け漏れのうち、影響の大きい部位をJUnitで補強する。テストで今の挙動を固定し、仕様の後退や不具合を検知できるようにする。
- **種類**: 既存コードへのテスト追加（本体コードは変えない）。
- **範囲**: lib・client/cli・client/webconsole の3モジュール、PCLの優先度「高」の7箇所（Q1: A）。
- **根拠資料**:
  - `docs/pcl/README.md`（優先度「高」の表と要確認事項）と各PCLの変換メモ
  - コード知識ベースの `aidlc/spaces/default/codekb/cherry-testtool/code-quality-assessment.md`（3章「補強を優先したい部位」）

## 決定事項（質問への回答）

| 質問 | 回答 | 要件への影響 |
| :--- | :--- | :--- |
| Q1 補強範囲 | A. 優先度「高」の7件のみ | FR1〜FR7。優先度「中・低」は対象外 |
| Q2 本体の挙動 | A. 本体は変えない | 今の挙動をそのままテストで固定する（NFR2）。気になる挙動は要確認として記録（FR8.3） |
| Q3 GatewayRouteConfig のテスト | A. WireMock を追加 | FR5。webconsole のテスト用依存に WireMock を追加（C3） |
| Q4 カバレッジ・CI | A. テスト追加のみ | JaCoCo・CI は対象外 |
| Q5 PCL の更新 | A. 反映する | FR8 |

## 機能要件

各要件は「テストで確認できること」を表します。合否はテストの成否で判定します。

### FR1. lib `StubConfigLoader` のテストを新設する

根拠: `docs/pcl/README.md` 優先度「高」、`docs/pcl/lib/README.md`（テストのない本体クラス）。対象は `lib/src/main/java/cherry/testtool/stub/StubConfigLoader.java`。テスト用のスクリプトファイルはテストリソース（または `@TempDir`）に置く。

- **FR1.1**: ファイル名にサフィックスがない場合（`メソッド名.js`）、`ReflectionResolver` の並び順で先頭（インデックス0）のメソッドに登録されること。
- **FR1.2**: 数値のサフィックスがある場合（`メソッド名.1.js`）、そのインデックスのオーバーロードに登録されること。
- **FR1.3**: 登録される `StubConfig` の script がファイルの内容（UTF-8）と一致し、engine が空文字であること。
- **FR1.4**: 親ディレクトリ名のクラスが見つからないファイルはスキップされ、ほかのファイルの登録は続くこと。
- **FR1.5**: メソッドが見つからない、またはインデックスが範囲外のファイルはスキップされ、ほかのファイルの登録は続くこと。
- **FR1.6**: 指定した拡張子以外のファイルは無視され、サブディレクトリの中のファイルも読み込まれること。
- **FR1.7**: 数値でないサフィックス（`メソッド名.bad.js`）では `NumberFormatException` が呼出し元へ送出されること（今の挙動の固定。Q2: A）。

受入れ条件の例（FR1.4）:
- Given 存在しないクラス名のディレクトリと、`ToolTester` のディレクトリにそれぞれスクリプトがある
- When `load(ディレクトリ, ".js")` を呼ぶ
- Then 例外は送出されず、`ToolTester` 側のメソッドだけが `StubRepository` に登録される

### FR2. lib `ReflectionResolver` のオーバーロード順序を固定する

根拠: `docs/pcl/lib/ReflectionResolver.md`（OU-2.4）、`docs/pcl/README.md` の要確認事項「オーバーロードの並び順」。

- **FR2.1**: `resolveMethod(ToolTester.class, "toBeInvoked6")` が、パラメータ型名の昇順（`int,int` → `long,long`）で返ること。
- **FR2.2**: `resolveMethod(ToolTester.class, "toBeStubbed1")` が、パラメータ型名の昇順（`BigDecimal,BigDecimal` → `Integer,Integer`）で返ること。
- **FR2.3**: 存在しないメソッド名では空のリストが返ること。
- **FR2.4**: 既存の `InvokerServiceTest` のうち、オーバーロードの位置を実行時に戻り値型で判定しているテスト（`testMethodIndex`、`testInvoke_NORMAL3_MultiMethod`）を、FR2.1 で保証した固定インデックスで書き直すこと。検証する入力と期待値は変えない。（根拠: `docs/pcl/lib/InvokerService.md` 変換メモ「オーバーロードの順序」）

### FR3. lib `TesttoolController` の応答本文と異常系を検証する

根拠: `docs/pcl/lib/TesttoolController.md`（OU-1.5〜1.8、OU-2.2 の検証範囲、IN-2.3・IN-2.7・IN-3.6〜3.9）。依存サービスは既存テストと同じく `@MockitoBean` でモックする。

- **FR3.1**: `/testtool/stubconfig/get` が、登録済みスタブについて `[script, engine, 評価結果のYAML]` の3要素を返すこと。
- **FR3.2**: `/testtool/stubconfig/get` が、スタブ未登録のとき空文字3要素を返すこと。
- **FR3.3**: `/testtool/stubconfig/get` が、クラス未検出のとき `["", "", 例外メッセージ]` を返すこと。
- **FR3.4**: `/testtool/stubconfig/get` が、メソッド未検出のとき空文字3要素を返すこと。
- **FR3.5**: `/testtool/stubconfig/get` が、スクリプト評価エラーのとき3要素目に例外情報のYAMLを返すこと。
- **FR3.6**: `/testtool/stubconfig/put` が、メソッド未検出のとき `"false"` を返し、登録も解除もしないこと。
- **FR3.7**: `/testtool/stubconfig/put` が、クラス未検出のとき例外メッセージを返すこと。
- **FR3.8**: `/testtool/stubconfig/put` が、`StubConfig` の script と engine をリクエストの値どおりに登録すること（既存の `any(StubConfig.class)` を内容まで検証する形に強める）。
- **FR3.9**: `methodIndex` を明示指定したとき（put/get）、そのインデックスのメソッドが対象になること。
- **FR3.10**: `/testtool/stubconfig/list` が、登録済みメソッドのシグネチャ一覧を返し、className 指定時はそのクラスのものだけに絞り込むこと。
- **FR3.11**: `/testtool/resolve/method` がメソッドシグネチャの一覧を返し、クラス未検出のとき空配列を返すこと。
- **FR3.12**: `/testtool/resolve/bean` が、クラス未検出のとき空配列を返すこと。

### FR4. lib `InvokerService` の異常系を検証する

根拠: `docs/pcl/lib/InvokerService.md`（IN-2.9・IN-2.10・IN-3.8・IN-4.2.4、OU-2.2〜2.4）。呼出し対象は既存の `ToolTester`。

- **FR4.1**: 名前解決版の `invoke` が、存在しないクラス名に対して `type` が `java.lang.ClassNotFoundException` の例外情報YAMLを返すこと。
- **FR4.2**: 名前解決版の `invoke` が、呼出し先メソッドの中で発生した例外について、原因例外の例外情報YAMLを返すこと（例: `toBeInvoked3` に null を渡したときの `NullPointerException`）。
- **FR4.3**: 名前解決版の `invoke` が、評価エラーとなるスクリプトに対して例外情報YAMLを返し、呼出し元へ例外を送出しないこと。
- **FR4.4**: 名前解決版の `invoke` が、`methodIndex` が候補数以上のとき `type` が `java.lang.NoSuchMethodException` の例外情報YAMLを返すこと。
- **FR4.5**: Method を直接渡す版の `invoke` が、呼出し先の例外を `IllegalStateException`（原因例外を内包）として送出すること。

### FR5. webconsole `GatewayRouteConfig` のテストを新設する

根拠: `docs/pcl/client/webconsole/GatewayRouteConfig.md`（行のみ、テストなし）。ダミーの backend には WireMock を使う（Q3: A）。

- **FR5.1**: `/testtool/**` へのリクエストが `backend.uri` へ転送され、backend の応答がクライアントへ返ること。
- **FR5.2**: `/testtool/**` 以外のパスは backend へ転送されないこと。
- **FR5.3**: `cherry.testtool.web.api-key` を設定したとき、backend へのリクエストにAPIキーヘッダ（既定名 `X-Cherry-Testtool-Api-Key`）が付くこと。
- **FR5.4**: `cherry.testtool.web.api-key` が未設定のとき、backend へのリクエストにAPIキーヘッダが付かないこと。
- **FR5.5**: APIキー設定時、クライアントが同名ヘッダに別の値を送っても、backend には設定値が届くこと。
- **FR5.6**: 応答にセキュリティヘッダ7種（X-Xss-Protection、Strict-Transport-Security、X-Frame-Options、X-Content-Type-Options、Referrer-Policy、X-Download-Options、X-Permitted-Cross-Domain-Policies）が付くこと。
- **FR5.7**: backend の応答に重複した `Vary` ヘッダ値があるとき、重複が取り除かれること。

### FR6. cli `StubConfigService` のテストで送信内容を検証する

根拠: `docs/pcl/client/cli/StubConfigService.md`（テスト名と検証内容のずれ、OU-2.3〜2.5）。

- **FR6.1**: `registerAll` が `/testtool/stubconfig/put` に、className・methodName・methodIndex（ファイル名どおり）、script（ファイル内容）、engine（空文字）を送ること。
- **FR6.2**: `clearAll` が `/testtool/stubconfig/put` に、script を空文字で送ること。
- **FR6.3**: `showAll` が `/testtool/stubconfig/get` に、className・methodName・methodIndex を送ること。

### FR7. webconsole `WebSecurityConfig` の認証を補強する

根拠: `docs/pcl/client/webconsole/WebSecurityConfig.md`（IN-1.3、IN-3.2）。

- **FR7.1**: パスワードを `{bcrypt}` 付きのハッシュで設定したとき、正しいパスワードで認証され、誤ったパスワードでは 401 になること。
- **FR7.2**: 認証ユーザーを設定したとき、`/testtool/**` への認証なしのリクエストが 401 になること。
- **FR7.3**: 認証ユーザーを設定したとき、`/testtool/**` への正しい認証情報付きのリクエストが 401 にならないこと（認証を通過すること）。

### FR8. PCL を更新する

根拠: Q5: A。

- **FR8.1**: 追加・変更したテストを、該当する `docs/pcl/` の各PCLに列（`Cxx`）として追加し、◯・対応表・変換メモを更新すること。
- **FR8.2**: `docs/pcl/README.md` と各モジュールの `README.md` の列数・優先度の表を、補強後の状態に合わせて更新すること。
- **FR8.3**: 本体を変えずにテストで固定した気になる挙動（FR1.7 など）を、PCLの要確認事項に記録として残すこと。

## 非機能要件

- **NFR1**: 補強後に `./gradlew build` が成功し、既存テストを含むすべてのテストが通ること。
- **NFR2**: 本体コード（各モジュールの `src/main`）を変更しないこと。テストコード・テスト用リソース・テスト用依存（`build.gradle.kts` の `testImplementation` 等）・`docs/pcl/` のみを変更する。
- **NFR3**: FR1〜FR7 の各補強対象クラスについて、補強後のテストが正常系1件以上と、異常系または境界2件以上を含むこと。
- **NFR4**: 追加テストは外部のプロセスや固定ポートに依存せず、手作業の準備なしで `./gradlew test` から実行できること（WireMock はテスト内でランダムポートで起動する）。
- **NFR5**: 実装に関係なく常に通るテスト（例: `assertTrue(true)`）を作らないこと。各テストは補強対象の挙動が変われば失敗すること。

## 制約

- **C1**: 既存の技術スタック（Java 25、Spring Boot 4.1.2、Gradle 9.9.0、JUnit 5、Mockito、Hamcrest）に従う。
- **C2**: Java の型参照は FQCN をコード中に直接書かず、import する。
- **C3**: WireMock は `client/webconsole` のテスト用依存としてのみ追加する。Spring Boot 4 の依存（Jetty・Jackson など）と衝突しないアーティファクトとバージョンを選ぶ。
- **C4**: JaCoCo の導入や CI（`.github/workflows/`）の変更は行わない（Q4: A）。

## 前提

- **A1**: WireMock は Java 25・Spring Boot 4 の環境で、テスト用依存として問題なく動く。依存の衝突がある場合は、衝突を避ける形（例: standalone 版）を Code Generation の計画で選ぶ。
- **A2**: `StubConfigLoader` が数値でないインデックスで例外を送出する挙動、lib が失敗を HTTP 200 で返す挙動は、今回は仕様として固定する（Q2: A）。変更するかどうかは別の作業で判断する。
- **A3**: `ToolTester` など既存のテスト補助クラスは、必要に応じてテスト側で拡張してよい（テストコードのため NFR2 に反しない）。

## 対象外

- PCLの優先度「中・低」の補強（cli `InvokeService` の送信内容、cli のコマンドと終了コード、`RequestHeaderBuilder`、`SpaFallbackResourceResolver` の HTTP 経由確認、`ApiKeyFilter`、`TesttoolAutoConfiguration` など）
- demo モジュール、frontend（Vitest）、e2e
- 本体コードの修正（`StubConfigLoader` の例外、HTTP 200 の扱い、`StubRepository` のスレッド安全性など）
- JaCoCo の導入、CI の変更
- demo モジュールのPCL作成

## 未解決の事項

- 本体の挙動に関する要確認事項（`docs/pcl/README.md` の「モジュールをまたぐ要確認事項」）は今回は記録にとどめる。対応するかは別の作業で判断する。
- WireMock のアーティファクトとバージョンは Code Generation の計画で決める（A1）。
