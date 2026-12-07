/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cherry.testtool.webconsole;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

/**
 * backendが停止している(接続先のポートで誰も待ち受けていない)場合に、webconsoleがクライアントへ返す応答を、
 * 組込みサーバ(ランダムポート)を起動して確認する。今の挙動をそのまま期待値として固定する。
 * <p>
 * gatewayは接続エラーを応答に変換せず例外を送出し({@link GatewayRouteConfigTest.BackendDown}を参照)、
 * Spring Bootの既定のエラー処理(/errorへのディスパッチ)により、500とJSONのエラー本文が返る。
 * {@code MockMvc}ではこのエラー処理が行われないため、実際のHTTPリクエストで確認する。
 * <p>
 * 認証ユーザーは未設定(認証なし)。
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class GatewayRouteConfigBackendDownTest {

    private static final String UNUSED_BACKEND_URI = "http://localhost:" + findUnusedPort();

    /**
     * 接続エラーは即座に返る想定。接続待ちで長時間止まらないことの確認に使う上限。
     */
    private static final Duration MAX_WAIT = Duration.ofSeconds(10);

    @Value("${local.server.port}")
    private int port;

    private HttpClient client;

    @DynamicPropertySource
    static void unusedBackendProperties(DynamicPropertyRegistry registry) {
        registry.add("backend.uri", () -> UNUSED_BACKEND_URI);
    }

    private static int findUnusedPort() {
        try (var socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @BeforeEach
    void setUpClient() {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .version(HttpClient.Version.HTTP_1_1)
                .build();
    }

    @AfterEach
    void closeClient() {
        client.close();
    }

    private HttpResponse<String> postToWebconsole(String path) {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .timeout(MAX_WAIT)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        return assertTimeoutPreemptively(MAX_WAIT, () -> client.send(request, HttpResponse.BodyHandlers.ofString()));
    }

    @Test
    void testBackendDown_Returns500WithJsonErrorBody() {
        var response = postToWebconsole("/testtool/invoker/invoke");

        assertThat(response.statusCode(), is(500));
        assertThat(response.headers().firstValue("Content-Type"), is(Optional.of("application/json")));
        assertThat(response.body(), startsWith("{\"timestamp\":"));
        assertThat(response.body(), containsString("\"status\":500"));
        assertThat(response.body(), containsString("\"error\":\"Internal Server Error\""));
        assertThat(response.body(), containsString("\"path\":\"/testtool/invoker/invoke\""));
    }

    @Test
    void testBackendDown_ErrorDetailsNotExposed() {
        var response = postToWebconsole("/testtool/stubconfig/list");

        assertThat(response.statusCode(), is(500));
        assertThat(response.body(), containsString("\"path\":\"/testtool/stubconfig/list\""));
        // 例外の型・メッセージや接続先(backend.uri)は本文に含まれない。
        assertThat(response.body(), not(containsString("Exception")));
        assertThat(response.body(), not(containsString("Connection refused")));
        assertThat(response.body(), not(containsString(UNUSED_BACKEND_URI)));
    }

    /**
     * gatewayのセキュリティヘッダ付与は、backendの応答を受けた後の処理のため、接続エラー時は付かない(今の挙動の固定)。
     * 応答に付くのはSpring Securityの既定のヘッダ({@code X-Xss-Protection: 0}等)。
     */
    @Test
    void testBackendDown_GatewaySecurityHeadersNotApplied() {
        var response = postToWebconsole("/testtool/invoker/invoke");

        assertThat(response.statusCode(), is(500));
        assertThat(response.headers().firstValue("Referrer-Policy"), is(Optional.empty()));
        assertThat(response.headers().firstValue("X-Download-Options"), is(Optional.empty()));
        assertThat(response.headers().firstValue("X-Permitted-Cross-Domain-Policies"), is(Optional.empty()));
        assertThat(response.headers().allValues("X-Xss-Protection"), is(List.of("0")));
        assertThat(response.headers().allValues("X-Frame-Options"), is(List.of("DENY")));
        assertThat(response.headers().allValues("X-Content-Type-Options"), is(List.of("nosniff")));
    }

}
