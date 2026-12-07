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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.any;
import static com.github.tomakehurst.wiremock.client.WireMock.anyRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link SpaFallbackResourceResolver}を、{@link WebConfig}のリソースハンドラ({@code /**})経由のHTTPリクエストで検証する。
 * SPAのルートでindex.htmlが返ること、存在する静的リソースが返ること、上位ディレクトリを指すパスで
 * 静的リソースの外のファイル(設定ファイル)が返らないこと、{@code /testtool/**}がこのリゾルバで処理されないことを確認する。
 * <p>
 * 認証ユーザーは未設定(認証なし)。{@code /testtool/**}の転送先はWireMockのダミーbackend
 * (平文HTTP/2の無効化理由は{@link GatewayRouteConfigTest}を参照)。
 */
@SpringBootTest
@AutoConfigureMockMvc
class SpaFallbackHttpTest {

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
                        .withHeader("Content-Type", "application/json")
                        .withBody("[\"from-backend\"]")));
    }

    /**
     * リソースハンドラのフォールバック先と同じ{@code classpath:/static/index.html}の内容。
     */
    private static String indexHtml() throws IOException {
        return new ClassPathResource("/static/index.html").getContentAsString(StandardCharsets.UTF_8);
    }

    /**
     * 設定ファイル({@code classpath:/application.yml})の内容。応答に含まれないことの確認に使う。
     */
    private static String applicationYml() throws IOException {
        return new ClassPathResource("/application.yml").getContentAsString(StandardCharsets.UTF_8);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/stubconfig", "/invoker", "/stubconfig/detail/1"})
    void testSpaRoute_ReturnsIndexHtml(String path) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(indexHtml()))
                // テスト用リソースのindex.html(src/test/resources/static/index.html)がクラスパス上で先に見つかる。
                .andExpect(content().string(containsString("fixture for SpaFallbackResourceResolverTest")));
    }

    @Test
    void testExistingStaticResource_ReturnedAsIs() throws Exception {
        var expected = new ClassPathResource("/static/spa-fallback-static.txt").getContentAsString(StandardCharsets.UTF_8);

        var body = mockMvc.perform(get("/spa-fallback-static.txt"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/plain"))
                .andExpect(content().string(expected))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(body, is(not(indexHtml())));
    }

    /**
     * {@code classpath:/application.yml}は静的リソース({@code classpath:/static/})の外にあるため、
     * そのパスを要求しても返らず、index.htmlにフォールバックする。
     */
    @Test
    void testConfigFileAtClasspathRoot_NotServed_FallsBackToIndexHtml() throws Exception {
        var body = mockMvc.perform(get("/application.yml"))
                .andExpect(status().isOk())
                .andExpect(content().string(indexHtml()))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(body, not(containsString("backend:")));
    }

    /**
     * 上位ディレクトリを指すパス({@code ../}、エンコード済みの{@code %2e%2e/}等)を送っても、
     * 設定ファイルの内容は返らない(今の挙動の固定)。
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "/../application.yml",
            "/%2e%2e/application.yml",
            "/%2E%2E/application.yml",
            "/..%2fapplication.yml",
            "/%2e%2e%2fapplication.yml",
            "/static/../application.yml",
            "/assets/%2e%2e/%2e%2e/application.yml",
    })
    void testParentDirectoryPath_ConfigFileNotServed(String path) throws Exception {
        var response = mockMvc.perform(get(URI.create(path)))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse();

        var body = response.getContentAsString(StandardCharsets.UTF_8);
        assertThat(body, not(containsString("backend:")));
        assertThat(body, not(containsString(applicationYml())));
    }

    @Test
    void testTesttoolPath_NotHandledBySpaFallback() throws Exception {
        var body = mockMvc.perform(get("/testtool/stubconfig/list"))
                .andExpect(status().isOk())
                .andExpect(content().string("[\"from-backend\"]"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(body, is(not(indexHtml())));
        BACKEND.verify(1, getRequestedFor(urlPathEqualTo("/testtool/stubconfig/list")));
    }

    @Test
    void testTesttoolPath_BackendNotFound_NotFallingBackToIndexHtml() throws Exception {
        BACKEND.stubFor(any(urlPathEqualTo("/testtool/no/such/api"))
                .willReturn(aResponse().withStatus(404).withBody("")));

        var body = mockMvc.perform(get("/testtool/no/such/api"))
                .andExpect(status().isNotFound())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(body, is(not(indexHtml())));
        BACKEND.verify(1, getRequestedFor(urlPathEqualTo("/testtool/no/such/api")));
    }

    @Test
    void testSpaRoute_NotForwardedToBackend() throws Exception {
        mockMvc.perform(get("/stubconfig"))
                .andExpect(status().isOk());

        BACKEND.verify(0, anyRequestedFor(anyUrl()));
    }

}
