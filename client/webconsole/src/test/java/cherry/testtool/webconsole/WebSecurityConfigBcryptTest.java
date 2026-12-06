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

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@code cherry.testtool.web.auth.users[].password}を{@code {bcrypt}}プレフィックス付きのハッシュで設定した場合、
 * {@link WebSecurityConfig}がBCryptで照合することを検証する。
 * <p>
 * ハッシュはテスト専用のダミーパスワード({@value #RAW_PASSWORD})から作成した固定値(コスト4)。
 * ハッシュ文字列そのものをパスワードとして送っても認証されないこと(平文比較にならないこと)も確認する。
 */
@SpringBootTest(properties = {
        "cherry.testtool.web.auth.users[0].username=bcryptuser",
        "cherry.testtool.web.auth.users[0].password=" + WebSecurityConfigBcryptTest.ENCODED_PASSWORD,
})
@AutoConfigureMockMvc
class WebSecurityConfigBcryptTest {

    static final String RAW_PASSWORD = "bcrypt-test-pass";

    static final String BCRYPT_HASH = "$2a$04$fT9XEYtRA4SbEqVocRjEmOexK9nn/bvwo6B4T4X.GTHwGgvHACQze";

    static final String ENCODED_PASSWORD = "{bcrypt}" + BCRYPT_HASH;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testCorrectPassword_ReturnsOk() throws Exception {
        mockMvc.perform(get("/").header("Authorization", basicAuthHeader("bcryptuser", RAW_PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void testWrongPassword_Returns401() throws Exception {
        mockMvc.perform(get("/").header("Authorization", basicAuthHeader("bcryptuser", "wrong-pass")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testHashAsPassword_Returns401() throws Exception {
        mockMvc.perform(get("/").header("Authorization", basicAuthHeader("bcryptuser", ENCODED_PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    private String basicAuthHeader(String username, String password) {
        var credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

}
