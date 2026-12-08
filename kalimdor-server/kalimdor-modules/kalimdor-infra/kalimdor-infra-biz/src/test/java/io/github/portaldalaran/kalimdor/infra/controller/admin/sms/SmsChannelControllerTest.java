package io.github.portaldalaran.kalimdor.infra.controller.admin.sms;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel.SmsChannelPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel.SmsChannelSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsChannelDO;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsChannelService;
import io.github.portaldalaran.kalimdor.infra.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link SmsChannelController} 切片：创建校验，以及精简列表按编号排序。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class SmsChannelControllerTest extends MockMvcTestSupport {

    @Mock
    private SmsChannelService smsChannelService;

    @InjectMocks
    private SmsChannelController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static SmsChannelSaveReqVO saveReq() {
        SmsChannelSaveReqVO req = new SmsChannelSaveReqVO();
        req.setSignature("芋道");
        req.setCode("ALIYUN");
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        req.setApiKey("ak");
        return req;
    }

    private static SmsChannelDO channel(Long id, String signature) {
        SmsChannelDO channel = new SmsChannelDO();
        channel.setId(id);
        channel.setSignature(signature);
        channel.setCode("ALIYUN");
        return channel;
    }

    @Test
    @DisplayName("创建短信渠道返回编号")
    void create() throws Exception {
        when(smsChannelService.createSmsChannel(any())).thenReturn(3L);

        mockMvc.perform(post("/infra/sms-channel/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    @DisplayName("签名为空时返回 400，且不调用服务")
    void missingSignature() throws Exception {
        SmsChannelSaveReqVO req = saveReq();
        req.setSignature(null);

        mockMvc.perform(post("/infra/sms-channel/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(smsChannelService, never()).createSmsChannel(any());
    }

    @Test
    @DisplayName("回调地址格式错误时返回 400")
    void invalidCallbackUrl() throws Exception {
        SmsChannelSaveReqVO req = saveReq();
        req.setCallbackUrl("not-a-url");

        mockMvc.perform(post("/infra/sms-channel/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("分页返回签名")
    void page() throws Exception {
        when(smsChannelService.getSmsChannelPage(any(SmsChannelPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(channel(3L, "芋道")), 1L));

        mockMvc.perform(get("/infra/sms-channel/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].signature").value("芋道"));
    }

    @Test
    @DisplayName("精简列表按编号升序")
    void simpleListSortedById() throws Exception {
        when(smsChannelService.getSmsChannelList()).thenReturn(new ArrayList<>(List.of(
                channel(2L, "后"),
                channel(1L, "先"))));

        mockMvc.perform(get("/infra/sms-channel/simple-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].signature").value("先"))
                .andExpect(jsonPath("$.data[1].signature").value("后"));
    }

    @Test
    @DisplayName("批量删除把编号列表交给服务")
    void removeList() throws Exception {
        mockMvc.perform(delete("/infra/sms-channel/delete-list").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(smsChannelService).deleteSmsChannelList(eq(List.of(1L, 2L)));
    }
}
