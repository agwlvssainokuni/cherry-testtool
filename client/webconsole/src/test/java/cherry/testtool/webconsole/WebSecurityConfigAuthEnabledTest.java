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
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.any;
import static com.github.tomakehurst.wiremock.client.WireMock.anyRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@code cherry.testtool.web.auth.users}が設定されている場合、
 * {@link WebSecurityConfig}がBasic認証を有効化し、認証ヘッダ無し・誤ったパスワードを拒否、
 * 正しい認証情報のみを許可することを検証する。複数ユーザーを登録し、いずれの認証情報でも
 * アクセスできることも合わせて検証する。
 * <p>
 * {@code /testtool/**}(backendへの転送対象)も認証の対象であり、認証を通過したリクエストだけが
 * backend(WireMockのダミー)へ転送されることも検証する。
 */
@SpringBootTest(properties = {
        "cherry.testtool.web.auth.users[0].username=testuser",
        "cherry.testtool.web.auth.users[0].password=testpass",
        "cherry.testtool.web.auth.users[1].username=seconduser",
        "cherry.testtool.web.auth.users[1].password=secondpass",
})
@AutoConfigureMockMvc
class WebSecurityConfigAuthEnabledTest {

    /**
     * {@code /testtool/**}の転送先となるダミーのbackend(ランダムポート)。
     * 平文HTTP/2の無効化理由は{@link GatewayRouteConfigTest}を参照。
     */
    private static final WireMockServer BACKEND = startBackend();

    @Autowired
    private MockMvc mockMvc;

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
    void testTesttoolPath_NoAuthHeader_Returns401() throws Exception {
        mockMvc.perform(post("/testtool/invoker/invoke"))
                .andExpect(status().isUnauthorized());

        BACKEND.verify(0, anyRequestedFor(anyUrl()));
    }

    @Test
    void testTesttoolPath_CorrectCredentials_ForwardedToBackend() throws Exception {
        mockMvc.perform(post("/testtool/invoker/invoke")
                        .header("Authorization", basicAuthHeader("testuser", "testpass")))
                .andExpect(status().isOk())
                .andExpect(content().string("--- ok\n"));

        BACKEND.verify(1, postRequestedFor(urlPathEqualTo("/testtool/invoker/invoke")));
    }

    @Test
    void testNoAuthHeader_Returns401() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCorrectCredentials_ReturnsOk() throws Exception {
        mockMvc.perform(get("/").header("Authorization", basicAuthHeader("testuser", "testpass")))
                .andExpect(status().isOk());
    }

    @Test
    void testSecondUserCredentials_ReturnsOk() throws Exception {
        mockMvc.perform(get("/").header("Authorization", basicAuthHeader("seconduser", "secondpass")))
                .andExpect(status().isOk());
    }

    @Test
    void testWrongPassword_Returns401() throws Exception {
        mockMvc.perform(get("/").header("Authorization", basicAuthHeader("testuser", "wrongpass")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testUnknownUser_Returns401() throws Exception {
        mockMvc.perform(get("/").header("Authorization", basicAuthHeader("nosuchuser", "testpass")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testOtherUsersPassword_Returns401() throws Exception {
        mockMvc.perform(get("/").header("Authorization", basicAuthHeader("testuser", "secondpass")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testUnauthorized_ReturnsWwwAuthenticateBasic() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Basic ")));
        mockMvc.perform(get("/").header("Authorization", basicAuthHeader("testuser", "wrongpass")))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Basic ")));
    }

    /**
     * STATELESSのため、認証に成功してもセッションを作らず、{@code JSESSIONID}のCookieも発行しない。
     */
    @Test
    void testAuthenticated_NoSessionCreated() throws Exception {
        var result = mockMvc.perform(get("/").header("Authorization", basicAuthHeader("testuser", "testpass")))
                .andExpect(status().isOk())
                .andExpect(cookie().doesNotExist("JSESSIONID"))
                .andExpect(header().doesNotExist("Set-Cookie"))
                .andReturn();

        assertThat(result.getRequest().getSession(false), is(nullValue()));
    }

    @Test
    void testAuthenticatedTesttoolPath_NoSessionCreated() throws Exception {
        var result = mockMvc.perform(post("/testtool/invoker/invoke")
                        .header("Authorization", basicAuthHeader("seconduser", "secondpass")))
                .andExpect(status().isOk())
                .andExpect(cookie().doesNotExist("JSESSIONID"))
                .andExpect(header().doesNotExist("Set-Cookie"))
                .andReturn();

        assertThat(result.getRequest().getSession(false), is(nullValue()));
    }

    private String basicAuthHeader(String username, String password) {
        var credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

}
