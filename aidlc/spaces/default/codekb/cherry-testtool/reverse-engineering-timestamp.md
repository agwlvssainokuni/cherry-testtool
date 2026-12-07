# Reverse Engineering Timestamp

## Run Record

- Date: 2026-12-07
- Commit: 3555e5e22a44fa30b32f9a0be1c8420e1bb8766d
- 実施区分: リポジトリ全体(`./`)のフルリスキャン。既存の codekb(2026-12-06、intent `test-reinforcement`、コミット `5c2e4f4`)を全面的に置き換える。
- 前回からの差分: 本体コード(`src/main/`)の変更なし。テストコード(lib +26件、cli +2件、webconsole +13件)、`client/webconsole/build.gradle.kts`(WireMock のテスト依存)、`docs/pcl/` が変更された。
- 実施者: developer エージェント(コードスキャンと9成果物の統合を単独で実施)
- スキャン結果の引継ぎ: `aidlc/spaces/default/intents/261207-client-test-medium/inception/reverse-engineering/developer-scan.md`
- 対象外(未オープン): `build/`, `.gradle/`, `bin/`, `node_modules/`, `dist/`, `client/webconsole/frontend/vendor/make-you-chic-ui/`(submodule), `.idea/`, `.obsolete/`, AI-DLC のインストール(`.claude/`)とワークスペース(`aidlc/`)
- テスト・ビルド・プログラムは実行していない(静的読解のみ)

## Scope of Analysis

```yaml
scope_version: 1
kind: full
intent: client-test-medium
fingerprint: 20bab93329f317a0756b881cde61a9af3345b666
analyzed:
  paths:
    - ./
  components:
    - lib
    - demo
    - client/cli
    - client/webconsole
    - client/webconsole/frontend
    - e2e
shallow:
  paths:
    - lib/README.md
    - demo/README.md
    - client/cli/README.md
    - client/webconsole/README.md
    - e2e/README.md
    - docs/pcl/lib/
    - client/webconsole/docs/
```
