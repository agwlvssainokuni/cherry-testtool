# Dependencies

バージョンは `technology-stack.md` に一覧化しているため、ここでは依存関係の向きと要点のみを記す。

## 内部依存(モジュール間)

```mermaid
flowchart LR
    demo -->|"implementation(project(':lib'))"| lib
    cli["client:cli"] -.->|"HTTP /testtool/**"| demo
    webconsole["client:webconsole"] -.->|"HTTP プロキシ /testtool/**"| demo
    webconsole -->|"processResources ← npmBuild"| frontend["frontend (npm)"]
    frontend -->|"file: 参照"| vendor["vendor/make-you-chic-ui (submodule)"]
    e2e -.->|"java -jar build/libs/*.jar"| demo
    e2e -.-> webconsole
    e2e -.-> cli
```

テキスト代替: コンパイル依存は demo → lib のみ。cli と webconsole は HTTP で demo(lib を組み込んだアプリ)の `/testtool/**` を呼ぶ実行時依存。webconsole の jar には frontend のビルド成果物が同梱され、frontend は submodule の make-you-chic-ui を `file:` 参照する。e2e はビルド済みの3つの jar を起動して使う。

## モジュール間の暗黙の契約(テストで守るべき結合点)

| 契約 | 提供側 | 利用側 |
| :--- | :--- | :--- |
| `/testtool/**` のパス・パラメータ名・応答形式 | lib `TesttoolController` | cli `TesttoolApiClient`、frontend `src/api/*.ts` |
| オーバーロードの並び順(`methodIndex`) | lib `ReflectionResolver` | lib `InvokerService`・`TesttoolController`・`StubConfigLoader`、cli のファイル名規約 |
| API キー設定項目 `cherry.testtool.web.api-key(-header)` | lib `ApiKeyFilter` | cli `RootCommand`、webconsole `GatewayRouteConfig` |
| スクリプトファイルの配置規約(`<FQCN>/<method>[.<index>].js`) | lib `StubConfigLoader` | cli `ScriptFileScanner`、demo `stub-samples/`・`invoke-samples/` |

## 外部依存の要点

- **lib**: `api` に JSpecify、`implementation` に spring-boot-starter / starter-json / starter-aspectj / jackson-dataformat-yaml、`runtimeOnly` に GraalVM JS、`compileOnly` に spring-boot-starter-web(利用側が Web を持つ場合のみ有効)。テストは JUnit・Hamcrest・Mockito・starter-test・starter-webmvc-test・starter-web、`testRuntimeOnly` に actuator・micrometer-tracing-bridge-brave。
- **demo**: `:lib`、spring-boot-starter / web / aspectj。
- **cli**: spring-boot-starter、spring-web、starter-json、picocli-spring-boot-starter(Tomcat は使わず `web-application-type: none`)。
- **webconsole**: spring-boot-starter / web / security、spring-cloud-starter-gateway-server-webmvc。
- **バージョン集約**: 複数モジュールで使う依存(jspecify, graalvm js, picocli)はルート `build.gradle.kts` の `subprojects` で一元管理。Spring Boot BOM は各モジュールでインポート。
- **submodule**: `client/webconsole/frontend/vendor/make-you-chic-ui`(GitHub)。Gradle の `vendorInstall`/`vendorBuild` でビルドしてから frontend をビルドする。

## 循環依存

なし(コンパイル依存は demo → lib の一方向のみ)。
