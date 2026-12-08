package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.client.OAuth2ClientPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.client.OAuth2ClientSaveReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2ClientDO;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2ClientService;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link OAuth2ClientController} 切片：创建校验、分页、删除。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class OAuth2ClientControllerTest extends MockMvcTestSupport {

    @Mock
    private OAuth2ClientService oAuth2ClientService;

    @InjectMocks
    private OAuth2ClientController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static OAuth2ClientSaveReqVO saveReq() {
        OAuth2ClientSaveReqVO req = new OAuth2ClientSaveReqVO();
        req.setClientId("default");
        req.setSecret("secret");
        req.setName("默认客户端");
        req.setLogo("https://example.com/logo.png");
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        req.setAccessTokenValiditySeconds(1800);
        req.setRefreshTokenValiditySeconds(2592000);
        req.setRedirectUris(List.of("https://example.com/callback"));
        req.setAuthorizedGrantTypes(List.of("authorization_code"));
        return req;
    }

    @Test
    @DisplayName("创建客户端返回编号")
    void createClient() throws Exception {
        when(oAuth2ClientService.createOAuth2Client(any())).thenReturn(3L);

        mockMvc.perform(post("/auth/oauth2-client/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    @DisplayName("重定向地址格式错误时返回 400，且不调用服务")
    void invalidRedirect() throws Exception {
        OAuth2ClientSaveReqVO req = saveReq();
        req.setRedirectUris(List.of("not-a-url"));

        mockMvc.perform(post("/auth/oauth2-client/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(oAuth2ClientService, never()).createOAuth2Client(any());
    }

    @Test
    @DisplayName("分页返回应用名")
    void page() throws Exception {
        OAuth2ClientDO client = new OAuth2ClientDO();
        client.setId(3L);
        client.setName("默认客户端");
        when(oAuth2ClientService.getOAuth2ClientPage(any(OAuth2ClientPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(client), 1L));

        mockMvc.perform(get("/auth/oauth2-client/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].name").value("默认客户端"));
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void removeClient() throws Exception {
        mockMvc.perform(delete("/auth/oauth2-client/delete").param("id", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(oAuth2ClientService).deleteOAuth2Client(3L);
    }
}
