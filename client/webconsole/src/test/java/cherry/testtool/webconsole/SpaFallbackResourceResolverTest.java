/*
 * Copyright 2015,2026 agwlvssainokuni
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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * {@link SpaFallbackResourceResolver}の解決分岐(存在する静的リソース/存在しない場合のindex.htmlフォールバック)を検証する。
 * <p>
 * {@code getResource(String, Resource)}はprotectedのため、同一パッケージから直接呼び出す。
 */
class SpaFallbackResourceResolverTest {

    private final SpaFallbackResourceResolver resolver = new SpaFallbackResourceResolver();

    @Test
    void testExistingResource_ReturnsAsIs() throws IOException {
        var location = new ClassPathResource("spa-fallback-fixture/");
        var result = resolver.getResource("existing.txt", location);
        assertThat(result.exists(), is(true));
        assertThat(result.getFilename(), is("existing.txt"));
    }

    @Test
    void testMissingResource_FallsBackToIndexHtml() throws IOException {
        var location = new ClassPathResource("spa-fallback-fixture/");
        var result = resolver.getResource("no/such/path", location);
        assertThat(result.exists(), is(true));
        assertThat(result.getFilename(), is("index.html"));
    }

    /**
     * 存在するが読めないリソース(クラスパス上のディレクトリ)を要求すると、index.htmlにフォールバックする。
     */
    @Test
    void testDirectoryOnClasspath_ExistsButNotReadable_FallsBackToIndexHtml() throws IOException {
        var location = new ClassPathResource("spa-fallback-fixture/");
        // 前提: 要求先はディレクトリとして存在し、読めない(isReadable=false)。
        var requested = location.createRelative("subdir");
        assertThat(requested.exists(), is(true));
        assertThat(requested.isReadable(), is(false));

        Resource result = resolver.getResource("subdir", location);

        assertThat(result.getFilename(), is("index.html"));
        assertThat(result.isReadable(), is(true));
    }

    /**
     * 存在するが読めないリソース(ファイルシステム上のディレクトリ)を要求すると、index.htmlにフォールバックする。
     */
    @Test
    void testDirectoryOnFileSystem_ExistsButNotReadable_FallsBackToIndexHtml(@TempDir Path tempDir) throws IOException {
        Files.createDirectory(tempDir.resolve("assets"));
        var location = new FileSystemResource(tempDir.toString() + "/");
        var requested = location.createRelative("assets");
        assertThat(requested.exists(), is(true));
        assertThat(requested.isReadable(), is(false));

        Resource result = resolver.getResource("assets", location);

        assertThat(result.getFilename(), is("index.html"));
        assertThat(result, is(new ClassPathResource("/static/index.html")));
    }

}
