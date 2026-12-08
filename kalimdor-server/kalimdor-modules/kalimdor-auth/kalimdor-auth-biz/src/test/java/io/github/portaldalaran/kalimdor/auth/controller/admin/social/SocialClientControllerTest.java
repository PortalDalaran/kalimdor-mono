package io.github.portaldalaran.kalimdor.auth.controller.admin.social;

import io.github.portaldalaran.kalimdor.auth.api.social.SocialClientApi;
import io.github.portaldalaran.kalimdor.auth.api.social.dto.SocialWxaSubscribeMessageSendReqDTO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.client.SocialClientPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.client.SocialClientSaveReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.social.SocialClientDO;
import io.github.portaldalaran.kalimdor.auth.service.social.SocialClientService;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link SocialClientController} 切片：创建校验、分页、发送订阅消息。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class SocialClientControllerTest extends MockMvcTestSupport {

    @Mock
    private SocialClientService socialClientService;
    @Mock
    private SocialClientApi socialClientApi;

    @InjectMocks
    private SocialClientController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static SocialClientSaveReqVO saveReq() {
        SocialClientSaveReqVO req = new SocialClientSaveReqVO();
        req.setName("微信小程序");
        req.setSocialType(34);
        req.setUserType(UserTypeEnum.MEMBER.getCode());
        req.setClientId("wx-app");
        req.setClientSecret("secret");
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        return req;
    }

    @Test
    @DisplayName("创建社交客户端返回编号")
    void createClient() throws Exception {
        when(socialClientService.createSocialClient(any())).thenReturn(5L);

        mockMvc.perform(post("/auth/social-client/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(5));
    }

    @Test
    @DisplayName("应用名为空时返回 400，且不调用服务")
    void missingName() throws Exception {
        SocialClientSaveReqVO req = saveReq();
        req.setName(null);

        mockMvc.perform(post("/auth/social-client/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(socialClientService, never()).createSocialClient(any());
    }

    @Test
    @DisplayName("分页返回应用名")
    void page() throws Exception {
        SocialClientDO client = new SocialClientDO();
        client.setId(5L);
        client.setName("微信小程序");
        when(socialClientService.getSocialClientPage(any(SocialClientPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(client), 1L));

        mockMvc.perform(get("/auth/social-client/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].name").value("微信小程序"));
    }

    @Test
    @DisplayName("发送订阅消息把请求交给 API")
    void sendSubscribe() throws Exception {
        SocialWxaSubscribeMessageSendReqDTO req = new SocialWxaSubscribeMessageSendReqDTO();
        req.setUserId(8L);
        req.setUserType(UserTypeEnum.MEMBER.getCode());
        req.setTemplateTitle("登录提醒");

        mockMvc.perform(post("/auth/social-client/send-subscribe-message")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk());

        ArgumentCaptor<SocialWxaSubscribeMessageSendReqDTO> captor =
                ArgumentCaptor.forClass(SocialWxaSubscribeMessageSendReqDTO.class);
        verify(socialClientApi).sendWxaSubscribeMessage(captor.capture());
        assertEquals("登录提醒", captor.getValue().getTemplateTitle());
        assertEquals(8L, captor.getValue().getUserId());
    }
}
