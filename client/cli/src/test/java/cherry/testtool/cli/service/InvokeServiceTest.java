/*
 * Copyright 2023,2026 agwlvssainokuni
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

package cherry.testtool.cli.service;

import cherry.testtool.cli.client.ApiClientConfig;
import cherry.testtool.cli.client.ApiClientFactory;
import cherry.testtool.cli.client.TesttoolApiClient;
import cherry.testtool.cli.scan.ScriptFileScanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.RequestMatcher;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ConnectException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * {@link InvokeService#invokeAll}の、1件失敗しても処理を継続し{@link BatchResult}へ集計する挙動(BR4)を検証する。
 * <p>
 * {@link TesttoolApiClient}は{@link ApiClientConfig}と同じ組立て({@code RestClient} → {@code RestClientAdapter} →
 * {@code HttpServiceProxyFactory})で実体を生成し、{@code RestClient}を{@link MockRestServiceServer}へ結び付ける
 * (Mockitoで{@code TesttoolApiClient}自体をモックすると、{@code @RequestParam}/{@code @RequestHeader}の
 * マッピングを検証できないため)。
 * <p>
 * 送信内容は{@link StubConfigServiceTest}と同様、リクエストURIのクエリパラメータをデコードして照合する。
 * 複数ディレクトリ・methodIndex不正などのファイル構成は、既存のテスト用リソースを変えずに{@link TempDir}で作る。
 */
@ExtendWith(MockitoExtension.class)
class InvokeServiceTest {

    private static final String BASE_URL = "http://localhost:8080";

    private static final String INVOKE_URL = BASE_URL + "/testtool/invoker/invoke";

    private static final String CLASS_NAME = "cherry.testtool.demo.SampleService";

    @Mock
    private ApiClientFactory apiClientFactory;

    private final ScriptFileScanner scanner = new ScriptFileScanner();

    private MockRestServiceServer server;

    private InvokeService invokeService;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        var adapter = RestClientAdapter.create(builder.build());
        var client = HttpServiceProxyFactory.builder().exchangeAdapter(adapter).build().createClient(TesttoolApiClient.class);
        // ディレクトリ不在のテストではクライアント生成前に失敗するため、lenientで登録する。
        lenient().when(apiClientFactory.create(any())).thenReturn(client);
        invokeService = new InvokeService(scanner, apiClientFactory);
    }

    /**
     * リクエストURIのクエリパラメータ{@code name}が、デコード後に{@code expected}の1件のみであることを照合する。
     */
    private static RequestMatcher decodedQueryParam(String name, String expected) {
        return request -> {
            var values = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().get(name);
            assertThat("query parameter " + name, values == null ? null : values.stream()
                    .map(v -> v == null ? "" : URLDecoder.decode(v, StandardCharsets.UTF_8)).toList(),
                    is(List.of(expected)));
        };
    }

    private Path resourceRoot() throws IOException {
        return Path.of(new ClassPathResource("invokeservice").getFile().toURI());
    }

    private static Path writeScript(Path root, String className, String fileName, String content) throws IOException {
        var classDir = Files.createDirectories(root.resolve(className));
        return Files.writeString(classDir.resolve(fileName), content);
    }

    @Test
    void testInvokeAll_ContinuesAfterFailure_AggregatesBatchResult() throws Exception {
        server.expect(requestTo(startsWith("http://localhost:8080/testtool/invoker/invoke")))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("ok", MediaType.TEXT_PLAIN));
        server.expect(requestTo(startsWith("http://localhost:8080/testtool/invoker/invoke")))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        var dir = Path.of(new ClassPathResource("invokeservice/cherry.testtool.demo.SampleService").getFile().toURI());
        var result = invokeService.invokeAll(URI.create("http://localhost:8080"), List.of(dir.getParent()), null, List.of());

        assertThat(result.results(), is(hasSize(2)));
        assertThat(result.failureCount(), is(1));
        server.verify();
    }

    @Test
    void testInvokeAll_SendsParametersFromFileNameAndContent() throws Exception {
        var root = resourceRoot();
        var classDir = root.resolve(CLASS_NAME);
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(method(HttpMethod.POST))
                .andExpect(decodedQueryParam("className", CLASS_NAME))
                .andExpect(decodedQueryParam("methodName", "a"))
                .andExpect(decodedQueryParam("methodIndex", "0"))
                .andExpect(decodedQueryParam("script", Files.readString(classDir.resolve("a.js"))))
                .andExpect(decodedQueryParam("engine", ""))
                .andRespond(withSuccess("ok-a", MediaType.TEXT_PLAIN));
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(method(HttpMethod.POST))
                .andExpect(decodedQueryParam("className", CLASS_NAME))
                .andExpect(decodedQueryParam("methodName", "b"))
                .andExpect(decodedQueryParam("methodIndex", "0"))
                .andExpect(decodedQueryParam("script", Files.readString(classDir.resolve("b.js"))))
                .andExpect(decodedQueryParam("engine", ""))
                .andRespond(withSuccess("ok-b", MediaType.TEXT_PLAIN));

        var result = invokeService.invokeAll(URI.create(BASE_URL), List.of(root), null, List.of());

        assertThat(Files.readString(classDir.resolve("a.js")), is("[1,2]\n"));
        assertThat(result.failureCount(), is(0));
        server.verify();
    }

    @Test
    void testInvokeAll_NumericSuffix_SentAsMethodIndex(@TempDir Path tempDir) throws Exception {
        writeScript(tempDir, CLASS_NAME, "toBeInvoked.2.js", "[5,6]");
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(decodedQueryParam("methodName", "toBeInvoked"))
                .andExpect(decodedQueryParam("methodIndex", "2"))
                .andExpect(decodedQueryParam("script", "[5,6]"))
                .andRespond(withSuccess("ok", MediaType.TEXT_PLAIN));

        var result = invokeService.invokeAll(URI.create(BASE_URL), List.of(tempDir), null, List.of());

        assertThat(result.failureCount(), is(0));
        server.verify();
    }

    @Test
    void testInvokeAll_BasicAuthAndHeaders_SentWithRequest() throws Exception {
        var expectedAuth = "Basic " + Base64.getEncoder().encodeToString("user:pass".getBytes(StandardCharsets.UTF_8));
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(header("Authorization", expectedAuth))
                .andExpect(header("X-Foo", "bar"))
                .andExpect(header("X-Cherry-Testtool-Api-Key", "dummy-api-key"))
                .andRespond(withSuccess("ok", MediaType.TEXT_PLAIN));
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(header("Authorization", expectedAuth))
                .andExpect(header("X-Foo", "bar"))
                .andExpect(header("X-Cherry-Testtool-Api-Key", "dummy-api-key"))
                .andRespond(withSuccess("ok", MediaType.TEXT_PLAIN));

        var result = invokeService.invokeAll(URI.create(BASE_URL), List.of(resourceRoot()), "user:pass",
                List.of("X-Foo: bar", "X-Cherry-Testtool-Api-Key: dummy-api-key"));

        assertThat(result.failureCount(), is(0));
        server.verify();
    }

    @Test
    void testInvokeAll_InvalidMethodIndex_NotCalled_RecordedAsFailure(@TempDir Path tempDir) throws Exception {
        var badFile = writeScript(tempDir, CLASS_NAME, "name.bad.js", "[1,2]");
        writeScript(tempDir, CLASS_NAME, "name.js", "[3,4]");
        // name.bad.jsはAPIを呼ばないため、期待するリクエストはname.jsの1件のみ。
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(decodedQueryParam("methodName", "name"))
                .andExpect(decodedQueryParam("methodIndex", "0"))
                .andExpect(decodedQueryParam("script", "[3,4]"))
                .andRespond(withSuccess("ok", MediaType.TEXT_PLAIN));

        var result = invokeService.invokeAll(URI.create(BASE_URL), List.of(tempDir), null, List.of());

        assertThat(result.results(), hasSize(2));
        assertThat(result.failureCount(), is(1));
        var bad = result.results().getFirst();
        assertThat(bad.entry().filePath(), is(badFile));
        assertThat(bad.success(), is(false));
        assertThat(bad.output(), is("invalid methodIndex in file name: " + badFile));
        assertThat(result.results().get(1).success(), is(true));
        server.verify();
    }

    @Test
    void testInvokeAll_ConnectionError_RecordedAsFailure_ContinuesToNextFile() throws Exception {
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(decodedQueryParam("methodName", "a"))
                .andRespond(withException(new ConnectException("Connection refused")));
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(decodedQueryParam("methodName", "b"))
                .andRespond(withSuccess("ok-b", MediaType.TEXT_PLAIN));

        var result = invokeService.invokeAll(URI.create(BASE_URL), List.of(resourceRoot()), null, List.of());

        assertThat(result.results(), hasSize(2));
        assertThat(result.failureCount(), is(1));
        var first = result.results().getFirst();
        assertThat(first.entry().methodName(), is("a"));
        assertThat(first.success(), is(false));
        assertThat(first.output(), containsString("Connection refused"));
        var second = result.results().get(1);
        assertThat(second.entry().methodName(), is("b"));
        assertThat(second.success(), is(true));
        assertThat(second.output(), is("ok-b"));
        server.verify();
    }

    @Test
    void testInvokeAll_DirectoryNotFound_ThrowsBeforeAnyRequest() throws Exception {
        var existing = resourceRoot();
        var missing = existing.resolve("not-exist");

        var ex = assertThrows(IllegalArgumentException.class, () ->
                invokeService.invokeAll(URI.create(BASE_URL), List.of(existing, missing), null, List.of()));

        assertThat(ex.getMessage(), is("directory not found: " + missing));
        // 存在するディレクトリが先にあっても、API呼出しは1件も行わない(期待リクエストなしでverifyが通る)。
        server.verify();
    }

    @Test
    void testInvokeAll_MultipleDirectories_AllFilesProcessed(@TempDir Path tempDir) throws Exception {
        var dir1 = Files.createDirectory(tempDir.resolve("dir1"));
        var dir2 = Files.createDirectory(tempDir.resolve("dir2"));
        writeScript(dir1, "example.First", "first.js", "1");
        writeScript(dir2, "example.Second", "second.js", "2");
        writeScript(dir2, "example.Second", "third.js", "3");
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(decodedQueryParam("className", "example.First"))
                .andExpect(decodedQueryParam("methodName", "first"))
                .andRespond(withSuccess("ok-1", MediaType.TEXT_PLAIN));
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(decodedQueryParam("className", "example.Second"))
                .andExpect(decodedQueryParam("methodName", "second"))
                .andRespond(withSuccess("ok-2", MediaType.TEXT_PLAIN));
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(decodedQueryParam("className", "example.Second"))
                .andExpect(decodedQueryParam("methodName", "third"))
                .andRespond(withSuccess("ok-3", MediaType.TEXT_PLAIN));

        var result = invokeService.invokeAll(URI.create(BASE_URL), List.of(dir1, dir2), null, List.of());

        assertThat(result.results(), hasSize(3));
        assertThat(result.results().stream().map(r -> r.entry().methodName()).toList(), is(List.of("first", "second", "third")));
        assertThat(result.failureCount(), is(0));
        server.verify();
    }

    @Test
    void testInvokeAll_ResultRecordsSuccessAndFailurePerFileWithOutput() throws Exception {
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(decodedQueryParam("methodName", "a"))
                .andRespond(withSuccess("--- result-a\n", MediaType.TEXT_PLAIN));
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andExpect(decodedQueryParam("methodName", "b"))
                .andRespond(withServerError());

        var root = resourceRoot();
        var result = invokeService.invokeAll(URI.create(BASE_URL), List.of(root), null, List.of());

        var first = result.results().getFirst();
        assertThat(first.entry().filePath(), is(root.resolve(CLASS_NAME).resolve("a.js")));
        assertThat(first.success(), is(true));
        assertThat(first.output(), is("--- result-a\n"));
        var second = result.results().get(1);
        assertThat(second.entry().filePath(), is(root.resolve(CLASS_NAME).resolve("b.js")));
        assertThat(second.success(), is(false));
        assertThat(second.output(), containsString("500"));
        server.verify();
    }

    @Test
    void testInvokeAll_PrintsProgressToStdout() throws Exception {
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andRespond(withSuccess("response-a", MediaType.TEXT_PLAIN));
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andRespond(withSuccess("response-b", MediaType.TEXT_PLAIN));
        var root = resourceRoot();

        var out = new ByteArrayOutputStream();
        var original = System.out;
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        try {
            invokeService.invokeAll(URI.create(BASE_URL), List.of(root), null, List.of());
        } finally {
            System.setOut(original);
        }

        var ls = System.lineSeparator();
        var expected = "PROCESSING " + root + ls
                + root.resolve(CLASS_NAME).resolve("a.js") + ls
                + "  " + CLASS_NAME + ls
                + "  a 0" + ls
                + "response-a" + ls
                + root.resolve(CLASS_NAME).resolve("b.js") + ls
                + "  " + CLASS_NAME + ls
                + "  b 0" + ls
                + "response-b" + ls;
        assertThat(out.toString(StandardCharsets.UTF_8), is(expected));
        server.verify();
    }

    /**
     * lib は呼出し先の例外を HTTP 200 の例外情報YAMLで返す。cli はこれを成功として数える(今の挙動の固定)。
     */
    @Test
    void testInvokeAll_Http200WithExceptionYaml_CountedAsSuccess(@TempDir Path tempDir) throws Exception {
        writeScript(tempDir, CLASS_NAME, "toBeInvoked.js", "[1,2]");
        var exceptionYaml = "--- !!java.lang.reflect.InvocationTargetException\n"
                + "type: java.lang.reflect.InvocationTargetException\n"
                + "cause:\n  type: java.lang.IllegalStateException\n  message: failure in callee\n";
        server.expect(requestTo(startsWith(INVOKE_URL)))
                .andRespond(withSuccess(exceptionYaml, MediaType.TEXT_PLAIN));

        var result = invokeService.invokeAll(URI.create(BASE_URL), List.of(tempDir), null, List.of());

        assertThat(result.failureCount(), is(0));
        assertThat(result.results().getFirst().success(), is(true));
        assertThat(result.results().getFirst().output(), is(exceptionYaml));
        server.verify();
    }

}
