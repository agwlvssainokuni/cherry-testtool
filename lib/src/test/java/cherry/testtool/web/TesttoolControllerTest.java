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

package cherry.testtool.web;

import cherry.testtool.invoker.InvokerService;
import cherry.testtool.reflect.ReflectionResolver;
import cherry.testtool.script.ScriptProcessor;
import cherry.testtool.stub.StubConfig;
import cherry.testtool.stub.StubRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.dataformat.yaml.YAMLFactory;

import javax.script.ScriptException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link TesttoolController}のWeb層単体テスト。
 * <p>
 * 各エンドポイントが対応するサービス(具象クラス)へ正しく委譲すること、
 * および統合後の共通パス({@code /testtool/resolve/**})が機能することを検証する(FR8)。
 * 応答本文(JSON配列の各要素・文字列)と、クラス未検出・メソッド未検出・評価エラー時の応答も検証する。
 * <p>
 * {@code TestMain}廃止に伴い、当初想定していた{@code @WebMvcTest}+{@code @MockitoBean}方式が
 * 利用可能になったため採用する。{@code @WebMvcTest}と{@code @SpringBootApplication}は同一クラスへ
 * 同時に付与できないため、同一パッケージに配置した{@link TestApplication}をメイン設定クラスとして
 * 自動探索させる。
 */
@WebMvcTest(TesttoolController.class)
class TesttoolControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InvokerService invokerService;

    @MockitoBean
    private ReflectionResolver reflectionResolver;

    @MockitoBean
    private StubRepository stubRepository;

    @MockitoBean
    private ScriptProcessor scriptProcessor;

    private final ObjectMapper jsonMapper = new ObjectMapper();

    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

    private static Method dummyMethod() throws NoSuchMethodException {
        return Object.class.getMethod("toString");
    }

    private static Method secondDummyMethod() throws NoSuchMethodException {
        return Object.class.getMethod("hashCode");
    }

    private List<?> postForList(String path, String... params) throws Exception {
        var request = post(path);
        for (int i = 0; i + 1 < params.length; i += 2) {
            request = request.param(params[i], params[i + 1]);
        }
        var body = mockMvc.perform(request)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readValue(body, List.class);
    }

    @Test
    void testInvoke() throws Exception {
        when(invokerService.invoke(eq("bean"), eq("Foo"), eq("bar"), eq(0), eq("[]"), eq("")))
                .thenReturn("--- ok\n");

        mockMvc.perform(post("/testtool/invoker/invoke")
                        .param("beanName", "bean")
                        .param("className", "Foo")
                        .param("methodName", "bar")
                        .param("script", "[]"))
                .andExpect(status().isOk())
                .andExpect(content().string("--- ok\n"));
    }

    @Test
    void testPutStubConfig_register() throws Exception {
        var method = dummyMethod();
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenReturn(List.of(method));

        mockMvc.perform(post("/testtool/stubconfig/put")
                        .param("className", "Foo")
                        .param("methodName", "bar")
                        .param("script", "1")
                        .param("engine", "graal.js"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        var captor = ArgumentCaptor.forClass(StubConfig.class);
        verify(stubRepository).put(eq(method), captor.capture());
        assertEquals("1", captor.getValue().script());
        assertEquals("graal.js", captor.getValue().engine());
    }

    @Test
    void testPutStubConfig_clear() throws Exception {
        var method = dummyMethod();
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenReturn(List.of(method));

        mockMvc.perform(post("/testtool/stubconfig/put")
                        .param("className", "Foo")
                        .param("methodName", "bar")
                        .param("script", "")
                        .param("engine", ""))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(stubRepository).clear(method);
    }

    @Test
    void testPutStubConfig_MethodNotFound() throws Exception {
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenReturn(List.of());

        mockMvc.perform(post("/testtool/stubconfig/put")
                        .param("className", "Foo")
                        .param("methodName", "bar")
                        .param("script", "1")
                        .param("engine", ""))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        verify(stubRepository, never()).put(any(), any());
        verify(stubRepository, never()).clear(any());
    }

    @Test
    void testPutStubConfig_ClassNotFound() throws Exception {
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenThrow(new ClassNotFoundException("Foo"));

        mockMvc.perform(post("/testtool/stubconfig/put")
                        .param("className", "Foo")
                        .param("methodName", "bar")
                        .param("script", "1")
                        .param("engine", ""))
                .andExpect(status().isOk())
                .andExpect(content().string("Foo"));

        verify(stubRepository, never()).put(any(), any());
        verify(stubRepository, never()).clear(any());
    }

    @Test
    void testPutStubConfig_MethodIndex() throws Exception {
        var method0 = dummyMethod();
        var method1 = secondDummyMethod();
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenReturn(List.of(method0, method1));

        mockMvc.perform(post("/testtool/stubconfig/put")
                        .param("className", "Foo")
                        .param("methodName", "bar")
                        .param("methodIndex", "1")
                        .param("script", "2")
                        .param("engine", ""))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(stubRepository).put(eq(method1), any(StubConfig.class));
        verify(stubRepository, never()).put(eq(method0), any(StubConfig.class));
    }

    @Test
    void testGetStubConfig() throws Exception {
        var method = dummyMethod();
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenReturn(List.of(method));
        when(stubRepository.get(method)).thenReturn(new StubConfig("1", ""));
        when(scriptProcessor.eval("1", "")).thenReturn(1);

        var list = postForList("/testtool/stubconfig/get", "className", "Foo", "methodName", "bar");

        assertEquals(List.of("1", "", "--- 1\n"), list);
    }

    @Test
    void testGetStubConfig_NotRegistered() throws Exception {
        var method = dummyMethod();
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenReturn(List.of(method));
        when(stubRepository.get(method)).thenReturn(null);

        var list = postForList("/testtool/stubconfig/get", "className", "Foo", "methodName", "bar");

        assertEquals(List.of("", "", ""), list);
    }

    @Test
    void testGetStubConfig_ClassNotFound() throws Exception {
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenThrow(new ClassNotFoundException("Foo"));

        var list = postForList("/testtool/stubconfig/get", "className", "Foo", "methodName", "bar");

        assertEquals(List.of("", "", "Foo"), list);
    }

    @Test
    void testGetStubConfig_MethodNotFound() throws Exception {
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenReturn(List.of());

        var list = postForList("/testtool/stubconfig/get", "className", "Foo", "methodName", "bar");

        assertEquals(List.of("", "", ""), list);
    }

    @Test
    void testGetStubConfig_ScriptError() throws Exception {
        var method = dummyMethod();
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenReturn(List.of(method));
        when(stubRepository.get(method)).thenReturn(new StubConfig("bad(", "graal.js"));
        when(scriptProcessor.eval("bad(", "graal.js")).thenThrow(new ScriptException("syntax error"));

        var list = postForList("/testtool/stubconfig/get", "className", "Foo", "methodName", "bar");

        assertEquals(3, list.size());
        assertEquals("bad(", list.get(0));
        assertEquals("graal.js", list.get(1));
        Map<?, ?> error = yamlMapper.readValue((String) list.get(2), Map.class);
        assertEquals(ScriptException.class.getName(), error.get("type"));
        assertEquals("syntax error", error.get("message"));
    }

    @Test
    void testGetStubConfig_MethodIndex() throws Exception {
        var method0 = dummyMethod();
        var method1 = secondDummyMethod();
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenReturn(List.of(method0, method1));
        when(stubRepository.get(method1)).thenReturn(new StubConfig("2", ""));
        when(scriptProcessor.eval("2", "")).thenReturn(2);

        var list = postForList("/testtool/stubconfig/get",
                "className", "Foo", "methodName", "bar", "methodIndex", "1");

        assertEquals(List.of("2", "", "--- 2\n"), list);
    }

    @Test
    void testGetStubbedMethod() throws Exception {
        when(stubRepository.getStubbedMethod()).thenReturn(List.of(dummyMethod()));

        var list = postForList("/testtool/stubconfig/list", "className", "");

        assertEquals(List.of("java.lang.Object.toString()"), list);
    }

    @Test
    void testGetStubbedMethod_FilterByClassName() throws Exception {
        when(stubRepository.getStubbedMethod()).thenReturn(List.of(
                dummyMethod(),
                String.class.getMethod("indexOf", String.class)));

        var list = postForList("/testtool/stubconfig/list", "className", "java.lang.String");

        assertEquals(List.of("java.lang.String.indexOf(java.lang.String)"), list);
    }

    @Test
    void testResolveBeanName() throws Exception {
        when(reflectionResolver.resolveBeanName("Foo")).thenReturn(List.of("fooBean"));

        mockMvc.perform(post("/testtool/resolve/bean")
                        .param("className", "Foo"))
                .andExpect(status().isOk())
                .andExpect(content().json("[\"fooBean\"]"));
    }

    @Test
    void testResolveBeanName_ClassNotFound() throws Exception {
        when(reflectionResolver.resolveBeanName("Foo")).thenThrow(new ClassNotFoundException("Foo"));

        var list = postForList("/testtool/resolve/bean", "className", "Foo");

        assertEquals(List.of(), list);
    }

    @Test
    void testResolveMethod() throws Exception {
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenReturn(List.of(
                String.class.getMethod("indexOf", String.class),
                String.class.getMethod("indexOf", int.class)));

        var list = postForList("/testtool/resolve/method", "className", "Foo", "methodName", "bar");

        assertEquals(List.of("(String)", "(int)"), list);
    }

    @Test
    void testResolveMethod_ClassNotFound() throws Exception {
        when(reflectionResolver.resolveMethod("Foo", "bar")).thenThrow(new ClassNotFoundException("Foo"));

        var list = postForList("/testtool/resolve/method", "className", "Foo", "methodName", "bar");

        assertEquals(List.of(), list);
    }

}
