# Reverse Engineering Timestamp

## Run Record

- Date: 2026-11-07
- Commit: 054e3c8de16b70262be29c6655ec8e5997173078
- 実施内容: 初回フルスキャン(深度 Minimal)。読み取りのみで、ビルド・テストは実行していない。
- 備考: `make-you-chic-ui`(git submodule)は別リポジトリのため、package.json と固定コミットのみの浅い確認。テストコードは構成と規模のみ確認。

## Scope of Analysis

```yaml
scope_version: 1
kind: full
intent: dependency-upgrade
fingerprint: ab63ed3da54b02af03aad213dc9406e6b79d36ec
analyzed:
  paths:
    - ./
  components:
    - lib
    - demo
    - client-cli
    - client-webconsole
    - webconsole-frontend
    - e2e
shallow:
  paths:
    - client/webconsole/frontend/vendor/make-you-chic-ui/
    - lib/src/test/
    - demo/src/test/
    - client/cli/src/test/
    - client/webconsole/src/test/
    - e2e/tests/
```
