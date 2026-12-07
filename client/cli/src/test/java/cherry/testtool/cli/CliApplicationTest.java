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

package cherry.testtool.cli;

import cherry.testtool.cli.command.RootCommand;
import cherry.testtool.cli.command.TestCommandFactory;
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

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

/**
 * {@link CliApplication}が、Picocliの実行結果を終了コード({@link CliApplication#getExitCode()})として返すことを検証する。
 * <p>
 * {@code @SpringBootTest}で起動すると引数なしで実行されUsageが出るため、Springコンテキストは起動せず、
 * {@link RootCommand}とモックのサービスを渡す{@link TestCommandFactory}をコンストラクタへ直接渡す。
 */
@ExtendWith(MockitoExtension.class)
class CliApplicationTest {

    @Mock
    private InvokeService invokeService;

    @Mock
    private StubConfigService stubConfigService;

    private CliApplication application;

    @BeforeEach
    void setUp() {
        application = new CliApplication(new RootCommand(), new TestCommandFactory(invokeService, stubConfigService));
    }

    @Test
    void testRun_CommandSucceeded_ExitCodeZero() {
        when(invokeService.invokeAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(true));

        application.run("invoke", "scripts");

        assertThat(application.getExitCode(), is(0));
    }

    @Test
    void testRun_CommandFailed_ExitCodeOne() {
        when(stubConfigService.registerAll(any(), anyList(), any(), anyList())).thenReturn(batchResult(false));

        application.run("stubconfig", "register", "stubs");

        assertThat(application.getExitCode(), is(1));
    }

    @Test
    void testRun_NoArguments_ExitCodeUsage() {
        var stderr = new ByteArrayOutputStream();
        var original = System.err;
        System.setErr(new PrintStream(stderr, true, StandardCharsets.UTF_8));
        try {
            application.run();
        } finally {
            System.setErr(original);
        }

        assertThat(application.getExitCode(), is(2));
        assertThat(stderr.toString(StandardCharsets.UTF_8), containsString("Usage: cherry-testtool-cli"));
    }

    @Test
    void testRun_UnknownOption_ExitCodeUsage() {
        var stderr = new ByteArrayOutputStream();
        var original = System.err;
        System.setErr(new PrintStream(stderr, true, StandardCharsets.UTF_8));
        try {
            application.run("--no-such-option");
        } finally {
            System.setErr(original);
        }

        assertThat(application.getExitCode(), is(2));
        assertThat(stderr.toString(StandardCharsets.UTF_8), containsString("Unknown option: '--no-such-option'"));
    }

    @Test
    void testRun_ExitCodeReflectsLatestRun() {
        when(invokeService.invokeAll(any(), anyList(), any(), anyList()))
                .thenReturn(batchResult(false))
                .thenReturn(batchResult(true));

        application.run("invoke", "scripts");
        assertThat(application.getExitCode(), is(1));

        application.run("invoke", "scripts");
        assertThat(application.getExitCode(), is(0));
    }

    private static BatchResult batchResult(boolean success) {
        var entry = new ScriptFileEntry(Path.of("example.Foo", "m.js"), "example.Foo", "m", 0);
        return new BatchResult(List.of(new FileProcessingResult(entry, success, success ? "ok" : "error")));
    }

}
