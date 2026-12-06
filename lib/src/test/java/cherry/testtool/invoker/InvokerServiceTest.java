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

package cherry.testtool.invoker;

import cherry.testtool.TesttoolAutoConfiguration;
import cherry.testtool.ToolTester;
import cherry.testtool.aspect.TraceAspect;
import cherry.testtool.reflect.ReflectionResolver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.dataformat.yaml.YAMLFactory;

import javax.script.ScriptException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {TesttoolAutoConfiguration.class, ToolTester.class, TraceAspect.class})
@SpringBootApplication()
public class InvokerServiceTest {

    @Autowired
    private InvokerService invokerService;

    @Autowired
    private ReflectionResolver resolver;

    private final ObjectMapper objectMapper = new ObjectMapper(new YAMLFactory());

    @Test
    public void testNoArgNoRet() throws Exception {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "toBeInvoked0");
        assertEquals("--- null\n", invokerService.invoke(null, ToolTester.class, list.get(0), null, ""));
        assertEquals("--- null\n", invokerService.invoke("toolTester", ToolTester.class, list.get(0), null, ""));
    }

    @Test
    public void testPrimitive() throws Exception {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "toBeInvoked1");
        assertEquals("--- 579\n",
                invokerService.invoke(null, ToolTester.class, list.get(0), "[123, 456]", ""));
    }

    @Test
    public void testLong() throws Exception {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "toBeInvoked2");
        assertEquals("--- 579\n",
                invokerService.invoke(null, ToolTester.class, list.get(0), "[123, 456]", ""));
        assertEquals("--- null\n",
                invokerService.invoke(null, ToolTester.class, list.get(0), "[null, 456]", ""));
        assertEquals("--- null\n", invokerService.invoke(null, ToolTester.class, list.get(0), "123", ""));
        assertEquals("--- null\n", invokerService.invoke(null, ToolTester.class, list.get(0), null, ""));
    }

    @Test
    public void testJavaTime() throws Exception {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "toBeInvoked3");
        assertEquals("--- \"2015-01-23T12:34:56\"\n", invokerService.invoke(null, ToolTester.class, list.get(0),
                "[\"2015-01-23\", \"12:34:56\"]", ""));
    }

    @Test
    public void testFlatDto() throws Exception {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "toBeInvoked4");
        assertEquals("---\nval1: 68\nval2: 112\n",
                invokerService.invoke(null, ToolTester.class, list.get(0),
                        """
                                const Dto1 = Java.type("cherry.testtool.ToolTester.Dto1");
                                [new Dto1(12, 34), new Dto1(56, 78)]
                                """, ""));
    }

    @Test
    public void testNestedDto() throws Exception {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "toBeInvoked5");
        assertEquals("---\nval1:\n  val1: 6\n  val2: 8\nval2:\n  val1: 10\n  val2: 12\n",
                invokerService.invoke(null, ToolTester.class, list.get(0),
                        """
                                const Dto1 = Java.type("cherry.testtool.ToolTester.Dto1");
                                const Dto2 = Java.type("cherry.testtool.ToolTester.Dto2");
                                [
                                	new Dto2(new Dto1(1, 2), new Dto1(3, 4)),
                                	new Dto2(new Dto1(5, 6), new Dto1(7, 8))
                                ]
                                """, ""));
    }

    /**
     * オーバーロードの並びは{@link ReflectionResolver}が保証する(0 = {@code int}版、1 = {@code long}版。
     * {@code ReflectionResolverTest#testResolveMethod_OverloadOrder_Primitive}で固定)。
     */
    @Test
    public void testMethodIndex() throws Exception {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "toBeInvoked6");
        assertEquals("--- -1\n", invokerService.invoke(null, ToolTester.class, list.get(1), "[1, 2]", ""));
        assertEquals("--- 1\n", invokerService.invoke(null, ToolTester.class, list.get(0), "[1, 2]", ""));
    }

    @Test
    public void testInvoke_NORMAL2_NullArgs() {
        assertEquals("--- 579\n", invokerService.invoke("toolTester", ToolTester.class.getName(), "toBeInvoked2", 0,
                "[123, 456]", ""));
        assertEquals("--- null\n",
                invokerService.invoke("toolTester", ToolTester.class.getName(), "toBeInvoked2", 0, null, ""));
    }

    /**
     * methodIndexは{@link ReflectionResolver}の並び(0 = {@code int}版、1 = {@code long}版)で解釈される。
     */
    @Test
    public void testInvoke_NORMAL3_MultiMethod() {
        assertEquals("--- 333\n", invokerService.invoke("toolTester", ToolTester.class.getName(), "toBeInvoked6",
                0, "[123, 456]", ""));
        assertEquals("--- -333\n", invokerService.invoke("toolTester", ToolTester.class.getName(), "toBeInvoked6",
                1, "[123, 456]", ""));
    }

    @Test
    public void testInvoke_NoSuchMethod() {
        String result = invokerService.invoke("toolTester", ToolTester.class.getName(), "noSuchMethod", 0, null,
                "");
        Map<?, ?> map = objectMapper.readValue(result, Map.class);
        assertEquals("java.lang.NoSuchMethodException", map.get("type"));
    }

    @Test
    public void testInvoke_ClassNotFound() {
        String className = ToolTester.class.getName() + "NotExist";
        String result = invokerService.invoke("toolTester", className, "toBeInvoked0", 0, null, "");
        Map<?, ?> map = objectMapper.readValue(result, Map.class);
        assertEquals("java.lang.ClassNotFoundException", map.get("type"));
        assertEquals(className, map.get("message"));
    }

    /**
     * 呼出し先メソッド内で発生した例外は、{@link InvocationTargetException}(原因に呼出し先の例外を内包)の
     * 例外情報YAMLとして返る(呼出し元へは送出しない)。
     */
    @Test
    public void testInvoke_TargetThrowsException() {
        String result = invokerService.invoke("toolTester", ToolTester.class.getName(), "toBeInvoked3", 0,
                "[null, null]", "");
        Map<?, ?> map = objectMapper.readValue(result, Map.class);
        assertEquals(InvocationTargetException.class.getName(), map.get("type"));
        Map<?, ?> cause = (Map<?, ?>) map.get("cause");
        assertEquals(NullPointerException.class.getName(), cause.get("type"));
    }

    @Test
    public void testInvoke_ScriptError() {
        String result = assertDoesNotThrow(() -> invokerService.invoke("toolTester", ToolTester.class.getName(),
                "toBeInvoked1", 0, "[123, ", ""));
        Map<?, ?> map = objectMapper.readValue(result, Map.class);
        assertEquals(ScriptException.class.getName(), map.get("type"));
    }

    @Test
    public void testInvoke_MethodIndexOutOfRange() {
        String result = invokerService.invoke("toolTester", ToolTester.class.getName(), "toBeInvoked6", 2,
                "[123, 456]", "");
        Map<?, ?> map = objectMapper.readValue(result, Map.class);
        assertEquals("java.lang.NoSuchMethodException", map.get("type"));
        assertEquals(ToolTester.class.getName() + "#toBeInvoked6() not found", map.get("message"));
    }

    /**
     * {@link Method}を直接渡す版は、呼出し先の例外を{@link IllegalStateException}で包んで送出する
     * (原因は{@link InvocationTargetException}、さらにその原因が呼出し先の例外)。
     */
    @Test
    public void testInvokeMethod_TargetThrowsException() {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "toBeInvoked3");
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> invokerService.invoke(null, ToolTester.class, list.get(0), "[null, null]", ""));
        InvocationTargetException cause = assertInstanceOf(InvocationTargetException.class, ex.getCause());
        assertInstanceOf(NullPointerException.class, cause.getCause());
    }

}
