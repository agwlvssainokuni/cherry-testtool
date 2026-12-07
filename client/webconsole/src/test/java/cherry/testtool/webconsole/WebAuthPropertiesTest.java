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

package cherry.testtool.webconsole;

import cherry.testtool.webconsole.WebAuthProperties.UserEntry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

/**
 * {@link WebAuthProperties}のコンストラクタが、{@code users}がnullのとき空リストにし、
 * 指定時はその内容を保持することを検証する。
 */
class WebAuthPropertiesTest {

    @Test
    void testUsersNull_BecomesEmptyList() {
        var properties = new WebAuthProperties(null);

        assertThat(properties.users(), is(notNullValue()));
        assertThat(properties.users(), is(empty()));
    }

    @Test
    void testUsersEmpty_KeptEmpty() {
        var properties = new WebAuthProperties(List.of());

        assertThat(properties.users(), is(empty()));
    }

    @Test
    void testUsersSpecified_ContentKeptInOrder() {
        var first = new UserEntry("testuser", "testpass");
        var second = new UserEntry("bcryptuser", "{bcrypt}$2a$04$dummyhashfortestonly");

        var properties = new WebAuthProperties(List.of(first, second));

        assertThat(properties.users(), contains(first, second));
        assertThat(properties.users().get(0).username(), is("testuser"));
        assertThat(properties.users().get(0).password(), is("testpass"));
        assertThat(properties.users().get(1).username(), is("bcryptuser"));
        assertThat(properties.users().get(1).password(), is("{bcrypt}$2a$04$dummyhashfortestonly"));
    }

}
