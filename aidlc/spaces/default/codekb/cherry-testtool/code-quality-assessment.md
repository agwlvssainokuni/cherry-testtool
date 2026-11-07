# コード品質評価 — cherry-testtool

## テスト

| 対象 | テスト | フレームワーク |
|---|---|---|
| lib | `src/test/java` 9 テストクラス(Invoker / Reflection / Script / Stub / StubAspect / ApiKeyFilter / TesttoolController など)+テスト用アスペクト | JUnit 5、Mockito(javaagent 指定)、Hamcrest、Spring Boot Test(webmvc-test) |
| demo | 3(アプリ起動、SampleController、StubAutoLoadRunner) | Spring Boot Test |
| client:cli | 5(RequestHeaderBuilder、RootCommand、ScriptFileScanner、InvokeService、StubConfigService) | Spring Boot Test / JUnit 5 |
| client:webconsole | 4(SPA フォールバック、Basic 認証 有効/無効、起動) | Spring Boot Test |
| frontend | 9 `*.test.ts(x)`(api 3、lib 1、App、Layout、各ページ) | Vitest + Testing Library + jsdom |
| e2e | 6 spec(cli、demo スタブ自動読込み、webconsole API / UI / Basic 認証 / API キー不一致) | Playwright(chromium、API キー無し/有りの 2 回) |

- カバレッジ計測: 未設定(JaCoCo・Vitest coverage なし)。
- `./gradlew build` は Java テストと frontend の `tsc -b && vite build` を含むが、frontend の `npm run test`/`lint` は含まない。

## リンタ・フォーマッタ

- frontend: oxlint(correctness=error + jsx-a11y / react / typescript ルール)、ESLint(react-hooks のみ)、Stylelint(standard)、Prettier。
- e2e: Prettier のみ。
- Java: リンタ・フォーマッタ設定なし(IDE 設定に依存)。

## CI/CD

- `.github/workflows/e2e.yml` のみ(push main / PR / 手動)。Java 25 + Node `lts/*` で `./gradlew build` → E2E。frontend の lint/test を CI で実行するジョブは無い。
- デプロイパイプラインは無い(ライブラリ+ローカル実行ツール)。

## ドキュメント

- ルート README・各モジュール README が整備され、Java の Javadoc・コメントは日本語で充実(設計理由や FR 番号まで記載)。

## 品質評価(3 段階)

| 観点 | 評価 | 根拠 |
|---|---|---|
| 命名 | good | 役割どおりのクラス名・メソッド名 |
| 関数サイズ | good | 最大クラスでも約 230 行、メソッドは短い |
| エラー処理 | good | テストツールとして例外を意図的に YAML 化して返す設計(理由をコメントで明示) |
| テスト | fair | 主要経路はテストあり、カバレッジ未計測 |
| 重複 | fair | Gradle のプラグイン版・BOM 版が 4 ファイルに重複 |
| デッドコード | good | 非推奨 `StubInterceptor` は後方互換のため意図的に残置 |

## 技術的負債(本インテントに関係するものを優先)

1. **ドキュメントの版記載のずれ**: `README.md` の技術スタックに「Material-UI」(実際は make-you-chic-ui)、前提条件に「Node.js 18以上」(Vite 8 系の要件と合わない)。`lib/README.md` に Spring Boot / jspecify / GraalVM JS の版が直書き。
2. **版の重複管理**: Spring Boot プラグイン・BOM・dependency-management の版が各 `build.gradle.kts` に重複。バージョンカタログ無し。
3. **TypeScript のメジャー版不一致**: frontend 6.0.3、e2e 7.0.2。
4. **Node 版の未固定**: `.nvmrc`/`engines` 無し、CI は `lts/*`。
5. `StubRepository` が `HashMap`(スレッド非安全、テストツール用途のため影響は小さい)。
6. TODO/FIXME/HACK コメントは 0 件。`@SuppressWarnings` は 1 件(`ScriptProcessor` のジェネリクスキャスト、妥当)。
7. ハードコードされた秘密情報は無し(API キー・認証ユーザーは設定値、`application.yml` の例はコメントアウト)。
