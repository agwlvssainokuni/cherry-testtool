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

import cherry.testtool.cli.scan.ScriptFileEntry;
import cherry.testtool.cli.service.BatchResult;
import cherry.testtool.cli.service.FileProcessingResult;
import cherry.testtool.cli.service.InvokeService;
import cherry.testtool.cli.service.StubConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link InvokeCommand}が、共通オプションを{@link InvokeService#invokeAll}へ渡し、
 * 失敗件数に応じた終了コードを返すことを検証する。
 * <p>
 * Springコンテキストは起動せず、モックのサービスを渡す{@link TestCommandFactory}を使って
 * {@code new CommandLine(rootCommand, factory)}で実行する。
 */
@ExtendWith(MockitoExtension.class)
class InvokeCommandTest {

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
    void testInvoke_NoFailure_ExitCodeZero() {
        when(invokeService.invokeAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(2, 0));

        var exitCode = commandLine.execute("invoke", "scripts");

        assertThat(exitCode, is(0));
        verify(invokeService).invokeAll(URI.create("http://localhost:8080"), List.of(Path.of("scripts")), null, List.of());
    }

    @Test
    void testInvoke_OneFailure_ExitCodeOne() {
        when(invokeService.invokeAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 1));

        var exitCode = commandLine.execute("invoke", "scripts");

        assertThat(exitCode, is(1));
    }

    @Test
    void testInvoke_AllFailed_ExitCodeOne() {
        when(invokeService.invokeAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(0, 3));

        var exitCode = commandLine.execute("invoke", "scripts");

        assertThat(exitCode, is(1));
    }

    @Test
    void testInvoke_NoDirectory_UsageErrorWithoutCallingService() {
        var exitCode = commandLine.execute("invoke");

        assertThat(exitCode, is(CommandLine.ExitCode.USAGE));
        assertThat(err.toString(), containsString("Missing required parameter: 'DIR'"));
        verifyNoInteractions(invokeService);
    }

    @Test
    void testInvoke_CommonOptionsAndApiKey_PassedToService() {
        rootCommand.apiKey = "dummy-api-key";
        when(invokeService.invokeAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(1, 0));

        var exitCode = commandLine.execute(
                "--url", "http://example.com:9999",
                "--basic-auth", "user:pass",
                "--header", "X-One: 1",
                "--header", "X-Two: 2",
                "invoke", "dir1", "dir2");

        assertThat(exitCode, is(0));
        verify(invokeService).invokeAll(
                URI.create("http://example.com:9999"),
                List.of(Path.of("dir1"), Path.of("dir2")),
                "user:pass",
                List.of("X-One: 1", "X-Two: 2", "X-Cherry-Testtool-Api-Key: dummy-api-key"));
    }

    @Test
    void testInvoke_NoBasicAuth_NullPassedToService() {
        when(invokeService.invokeAll(any(), anyList(), isNull(), anyList())).thenReturn(batchResult(1, 0));

        commandLine.execute("invoke", "scripts");

        verify(invokeService).invokeAll(eq(URI.create("http://localhost:8080")), eq(List.of(Path.of("scripts"))), isNull(), eq(List.of()));
    }

    /**
     * 成功{@code successes}件・失敗{@code failures}件の{@link BatchResult}を作る。
     */
    static BatchResult batchResult(int successes, int failures) {
        var results = new ArrayList<FileProcessingResult>();
        for (var i = 0; i < successes + failures; i++) {
            var entry = new ScriptFileEntry(Path.of("example.Foo", "m" + i + ".js"), "example.Foo", "m" + i, 0);
            var success = i < successes;
            results.add(new FileProcessingResult(entry, success, success ? "ok" : "error"));
        }
        return new BatchResult(results);
    }

}
