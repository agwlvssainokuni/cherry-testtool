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

package cherry.testtool.cli.command;

import cherry.testtool.cli.service.InvokeService;
import cherry.testtool.cli.service.StubConfigService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import picocli.CommandLine;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import static cherry.testtool.cli.command.InvokeCommandTest.batchResult;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.sameInstance;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link RootCommand#effectiveHeaders()}(FR10.5)と、Picocliの{@link CommandLine}を通したコマンドライン解析
 * (サブコマンド未指定時のUsage、{@code --url}の既定値、共通オプションの{@code scope = INHERIT})を検証する。
 * <p>
 * コマンドライン解析のテストはSpringコンテキストを起動せず、モックのサービスを渡す{@link TestCommandFactory}を使う。
 */
@ExtendWith(MockitoExtension.class)
class RootCommandTest {

    @Mock
    private InvokeService invokeService;

    @Mock
    private StubConfigService stubConfigService;

    @Test
    void testEffectiveHeaders_ApiKeyNotConfigured_ReturnsHeadersAsIs() {
        var rootCommand = new RootCommand();
        rootCommand.headers = List.of("X-Foo: bar");
        rootCommand.apiKey = null;

        assertThat(rootCommand.effectiveHeaders(), sameInstance(rootCommand.headers));
    }

    @Test
    void testEffectiveHeaders_ApiKeyBlank_ReturnsHeadersAsIs() {
        var rootCommand = new RootCommand();
        rootCommand.headers = List.of("X-Foo: bar");
        rootCommand.apiKey = "";

        assertThat(rootCommand.effectiveHeaders(), sameInstance(rootCommand.headers));
    }

    @Test
    void testEffectiveHeaders_ApiKeyConfigured_AppendsApiKeyHeader() {
        var rootCommand = new RootCommand();
        rootCommand.headers = List.of("X-Foo: bar");
        rootCommand.apiKey = "secret-key";
        rootCommand.apiKeyHeader = "X-Cherry-Testtool-Api-Key";

        assertThat(rootCommand.effectiveHeaders(), contains("X-Foo: bar", "X-Cherry-Testtool-Api-Key: secret-key"));
    }

    @Test
    void testEffectiveHeaders_ApiKeyConfiguredWithNoExplicitHeaders_ReturnsApiKeyHeaderOnly() {
        var rootCommand = new RootCommand();
        rootCommand.headers = List.of();
        rootCommand.apiKey = "secret-key";
        rootCommand.apiKeyHeader = "X-Cherry-Testtool-Api-Key";

        assertThat(rootCommand.effectiveHeaders(), contains("X-Cherry-Testtool-Api-Key: secret-key"));
        assertThat(rootCommand.headers, is(List.of()));
    }

    @Test
    void testEffectiveHeaders_ApiKeyWhitespaceOnly_ReturnsHeadersAsIs() {
        var rootCommand = new RootCommand();
        rootCommand.headers = List.of("X-Foo: bar");
        rootCommand.apiKey = "  \t ";

        assertThat(rootCommand.effectiveHeaders(), sameInstance(rootCommand.headers));
    }

    @Test
    void testEffectiveHeaders_ApiKeyHeaderNameChanged_UsesConfiguredName() {
        var rootCommand = new RootCommand();
        rootCommand.headers = List.of("X-Foo: bar");
        rootCommand.apiKey = "secret-key";
        rootCommand.apiKeyHeader = "X-Custom-Api-Key";

        var headers = rootCommand.effectiveHeaders();

        assertThat(headers, contains("X-Foo: bar", "X-Custom-Api-Key: secret-key"));
        assertThat(headers, not(contains("X-Foo: bar", "X-Cherry-Testtool-Api-Key: secret-key")));
    }

    @Test
    void testExecute_NoSubcommand_PrintsUsageToStderr_ExitCodeUsage() {
        var stderr = new ByteArrayOutputStream();
        var exitCode = executeCapturingStderr(stderr);

        assertThat(exitCode, is(CommandLine.ExitCode.USAGE));
        assertThat(exitCode, is(2));
        assertThat(stderr.toString(StandardCharsets.UTF_8), containsString("Usage: cherry-testtool-cli"));
        assertThat(stderr.toString(StandardCharsets.UTF_8), containsString("invoke"));
        assertThat(stderr.toString(StandardCharsets.UTF_8), containsString("stubconfig"));
        verifyNoInteractions(invokeService, stubConfigService);
    }

    @Test
    void testExecute_StubconfigWithoutSubcommand_PrintsUsageToStderr_ExitCodeUsage() {
        var stderr = new ByteArrayOutputStream();
        var exitCode = executeCapturingStderr(stderr, "stubconfig");

        assertThat(exitCode, is(2));
        assertThat(stderr.toString(StandardCharsets.UTF_8), containsString("Usage: cherry-testtool-cli stubconfig"));
        assertThat(stderr.toString(StandardCharsets.UTF_8), containsString("register"));
        assertThat(stderr.toString(StandardCharsets.UTF_8), containsString("clear"));
        assertThat(stderr.toString(StandardCharsets.UTF_8), containsString("show"));
        verifyNoInteractions(invokeService, stubConfigService);
    }

    @Test
    void testExecute_UrlOmitted_DefaultsToLocalhost8080() {
        when(invokeService.invokeAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 0));
        var rootCommand = new RootCommand();

        new CommandLine(rootCommand, new TestCommandFactory(invokeService, stubConfigService)).execute("invoke", "scripts");

        assertThat(rootCommand.baseUrl, is(URI.create("http://localhost:8080")));
        verify(invokeService).invokeAll(URI.create("http://localhost:8080"), List.of(Path.of("scripts")), null, List.of());
    }

    @Test
    void testExecute_CommonOptionsAfterSubcommand_ReflectedInService() {
        when(invokeService.invokeAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 0));
        var rootCommand = new RootCommand();

        var exitCode = new CommandLine(rootCommand, new TestCommandFactory(invokeService, stubConfigService)).execute(
                "invoke", "--url", "http://example.com:9999", "--basic-auth", "user:pass", "--header", "X-One: 1", "scripts");

        assertThat(exitCode, is(0));
        verify(invokeService).invokeAll(URI.create("http://example.com:9999"), List.of(Path.of("scripts")), "user:pass",
                List.of("X-One: 1"));
    }

    @Test
    void testExecute_CommonOptionsAfterNestedSubcommand_ReflectedInService() {
        when(stubConfigService.registerAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 0));
        var rootCommand = new RootCommand();

        var exitCode = new CommandLine(rootCommand, new TestCommandFactory(invokeService, stubConfigService)).execute(
                "stubconfig", "register", "--url", "http://example.com:9999", "--basic-auth", "user:pass",
                "--header", "X-One: 1", "stubs");

        assertThat(exitCode, is(0));
        verify(stubConfigService).registerAll(URI.create("http://example.com:9999"), List.of(Path.of("stubs")), "user:pass",
                List.of("X-One: 1"));
    }

    /**
     * {@link RootCommand}・{@link StubConfigCommand}はUsageを{@code System.err}へ直接出力するため、
     * {@code System.err}を差し替えて実行し、{@code finally}で元に戻す。
     */
    private int executeCapturingStderr(ByteArrayOutputStream stderr, String... args) {
        var original = System.err;
        System.setErr(new PrintStream(stderr, true, StandardCharsets.UTF_8));
        try {
            return new CommandLine(new RootCommand(), new TestCommandFactory(invokeService, stubConfigService)).execute(args);
        } finally {
            System.setErr(original);
        }
    }

}
