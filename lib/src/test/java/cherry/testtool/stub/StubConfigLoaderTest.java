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

package cherry.testtool.stub;

import cherry.testtool.TesttoolAutoConfiguration;
import cherry.testtool.ToolTester;
import cherry.testtool.aspect.TraceAspect;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link StubConfigLoader}がディレクトリ配下のスクリプトファイルを、パス構造
 * (親ディレクトリ名 = クラス名、ファイル名 = メソッド名[.インデックス])に従って
 * {@link StubRepository}へ登録することを検証する。
 * <p>
 * スクリプトファイルはテストごとに{@link TempDir}へ作成し、テスト間で共有しない。
 * {@link StubRepository}はシングルトンのため、各テスト後に全登録を解除する。
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {TesttoolAutoConfiguration.class, ToolTester.class, TraceAspect.class})
@SpringBootApplication()
public class StubConfigLoaderTest {

    private static final String TOOL_TESTER_DIR = ToolTester.class.getName();

    @Autowired
    private StubConfigLoader loader;

    @Autowired
    private StubRepository repository;

    @TempDir
    private Path root;

    @AfterEach
    public void after() {
        for (Method m : repository.getStubbedMethod()) {
            repository.clear(m);
        }
    }

    @Test
    public void testLoad_NoSuffix_RegistersIndex0() throws Exception {
        writeScript(root.resolve(TOOL_TESTER_DIR).resolve("toBeStubbed1.js"), "1");

        loader.load(root.toFile(), ".js");

        // ReflectionResolverの並びで先頭(インデックス0)はBigDecimal版。
        assertEquals(Set.of(toBeStubbed1BigDecimal()), Set.copyOf(repository.getStubbedMethod()));
    }

    @Test
    public void testLoad_NumericSuffix_RegistersThatIndex() throws Exception {
        writeScript(root.resolve(TOOL_TESTER_DIR).resolve("toBeStubbed1.1.js"), "1");

        loader.load(root.toFile(), ".js");

        // インデックス1はInteger版。
        assertEquals(Set.of(toBeStubbed1Integer()), Set.copyOf(repository.getStubbedMethod()));
    }

    @Test
    public void testLoad_ScriptIsFileContentAndEngineIsEmpty() throws Exception {
        String content = """
                // 日本語のコメント(UTF-8)
                java.math.BigDecimal.valueOf(12345)
                """;
        writeScript(root.resolve(TOOL_TESTER_DIR).resolve("toBeStubbed1.js"), content);

        loader.load(root.toFile(), ".js");

        StubConfig config = repository.get(toBeStubbed1BigDecimal());
        assertNotNull(config);
        assertEquals(content, config.script());
        assertEquals("", config.engine());
    }

    @Test
    public void testLoad_ClassNotFound_SkipsAndContinues() throws Exception {
        writeScript(root.resolve(TOOL_TESTER_DIR + "NotExist").resolve("toBeStubbed1.js"), "1");
        writeScript(root.resolve(TOOL_TESTER_DIR).resolve("toBeStubbed2.js"), "2");

        assertDoesNotThrow(() -> loader.load(root.toFile(), ".js"));

        assertEquals(Set.of(toBeStubbed2()), Set.copyOf(repository.getStubbedMethod()));
    }

    @Test
    public void testLoad_MethodNotFoundOrIndexOutOfRange_SkipsAndContinues() throws Exception {
        writeScript(root.resolve(TOOL_TESTER_DIR).resolve("noSuchMethod.js"), "1");
        writeScript(root.resolve(TOOL_TESTER_DIR).resolve("toBeStubbed1.9.js"), "1");
        writeScript(root.resolve(TOOL_TESTER_DIR).resolve("toBeStubbed2.js"), "2");

        assertDoesNotThrow(() -> loader.load(root.toFile(), ".js"));

        assertEquals(Set.of(toBeStubbed2()), Set.copyOf(repository.getStubbedMethod()));
    }

    @Test
    public void testLoad_OtherExtensionIgnored_SubdirectoryLoaded() throws Exception {
        writeScript(root.resolve(TOOL_TESTER_DIR).resolve("toBeInvoked0.txt"), "0");
        writeScript(root.resolve("group").resolve("nested").resolve(TOOL_TESTER_DIR).resolve("toBeStubbed2.js"), "2");

        loader.load(root.toFile(), ".js");

        assertFalse(repository.contains(ToolTester.class.getDeclaredMethod("toBeInvoked0")));
        assertTrue(repository.contains(toBeStubbed2()));
        assertEquals(1, repository.getStubbedMethod().size());
    }

    /**
     * 数値でないサフィックスは{@link NumberFormatException}として呼出し元へ送出される(今の挙動の固定)。
     */
    @Test
    public void testLoad_NonNumericSuffix_ThrowsNumberFormatException() throws Exception {
        writeScript(root.resolve(TOOL_TESTER_DIR).resolve("toBeStubbed1.bad.js"), "1");

        assertThrows(NumberFormatException.class, () -> loader.load(root.toFile(), ".js"));
    }

    private static void writeScript(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    private static Method toBeStubbed1BigDecimal() throws NoSuchMethodException {
        return ToolTester.class.getDeclaredMethod("toBeStubbed1", BigDecimal.class, BigDecimal.class);
    }

    private static Method toBeStubbed1Integer() throws NoSuchMethodException {
        return ToolTester.class.getDeclaredMethod("toBeStubbed1", Integer.class, Integer.class);
    }

    private static Method toBeStubbed2() throws NoSuchMethodException {
        return ToolTester.class.getDeclaredMethod("toBeStubbed2", LocalDate.class, LocalTime.class);
    }

}
