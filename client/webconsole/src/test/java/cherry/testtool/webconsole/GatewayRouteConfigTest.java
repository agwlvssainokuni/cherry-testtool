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

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.verification.LoggedRequest;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ConnectException;
import java.net.ServerSocket;
import java.time.Duration;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.any;
import static com.github.tomakehurst.wiremock.client.WireMock.anyRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link GatewayRouteConfig}のルート定義を、WireMockで起動したダミーのbackend(ランダムポート)に
 * 向けて検証する。{@code /testtool/**}のみが転送されること、セキュリティヘッダの付与、
 * {@code Vary}ヘッダの重複排除、APIキーヘッダの付与(未設定時は付与しない)を確認する。
 * <p>
 * 認証ユーザーは未設定(認証なし)。APIキーの有無で定義が変わるため、APIキー設定時の検証は
 * {@link ApiKeyConfigured}に分ける。
 */
@SpringBootTest
@AutoConfigureMockMvc
class GatewayRouteConfigTest {

    private static final String API_KEY_HEADER = "X-Cherry-Testtool-Api-Key";

    private static final WireMockServer BACKEND = startBackend();

    @Autowired
    private MockMvc mockMvc;

    /**
     * ダミーのbackendをランダムポートで起動する。
     * <p>
     * gatewayのHTTPクライアント(JDK HttpClient)は平文HTTP/2(h2c)へのアップグレードを試みるが、
     * WireMock(Jetty)のh2c応答との組合せでストリームがリセットされる(RST_STREAM)ため、
     * WireMock側の平文HTTP/2を無効化してHTTP/1.1で応答させる(h2c無効が既定のSpring Bootアプリと同じ条件)。
     */
    private static WireMockServer startBackend() {
        var server = new WireMockServer(options().dynamicPort().http2PlainDisabled(true));
        server.start();
        return server;
    }

    @DynamicPropertySource
    static void backendProperties(DynamicPropertyRegistry registry) {
        registry.add("backend.uri", BACKEND::baseUrl);
    }

    @AfterAll
    static void stopBackend() {
        BACKEND.stop();
    }

    @BeforeEach
    void resetBackend() {
        BACKEND.resetAll();
        BACKEND.stubFor(any(urlPathMatching("/testtool/.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "text/plain")
                        .withBody("--- ok\n")));
    }

    @Test
    void testTesttoolPath_ForwardedToBackend() throws Exception {
        mockMvc.perform(post("/testtool/invoker/invoke").param("className", "Foo"))
                .andExpect(status().isOk())
                .andExpect(content().string("--- ok\n"));

        BACKEND.verify(1, postRequestedFor(urlPathEqualTo("/testtool/invoker/invoke"))
                .withQueryParam("className", equalTo("Foo")));
    }

    @Test
    void testTesttoolPath_BackendStatusReturnedAsIs() throws Exception {
        BACKEND.stubFor(any(urlPathEqualTo("/testtool/stubconfig/get"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "text/plain")
                        .withBody("not found")));

        mockMvc.perform(post("/testtool/stubconfig/get"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("not found"));
    }

    @Test
    void testOtherPath_NotForwarded() throws Exception {
        mockMvc.perform(get("/"));
        mockMvc.perform(get("/other/path"));
        mockMvc.perform(get("/testtoolx/invoke"));

        BACKEND.verify(0, anyRequestedFor(anyUrl()));
    }

    @Test
    void testApiKeyNotConfigured_NoApiKeyHeader() throws Exception {
        mockMvc.perform(post("/testtool/invoker/invoke"))
                .andExpect(status().isOk());

        BACKEND.verify(1, postRequestedFor(urlPathEqualTo("/testtool/invoker/invoke"))
                .withoutHeader(API_KEY_HEADER));
    }

    @Test
    void testSecurityHeaders_Added() throws Exception {
        mockMvc.perform(post("/testtool/invoker/invoke"))
                .andExpect(status().isOk())
                .andExpect(header().stringValues("X-Xss-Protection", "1; mode=block"))
                .andExpect(header().stringValues("Strict-Transport-Security", "max-age=631138519"))
                .andExpect(header().stringValues("X-Frame-Options", "DENY"))
                .andExpect(header().stringValues("X-Content-Type-Options", "nosniff"))
                .andExpect(header().stringValues("Referrer-Policy", "no-referrer"))
                .andExpect(header().stringValues("X-Download-Options", "noopen"))
                .andExpect(header().stringValues("X-Permitted-Cross-Domain-Policies", "none"));
    }

    @Test
    void testVaryHeader_Deduplicated() throws Exception {
        BACKEND.stubFor(any(urlPathEqualTo("/testtool/stubconfig/list"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withHeader("Vary", "Origin", "Origin", "Accept-Encoding", "Origin")
                        .withBody("[]")));

        mockMvc.perform(post("/testtool/stubconfig/list"))
                .andExpect(status().isOk())
                .andExpect(header().stringValues("Vary", "Origin", "Accept-Encoding"));
    }

    /**
     * {@code cherry.testtool.web.api-key}を設定した場合の検証。
     */
    @Nested
    @TestPropertySource(properties = "cherry.testtool.web.api-key=test-api-key")
    class ApiKeyConfigured {

        @Test
        void testApiKeyHeader_Added() throws Exception {
            mockMvc.perform(post("/testtool/invoker/invoke"))
                    .andExpect(status().isOk());

            assertEquals(List.of("test-api-key"), receivedApiKeyHeaderValues());
        }

        @Test
        void testApiKeyHeader_ClientValueOverwritten() throws Exception {
            mockMvc.perform(post("/testtool/invoker/invoke").header(API_KEY_HEADER, "client-supplied-key"))
                    .andExpect(status().isOk());

            assertEquals(List.of("test-api-key"), receivedApiKeyHeaderValues());
        }

        private List<String> receivedApiKeyHeaderValues() {
            List<LoggedRequest> requests = BACKEND.findAll(postRequestedFor(urlPathEqualTo("/testtool/invoker/invoke")));
            assertEquals(1, requests.size());
            var header = requests.getFirst().getHeaders().getHeader(API_KEY_HEADER);
            assertFalse(header == null || !header.isPresent(), "API key header is not sent to backend");
            return header.values();
        }
    }

    /**
     * {@code cherry.testtool.web.api-key-header}でAPIキーのヘッダ名を変更した場合の検証。
     */
    @Nested
    @TestPropertySource(properties = {
            "cherry.testtool.web.api-key=test-api-key",
            "cherry.testtool.web.api-key-header=" + ApiKeyHeaderRenamed.RENAMED_HEADER,
    })
    class ApiKeyHeaderRenamed {

        static final String RENAMED_HEADER = "X-Custom-Api-Key";

        @Test
        void testApiKeyHeader_SentWithConfiguredName_DefaultNameNotSent() throws Exception {
            mockMvc.perform(post("/testtool/invoker/invoke"))
                    .andExpect(status().isOk());

            BACKEND.verify(1, postRequestedFor(urlPathEqualTo("/testtool/invoker/invoke"))
                    .withHeader(RENAMED_HEADER, equalTo("test-api-key"))
                    .withoutHeader(API_KEY_HEADER));
        }

        @Test
        void testApiKeyHeader_ClientValueForRenamedHeaderOverwritten() throws Exception {
            mockMvc.perform(post("/testtool/invoker/invoke").header(RENAMED_HEADER, "client-supplied-key"))
                    .andExpect(status().isOk());

            List<LoggedRequest> requests = BACKEND.findAll(postRequestedFor(urlPathEqualTo("/testtool/invoker/invoke")));
            assertEquals(1, requests.size());
            assertEquals(List.of("test-api-key"), requests.getFirst().getHeaders().getHeader(RENAMED_HEADER).values());
            assertFalse(requests.getFirst().getHeaders().getHeader(API_KEY_HEADER).isPresent());
        }
    }

    /**
     * backendが停止している(接続先のポートで誰も待ち受けていない)場合の検証。今の挙動をそのまま期待値として固定する。
     * <p>
     * 外側の{@code backend.uri}(WireMock)を、このネストクラスの{@link DynamicPropertySource}で
     * 使われていないポートへ向け直す。
     * <p>
     * gatewayは接続エラーを応答に変換せず、{@code ResourceAccessException}({@code ConnectException}が原因)を
     * そのまま送出する。{@code MockMvc}はサーブレットコンテナのエラー処理(/errorへのディスパッチ)を行わないため、
     * ここでは例外の連鎖を確認する。実際のHTTPステータスは、組込みサーバを起動する
     * {@link GatewayRouteConfigBackendDownTest}で確認する。
     */
    @Nested
    class BackendDown {

        private static final String UNUSED_BACKEND_URI = "http://localhost:" + findUnusedPort();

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

        @Test
        void testBackendDown_ConnectionErrorPropagated_WithoutLongWait() {
            var ex = assertTimeoutPreemptively(Duration.ofSeconds(10), () ->
                    assertThrows(ServletException.class, () -> mockMvc.perform(post("/testtool/invoker/invoke"))));

            assertInstanceOf(ResourceAccessException.class, ex.getCause());
            assertInstanceOf(ConnectException.class, ex.getCause().getCause());
            BACKEND.verify(0, anyRequestedFor(anyUrl()));
        }
    }

}
