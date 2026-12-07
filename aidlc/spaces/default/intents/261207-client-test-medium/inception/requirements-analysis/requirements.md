# 要件定義: client/cli・client/webconsole の優先度「中」のテスト補強

## 意図の分析

- **依頼（原文）**: 「client/cli と client/webconsole の優先度「中」も補強して」
- **目的**: 前回の作業（`261206-test-reinforcement`、優先度「高」の補強）に続き、client/cli と client/webconsole の残りの補強候補をJUnitで補強する。テストで今の挙動を固定し、仕様の後退や不具合を検知できるようにする。
- **種類**: 既存コードへのテスト追加（本体コードは変えない）。
- **範囲**: 優先度「中」の6件（M1〜M6）と、「中」か「低」か未確定だった6件（Q1: B）。
- **根拠資料**: コード知識ベース `aidlc/spaces/default/codekb/cherry-testtool/code-quality-assessment.md` の3章（M1〜M6、未確定6件）、`docs/pcl/client/cli/*.md`・`docs/pcl/client/webconsole/*.md` の変換メモ。

## 決定事項（質問への回答）

| 質問 | 回答 | 要件への影響 |
| :--- | :--- | :--- |
| Q1 補強範囲 | B. M1〜M6 と未確定6件すべて | FR1〜FR12 |
| Q2 本体の挙動 | A. 本体は変えない | 今の挙動をテストで固定する（NFR2）。気になる挙動は要確認として記録（FR13.3） |
| Q3 SPAの上位ディレクトリ参照 | A. 含める | FR6.4 |
| Q4 PCLの更新 | A. 反映する | FR13 |
| Q5 backend 停止時の期待値 | A. 今の挙動を固定 | FR11.2 |

## 機能要件

各要件は「テストで確認できること」を表します。合否はテストの成否で判定します。

### 優先度「中」

#### FR1. cli のコマンド層と `CliApplication`（M1）

根拠: `docs/pcl/client/cli/README.md`「テストのない cli 本体クラス」。

- **FR1.1**: `invoke` コマンドが、サービスの結果の失敗件数が0なら終了コード0を返すこと。
- **FR1.2**: `invoke` コマンドが、失敗件数が1件以上なら終了コード1を返すこと。
- **FR1.3**: `stubconfig register` / `clear` / `show` の各コマンドが、それぞれ対応するサービスのメソッド（`registerAll` / `clearAll` / `showAll`）を呼び、失敗件数0なら0、1件以上なら1を返すこと。
- **FR1.4**: DIR 引数を指定しないとき、各コマンドはサービスを呼ばずにエラー（Picocli の使い方エラー）になること。
- **FR1.5**: 各コマンドが、共通オプション（`--url`、`--basic-auth`、`--header`）とAPIキー付きのヘッダ（`effectiveHeaders()`）をサービスに渡すこと。
- **FR1.6**: `CliApplication` が、Picocli の実行結果を終了コード（`getExitCode()`）として返すこと。

#### FR2. cli `RootCommand`・`StubConfigCommand`（M2）

根拠: `docs/pcl/client/cli/RootCommand.md`（IN-4.1〜4.3、OU-3.1〜3.3）。

- **FR2.1**: サブコマンドを指定せずに実行すると、Usage を標準エラーに出力し、終了コード USAGE（2）を返すこと。`stubconfig` を単独で実行した場合も同様であること。
- **FR2.2**: `--url` を省略すると、接続先が `http://localhost:8080` になること。
- **FR2.3**: 共通オプションをサブコマンドの後ろに指定しても、サブコマンドから値を参照できること（`scope = INHERIT`）。

#### FR3. cli `InvokeService` の異常系（M3）

根拠: `docs/pcl/client/cli/InvokeService.md`（IN-1.2・1.3・2.2・3.3・4.2、OU-1.3・2.2〜2.4・3.1・4.1）。

- **FR3.1**: `/testtool/invoker/invoke` に、className・methodName・methodIndex（ファイル名どおり）、script（ファイル内容）、engine（空文字）を送ること。
- **FR3.2**: basicAuth と追加ヘッダを指定したとき、Authorization と追加ヘッダがリクエストに付くこと。
- **FR3.3**: methodIndex が不正なファイル（例: `name.bad.js`）では API を呼ばず、失敗として記録すること。
- **FR3.4**: 接続エラーのファイルを失敗として記録し、次のファイルの処理を続けること。
- **FR3.5**: 存在しないディレクトリを含むとき、API を呼ぶ前に `IllegalArgumentException` を送出すること。
- **FR3.6**: 複数ディレクトリを指定したとき、すべてのディレクトリのファイルを処理すること。
- **FR3.7**: 結果に、どのファイルが成功しどのファイルが失敗したかと、それぞれの出力が記録されること。
- **FR3.8**: 標準出力に「PROCESSING <dir>」、ファイルパス、className、methodName と methodIndex、応答を出力すること。
- **FR3.9**: lib が HTTP 200 で例外情報YAMLを返したとき、成功として数えること（今の挙動の固定。Q2: A）。

#### FR4. cli `StubConfigService` の残り（M4）

根拠: `docs/pcl/client/cli/StubConfigService.md`（変換メモの付け漏れ候補）。

- **FR4.1**: methodIndex が不正なファイルでは API を呼ばず、失敗として記録すること。
- **FR4.2**: 複数ファイルを処理し、ファイルごとに API を呼ぶこと。
- **FR4.3**: 4xx 応答・接続エラーのファイルを失敗として記録し、次のファイルの処理を続けること。
- **FR4.4**: `showAll` では各ファイルの出力の後ろに空行を出力すること。
- **FR4.5**: lib が put に `"false"`（メソッド未検出）を返したとき、成功として数えること（今の挙動の固定。Q2: A）。

#### FR5. cli `RequestHeaderBuilder`（M5）

根拠: `docs/pcl/client/cli/RequestHeaderBuilder.md`（IN-1.3・1.4・2.6・2.7、OU-2.5・2.6）。

- **FR5.1**: 値にコロンを含むヘッダ（例: `X-Url: http://a:8080`）を、最初のコロンで分割すること。
- **FR5.2**: 同名ヘッダを複数指定したとき、値がすべて保持されること。
- **FR5.3**: basicAuth が空文字または空白のみのとき、Authorization ヘッダを付けないこと。
- **FR5.4**: basicAuth に非ASCII文字を含むとき、UTF-8 でエンコードすること。

#### FR6. webconsole `SpaFallbackResourceResolver`（M6）

根拠: `docs/pcl/client/webconsole/SpaFallbackResourceResolver.md`（IN-1.3・1.4・2.2、OU-1.3・2.1・2.2）。

- **FR6.1**: HTTP 経由で SPA のルート（例: `/stubconfig`）にアクセスすると、`index.html` の内容が返ること。
- **FR6.2**: HTTP 経由で存在する静的リソースにアクセスすると、そのリソースが返ること。
- **FR6.3**: 存在するが読めないリソース（ディレクトリなど）を要求したとき、`index.html` にフォールバックすること。
- **FR6.4**: `/../application.yml` やエンコード済みの `%2e%2e/` を含むパスを送っても、設定ファイルなど静的リソースの外のファイルが返らないこと（今の挙動の固定。Q3: A）。
- **FR6.5**: `/testtool/**` はこのリゾルバで処理されない（`index.html` が返らない）こと。

### 「中」か「低」か未確定だったもの（Q1: B）

#### FR7. cli `ScriptFileScanner` の付け漏れ

根拠: `docs/pcl/client/cli/ScriptFileScanner.md`（IN-1.3〜1.5・2.5・2.6、OU-1.3・4.1）。

- **FR7.1**: 存在しないディレクトリで `IOException` を送出すること。
- **FR7.2**: `*.js` が1件もないディレクトリで空リストを返すこと。
- **FR7.3**: ドットが2つ以上のファイル名（`name.1.2.js`）で methodIndex が -1 になること。
- **FR7.4**: 負の数値サフィックス（`name.-1.js`）で methodIndex が -1 になること。
- **FR7.5**: クラス名ディレクトリの下にさらに階層があるとき、className が直接の親ディレクトリ名になること（今の挙動の固定。Q2: A）。

#### FR8. cli `RootCommand` のAPIキー

根拠: `docs/pcl/client/cli/RootCommand.md`（IN-1.3・3.2）。

- **FR8.1**: APIキーが空白のみのとき、追加ヘッダをそのまま返すこと。
- **FR8.2**: APIキーヘッダ名を変更したとき、その名前でAPIキーヘッダを付けること。

#### FR9. cli `BatchResult` の境界

根拠: `docs/pcl/client/cli/README.md`「テストのない cli 本体クラス」。

- **FR9.1**: 結果が0件のとき、失敗件数が0であること。
- **FR9.2**: すべて失敗のとき、失敗件数が結果の件数と等しいこと。
- **FR9.3**: 成功と失敗が混在するとき、失敗件数が失敗の数と等しいこと。

#### FR10. webconsole `WebSecurityConfig` の残り

根拠: `docs/pcl/client/webconsole/WebSecurityConfig.md`（IN-2.5・2.6、OU-2.1・2.2）。

- **FR10.1**: 存在しないユーザー名で 401 になること。
- **FR10.2**: 他のユーザーのパスワード（testuser / secondpass）で 401 になること。
- **FR10.3**: 401 の応答に `WWW-Authenticate: Basic` ヘッダが付くこと。
- **FR10.4**: 認証に成功した応答でセッションが作られない（`Set-Cookie` で `JSESSIONID` が発行されない）こと。

#### FR11. webconsole `GatewayRouteConfig` の残り

根拠: `docs/pcl/client/webconsole/GatewayRouteConfig.md`（IN-2.3・3.3、OU-4.1）。

- **FR11.1**: `cherry.testtool.web.api-key-header` を変更したとき、その名前のヘッダでAPIキーが backend に届き、既定名のヘッダは付かないこと。
- **FR11.2**: backend が停止しているとき、webconsole が返す応答を今の挙動のまま期待値として固定すること（5xx 系であることも確認する。Q5: A）。

#### FR12. webconsole `WebAuthProperties`

根拠: `docs/pcl/client/webconsole/README.md`「テストのない webconsole 本体クラス」。

- **FR12.1**: `users` が null のとき空リストになること。
- **FR12.2**: `users` を指定したとき、その内容が保持されること。

### FR13. PCL を更新する

根拠: Q4: A。

- **FR13.1**: 追加・変更したテストを、該当する `docs/pcl/client/cli/`・`docs/pcl/client/webconsole/` の各PCLに列として追加し、◯・対応表・変換メモを更新すること。テストを新設したクラス（cli のコマンド層、`BatchResult`、`WebAuthProperties` など）はPCLを新設すること。
- **FR13.2**: `docs/pcl/README.md`、`docs/pcl/client/cli/README.md`、`docs/pcl/client/webconsole/README.md` の列数・付け漏れ候補・テストのない本体クラスの一覧を、補強後の状態に更新すること。
- **FR13.3**: 本体を変えずにテストで固定した気になる挙動（FR3.9、FR4.5、FR7.5、FR11.2 など）を、PCLの要確認事項に記録として残すこと。

## 非機能要件

- **NFR1**: 補強後に `./gradlew build` が成功し、既存テストを含むすべてのテストが通ること。
- **NFR2**: 本体コード（各モジュールの `src/main`）を変更しないこと。変更するのはテストコード・テスト用リソース・`docs/pcl/` のみ（テスト用依存の追加が必要な場合は、該当モジュールの `testImplementation` に限る）。
- **NFR3**: 補強対象の各クラスについて、補強後のテストが正常系1件以上と、異常系または境界2件以上を含むこと（対象が単純で異常系がない場合は境界で代える）。
- **NFR4**: 追加テストは外部のプロセスや固定ポートに依存せず、手作業の準備なしで `./gradlew test` から実行できること。
- **NFR5**: 実装に関係なく常に通るテストを作らないこと。

## 制約

- **C1**: 既存の技術スタック（Java 25、Spring Boot 4.1.2、Gradle 9.9.0、JUnit 5、Mockito、Hamcrest、Picocli、WireMock 3.13.2）に従う。
- **C2**: Java の型参照は FQCN をコード中に直接書かず、import する。
- **C3**: cli のコマンド層のテストでは、`@SpringBootTest` で `CliApplication` を起動しない（起動時に引数なしで実行され Usage が出るため）。サービスをモックし、Picocli の `CommandLine` を直接使う。
- **C4**: JaCoCo の導入や CI（`.github/workflows/`）の変更は行わない。

## 前提

- **A1**: 期待値が決まっていない挙動は、今の挙動をそのまま期待値にする（Q2: A、Q5: A）。
- **A2**: WireMock の平文 HTTP/2 は、前回と同じく `http2PlainDisabled(true)` で無効化して使う。
- **A3**: 既存のテスト補助（テスト用リソース、`static/index.html` など）は、必要に応じてテスト側で追加・拡張してよい。

## 対象外

- lib・demo モジュールの補強（lib の優先度「中」の `ScriptProcessor`・`StubRepository` などは今回の依頼の範囲外）
- 本体コードの修正（lib の失敗を HTTP 200 で返す扱い、`StubConfigLoader` の例外など）
- frontend（Vitest）、e2e、JaCoCo の導入、CI の変更
- backend で h2c を有効にしたときの転送の検証

## 未解決の事項

- 本体の挙動に関する要確認事項（`docs/pcl/README.md` の「モジュールをまたぐ要確認事項」）は、今回も記録にとどめる。
- backend 停止時の応答（FR11.2）は、テストで確かめた値を期待値にする。値は Code Generation で確定する。
