package io.github.portaldalaran.kalimdor.framework.security.core.util;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * {@link SecurityFrameworkUtils#obtainAuthorization} 四条分支：header > param > blank > bearer strip。
 */
@ExtendWith(MockitoExtension.class)
class SecurityFrameworkUtilsTest {

    @Mock
    private HttpServletRequest request;

    @Test
    @DisplayName("header 有值 → 优先用 header（即便 parameter 也有值）")
    void headerTakesPrecedence() {
        lenient().when(request.getParameter("token")).thenReturn("param-token");
        when(request.getHeader("Authorization")).thenReturn("header-token");

        assertThat(SecurityFrameworkUtils.obtainAuthorization(request, "Authorization", "token"))
                .isEqualTo("header-token");
    }

    @Test
    @DisplayName("header 空 → 回退 parameter")
    void fallbackToParameter() {
        when(request.getHeader("Authorization")).thenReturn(null);
        when(request.getParameter("token")).thenReturn("abc");

        assertThat(SecurityFrameworkUtils.obtainAuthorization(request, "Authorization", "token")).isEqualTo("abc");
    }

    @Test
    @DisplayName("header 和 parameter 都空 → null")
    void bothBlank_returnsNull() {
        assertThat(SecurityFrameworkUtils.obtainAuthorization(request, "Authorization", "token")).isNull();
    }

    @Test
    @DisplayName("header 带 Bearer 前缀 → 去除前缀返回 token")
    void stripsBearerPrefix() {
        when(request.getHeader("Authorization")).thenReturn("Bearer my-secret");

        assertThat(SecurityFrameworkUtils.obtainAuthorization(request, "Authorization", "token")).isEqualTo("my-secret");
    }

    @Test
    @DisplayName("header 不带 Bearer → 原样返回")
    void noBearer_returnsRaw() {
        when(request.getHeader("Authorization")).thenReturn("plain-token");

        assertThat(SecurityFrameworkUtils.obtainAuthorization(request, "Authorization", "token")).isEqualTo("plain-token");
    }
}
