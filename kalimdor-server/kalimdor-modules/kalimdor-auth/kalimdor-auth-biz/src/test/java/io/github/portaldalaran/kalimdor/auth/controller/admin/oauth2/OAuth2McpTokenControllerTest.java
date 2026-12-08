package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2AccessTokenPageReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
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

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link OAuth2McpTokenController} 切片：签发、分页限定 MCP 用户、吊销校验。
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
        token.setAccessToken("mcp-tok");
        token.setUserType(userType);
        return token;
    }

    @Test
    @DisplayName("空请求体也能签发令牌")
    void createToken() throws Exception {
        when(oauth2TokenService.createMcpAccessToken(any())).thenReturn(token(UserTypeEnum.MCP.getCode()));

        mockMvc.perform(post("/auth/oauth2-mcp-token/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("mcp-tok"));
    }

    @Test
    @DisplayName("分页把用户类型改成 MCP，用户编号为 null")
    void pageForcesMcp() throws Exception {
        when(oauth2TokenService.getAccessTokenPage(any(OAuth2AccessTokenPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(token(UserTypeEnum.MCP.getCode())), 1L));

        mockMvc.perform(get("/auth/oauth2-mcp-token/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].accessToken").value("mcp-tok"));

        verify(oauth2TokenService).getAccessTokenPage(argThat((OAuth2AccessTokenPageReqVO req) ->
                req != null && req.getUserId() == null && UserTypeEnum.MCP.getCode().equals(req.getUserType())));
    }

    @Test
    @DisplayName("令牌不存在时返回 400")
    void missingToken() throws Exception {
        when(oauth2TokenService.getAccessToken("missing")).thenReturn(null);

        mockMvc.perform(delete("/auth/oauth2-mcp-token/delete").param("accessToken", "missing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg", containsString("访问令牌不存在")));

        verify(oauth2TokenService, never()).removeAccessToken(any());
    }

    @Test
    @DisplayName("非 MCP 令牌不能删除")
    void rejectNonMcp() throws Exception {
        when(oauth2TokenService.getAccessToken("admin-tok")).thenReturn(token(UserTypeEnum.ADMIN.getCode()));

        mockMvc.perform(delete("/auth/oauth2-mcp-token/delete").param("accessToken", "admin-tok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg", containsString("只能删除 MCP")));

        verify(oauth2TokenService, never()).removeAccessToken(any());
    }

    @Test
    @DisplayName("吊销 MCP 令牌")
    void removeMcp() throws Exception {
        when(oauth2TokenService.getAccessToken("mcp-tok")).thenReturn(token(UserTypeEnum.MCP.getCode()));

        mockMvc.perform(delete("/auth/oauth2-mcp-token/delete").param("accessToken", "mcp-tok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(oauth2TokenService).removeAccessToken("mcp-tok");
    }
}
