package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2AccessTokenPageReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.enums.logger.LoginLogTypeEnum;
import io.github.portaldalaran.kalimdor.auth.service.auth.AdminAuthService;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link OAuth2TokenController} 切片：分页，以及删除时按强制退出记日志。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class OAuth2TokenControllerTest extends MockMvcTestSupport {

    @Mock
    private OAuth2TokenService oauth2TokenService;
    @Mock
    private AdminAuthService authService;

    @InjectMocks
    private OAuth2TokenController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    @Test
    @DisplayName("分页返回访问令牌")
    void page() throws Exception {
        OAuth2AccessTokenDO token = new OAuth2AccessTokenDO();
        token.setAccessToken("tok-1");
        when(oauth2TokenService.getAccessTokenPage(any(OAuth2AccessTokenPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(token), 1L));

        mockMvc.perform(get("/auth/oauth2-token/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].accessToken").value("tok-1"));
    }

    @Test
    @DisplayName("删除令牌时按强制退出登出")
    void removeToken() throws Exception {
        mockMvc.perform(delete("/auth/oauth2-token/delete").param("accessToken", "tok-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(authService).logout(eq("tok-1"), eq(LoginLogTypeEnum.LOGOUT_DELETE.getType()));
    }
}
