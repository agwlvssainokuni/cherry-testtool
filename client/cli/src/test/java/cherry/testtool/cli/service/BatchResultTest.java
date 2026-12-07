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

package cherry.testtool.cli.service;

import cherry.testtool.cli.scan.ScriptFileEntry;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * {@link BatchResult#failureCount()}が、{@code results}中の失敗({@code success=false})の件数を数えることを検証する。
 */
class BatchResultTest {

    @Test
    void testFailureCount_EmptyResults_ReturnsZero() {
        var batchResult = new BatchResult(List.of());

        assertThat(batchResult.failureCount(), is(0));
    }

    @Test
    void testFailureCount_AllSucceeded_ReturnsZero() {
        var batchResult = new BatchResult(List.of(result("a.js", true), result("b.js", true)));

        assertThat(batchResult.failureCount(), is(0));
    }

    @Test
    void testFailureCount_AllFailed_ReturnsResultCount() {
        var batchResult = new BatchResult(List.of(result("a.js", false), result("b.js", false), result("c.js", false)));

        assertThat(batchResult.failureCount(), is(3));
    }

    @Test
    void testFailureCount_Mixed_ReturnsNumberOfFailures() {
        var batchResult = new BatchResult(List.of(
                result("a.js", true), result("b.js", false), result("c.js", true), result("d.js", false), result("e.js", true)));

        assertThat(batchResult.failureCount(), is(2));
    }

    private FileProcessingResult result(String fileName, boolean success) {
        var entry = new ScriptFileEntry(Path.of("cherry.testtool.demo.SampleService", fileName),
                "cherry.testtool.demo.SampleService", fileName.substring(0, fileName.indexOf('.')), 0);
        return new FileProcessingResult(entry, success, success ? "ok" : "error");
    }

}
