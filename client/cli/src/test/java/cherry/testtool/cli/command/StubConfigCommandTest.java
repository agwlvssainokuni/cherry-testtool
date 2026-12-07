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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;

import static cherry.testtool.cli.command.InvokeCommandTest.batchResult;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * {@code stubconfig register}/{@code clear}/{@code show}({@link StubConfigRegisterCommand}・
 * {@link StubConfigClearCommand}・{@link StubConfigShowCommand})が、対応する{@link StubConfigService}の
 * メソッドを呼び、失敗件数に応じた終了コードを返すことを検証する。
 * <p>
 * {@link InvokeCommandTest}と同様、Springコンテキストは起動せず{@link TestCommandFactory}を使う。
 */
@ExtendWith(MockitoExtension.class)
class StubConfigCommandTest {

    private static final URI DEFAULT_URL = URI.create("http://localhost:8080");

    @Mock
    private InvokeService invokeService;

    @Mock
    private StubConfigService stubConfigService;

    private RootCommand rootCommand;

    private CommandLine commandLine;

    private StringWriter err;

    @BeforeEach
    void setUp() {
        rootCommand = new RootCommand();
        commandLine = new CommandLine(rootCommand, new TestCommandFactory(invokeService, stubConfigService));
        err = new StringWriter();
        commandLine.setErr(new PrintWriter(err));
    }

    @Test
    void testRegister_NoFailure_CallsRegisterAll_ExitCodeZero() {
        when(stubConfigService.registerAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(2, 0));

        var exitCode = commandLine.execute("stubconfig", "register", "stubs");

        assertThat(exitCode, is(0));
        verify(stubConfigService).registerAll(DEFAULT_URL, List.of(Path.of("stubs")), null, List.of());
        verifyNoMoreInteractions(stubConfigService);
        verifyNoInteractions(invokeService);
    }

    @Test
    void testRegister_Failure_ExitCodeOne() {
        when(stubConfigService.registerAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 1));

        var exitCode = commandLine.execute("stubconfig", "register", "stubs");

        assertThat(exitCode, is(1));
    }

    @Test
    void testClear_NoFailure_CallsClearAll_ExitCodeZero() {
        when(stubConfigService.clearAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 0));

        var exitCode = commandLine.execute("stubconfig", "clear", "stubs");

        assertThat(exitCode, is(0));
        verify(stubConfigService).clearAll(DEFAULT_URL, List.of(Path.of("stubs")), null, List.of());
        verifyNoMoreInteractions(stubConfigService);
    }

    @Test
    void testClear_Failure_ExitCodeOne() {
        when(stubConfigService.clearAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(0, 2));

        var exitCode = commandLine.execute("stubconfig", "clear", "stubs");

        assertThat(exitCode, is(1));
    }

    @Test
    void testShow_NoFailure_CallsShowAll_ExitCodeZero() {
        when(stubConfigService.showAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 0));

        var exitCode = commandLine.execute("stubconfig", "show", "stubs");

        assertThat(exitCode, is(0));
        verify(stubConfigService).showAll(DEFAULT_URL, List.of(Path.of("stubs")), null, List.of());
        verifyNoMoreInteractions(stubConfigService);
    }

    @Test
    void testShow_Failure_ExitCodeOne() {
        when(stubConfigService.showAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(2, 1));

        var exitCode = commandLine.execute("stubconfig", "show", "stubs");

        assertThat(exitCode, is(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"register", "clear", "show"})
    void testNoDirectory_UsageErrorWithoutCallingService(String subcommand) {
        var exitCode = commandLine.execute("stubconfig", subcommand);

        assertThat(exitCode, is(CommandLine.ExitCode.USAGE));
        assertThat(err.toString(), containsString("Missing required parameter: 'DIR'"));
        verifyNoInteractions(stubConfigService);
    }

    @Test
    void testRegister_CommonOptionsAndApiKey_PassedToService() {
        rootCommand.apiKey = "dummy-api-key";
        when(stubConfigService.registerAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 0));

        commandLine.execute("--url", "http://example.com:9999", "--basic-auth", "user:pass", "--header", "X-One: 1",
                "stubconfig", "register", "dir1", "dir2");

        verify(stubConfigService).registerAll(URI.create("http://example.com:9999"), List.of(Path.of("dir1"), Path.of("dir2")),
                "user:pass", List.of("X-One: 1", "X-Cherry-Testtool-Api-Key: dummy-api-key"));
    }

    @Test
    void testClear_CommonOptionsAndApiKey_PassedToService() {
        rootCommand.apiKey = "dummy-api-key";
        when(stubConfigService.clearAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 0));

        commandLine.execute("--url", "http://example.com:9999", "--basic-auth", "user:pass", "--header", "X-One: 1",
                "stubconfig", "clear", "dir1");

        verify(stubConfigService).clearAll(URI.create("http://example.com:9999"), List.of(Path.of("dir1")),
                "user:pass", List.of("X-One: 1", "X-Cherry-Testtool-Api-Key: dummy-api-key"));
    }

    @Test
    void testShow_CommonOptionsAndApiKey_PassedToService() {
        rootCommand.apiKey = "dummy-api-key";
        when(stubConfigService.showAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 0));

        commandLine.execute("--url", "http://example.com:9999", "--basic-auth", "user:pass", "--header", "X-One: 1",
                "stubconfig", "show", "dir1");

        verify(stubConfigService).showAll(URI.create("http://example.com:9999"), List.of(Path.of("dir1")),
                "user:pass", List.of("X-One: 1", "X-Cherry-Testtool-Api-Key: dummy-api-key"));
    }

}
