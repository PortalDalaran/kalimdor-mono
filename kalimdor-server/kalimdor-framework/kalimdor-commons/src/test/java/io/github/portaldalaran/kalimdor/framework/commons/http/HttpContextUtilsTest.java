package io.github.portaldalaran.kalimdor.framework.commons.http;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link HttpContextUtils#obtainBasicAuthorization} 解析 Basic 凭证。
 * 原 main 脚本只打印截断后的串，这里断言解码出的 clientId 与 clientSecret。
 *
 * @author aohee@163.com
 */
class HttpContextUtilsTest {

    @Test
    void obtainBasicAuthorization_shouldDecodeClient_whenBasicHeaderPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic YWRtaW46YWRtaW4=");

        String[] credentials = HttpContextUtils.obtainBasicAuthorization(request);

        assertThat(credentials).containsExactly("admin", "admin");
    }
}
