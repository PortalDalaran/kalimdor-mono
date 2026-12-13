package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2AccessTokenPageReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.enums.oauth2.OAuth2ClientEnum;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link OAuth2McpTokenController} 切片：签发只回明文一次、分页打码、按编号吊销。
 * standalone 没有登录用户，分页里的用户编号是 null。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class OAuth2McpTokenControllerTest extends MockMvcTestSupport {

    @Mock
    private OAuth2TokenService oauth2TokenService;

    @InjectMocks
    private OAuth2McpTokenController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static OAuth2AccessTokenDO token(Integer userType) {
        OAuth2AccessTokenDO token = new OAuth2AccessTokenDO();
        token.setId(7L);
        token.setAccessToken("mcp-tok-abcdef");
        token.setUserType(userType);
        return token;
    }

    @Test
    @DisplayName("空请求体也能签发令牌，响应带入口说明且不含刷新令牌")
    void createToken() throws Exception {
        when(oauth2TokenService.createMcpAccessToken(any())).thenReturn(token(UserTypeEnum.MCP.getCode()));

        mockMvc.perform(post("/auth/oauth2-mcp-token/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("mcp-tok-abcdef"))
                .andExpect(jsonPath("$.data.endpoint").value(OAuth2McpTokenController.ENDPOINT))
                .andExpect(jsonPath("$.data.hint").exists())
                .andExpect(jsonPath("$.data.refreshToken").doesNotExist());
    }

    @Test
    @DisplayName("分页限定当前用户、MCP 类型和 mcp 客户端，列表打码")
    void pageForcesMcp() throws Exception {
        when(oauth2TokenService.getAccessTokenPage(any(OAuth2AccessTokenPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(token(UserTypeEnum.MCP.getCode())), 1L));

        mockMvc.perform(get("/auth/oauth2-mcp-token/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].id").value(7))
                .andExpect(jsonPath("$.data.list[0].accessTokenMasked").value("mcp-****cdef"))
                .andExpect(jsonPath("$.data.list[0].accessToken").doesNotExist());

        verify(oauth2TokenService).getAccessTokenPage(argThat((OAuth2AccessTokenPageReqVO req) ->
                req != null && req.getUserId() == null
                        && UserTypeEnum.MCP.getCode().equals(req.getUserType())
                        && OAuth2ClientEnum.MCP.code().equals(req.getClientId())));
    }

    @Test
    @DisplayName("按编号吊销，用户编号在无登录上下文时为 null")
    void removeMcp() throws Exception {
        mockMvc.perform(delete("/auth/oauth2-mcp-token/delete").param("id", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(oauth2TokenService).removeMcpAccessToken(eq(7L), isNull());
    }
}
