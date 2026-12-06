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

package cherry.testtool.reflect;

import cherry.testtool.TesttoolAutoConfiguration;
import cherry.testtool.ToolTester;
import cherry.testtool.aspect.TraceAspect;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {TesttoolAutoConfiguration.class, ToolTester.class, TraceAspect.class})
@SpringBootApplication()
public class ReflectionResolverTest {

    @Autowired
    @Qualifier("reflectionResolver")
    private ReflectionResolver resolver;

    @Test
    public void testResolveBeanName() throws Exception {
        List<String> list = resolver.resolveBeanName(ToolTester.class.getName());
        assertEquals(1, list.size());
        assertEquals("toolTester", list.get(0));
    }

    @Test
    public void testResolveBeanName_ClassNotFound() throws Exception {
        assertThrows(ClassNotFoundException.class, () -> {
            resolver.resolveBeanName(ToolTester.class.getName() + "NotExist");
        });
    }

    @Test
    public void testResolveMethod() throws Exception {
        List<Method> list = resolver.resolveMethod(ToolTester.class.getName(), "toBeInvoked0");
        assertEquals(1, list.size());
        Method m = list.get(0);
        assertEquals(0, m.getParameterTypes().length);
        assertEquals(Void.TYPE, m.getReturnType());
    }

    @Test
    public void testResolveMethod_ClassNotFound() throws Exception {
        assertThrows(ClassNotFoundException.class, () -> {
            resolver.resolveMethod(ToolTester.class.getName() + "NotExist", "toBeInvoked6");
        });
    }

    /**
     * オーバーロードはパラメータ型の単純名の昇順で並ぶ(プリミティブ: {@code int,int} → {@code long,long})。
     * 呼出し側(methodIndex、StubConfigLoaderのファイル名末尾のインデックス)はこの並びを前提とする。
     */
    @Test
    public void testResolveMethod_OverloadOrder_Primitive() {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "toBeInvoked6");
        assertEquals(2, list.size());
        assertArrayEquals(new Class<?>[]{Integer.TYPE, Integer.TYPE}, list.get(0).getParameterTypes());
        assertEquals(Integer.TYPE, list.get(0).getReturnType());
        assertArrayEquals(new Class<?>[]{Long.TYPE, Long.TYPE}, list.get(1).getParameterTypes());
        assertEquals(Long.TYPE, list.get(1).getReturnType());
    }

    /**
     * オーバーロードはパラメータ型の単純名の昇順で並ぶ(参照型: {@code BigDecimal,BigDecimal} → {@code Integer,Integer})。
     * ソース上の宣言順({@code Integer}版が先)とは逆になることも合わせて固定する。
     */
    @Test
    public void testResolveMethod_OverloadOrder_Reference() {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "toBeStubbed1");
        assertEquals(2, list.size());
        assertArrayEquals(new Class<?>[]{BigDecimal.class, BigDecimal.class}, list.get(0).getParameterTypes());
        assertArrayEquals(new Class<?>[]{Integer.class, Integer.class}, list.get(1).getParameterTypes());
    }

    @Test
    public void testResolveMethod_MethodNotFound() {
        List<Method> list = resolver.resolveMethod(ToolTester.class, "noSuchMethod");
        assertTrue(list.isEmpty());
    }

}
