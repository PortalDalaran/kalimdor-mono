package io.github.portaldalaran.kalimdor.infra.controller.admin.sms;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template.SmsTemplatePageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template.SmsTemplateSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template.SmsTemplateSendReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsTemplateDO;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsSendService;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsTemplateService;
import io.github.portaldalaran.kalimdor.infra.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link SmsTemplateController} 切片：创建校验、发送短信、导出不分页。
 * 导出时类型、状态、渠道编码留空，避免字典转换。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class SmsTemplateControllerTest extends MockMvcTestSupport {

    @Mock
    private SmsTemplateService smsTemplateService;
    @Mock
    private SmsSendService smsSendService;

    @InjectMocks
    private SmsTemplateController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static SmsTemplateSaveReqVO saveReq() {
        SmsTemplateSaveReqVO req = new SmsTemplateSaveReqVO();
        req.setType(1);
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        req.setCode("LOGIN");
        req.setName("登录验证码");
        req.setContent("验证码{code}");
        req.setApiTemplateId("SMS_1");
        req.setChannelId(3L);
        return req;
    }

    private static SmsTemplateDO template() {
        SmsTemplateDO template = new SmsTemplateDO();
        template.setId(7L);
        template.setName("登录验证码");
        template.setCode("LOGIN");
        return template;
    }

    @Test
    @DisplayName("创建短信模板返回编号")
    void create() throws Exception {
        when(smsTemplateService.createSmsTemplate(any())).thenReturn(7L);

        mockMvc.perform(post("/infra/sms-template/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(7));
    }

    @Test
    @DisplayName("模板名称为空时返回 400，且不调用服务")
    void missingName() throws Exception {
        SmsTemplateSaveReqVO req = saveReq();
        req.setName(null);

        mockMvc.perform(post("/infra/sms-template/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(smsTemplateService, never()).createSmsTemplate(any());
    }

    @Test
    @DisplayName("详情返回模板名称")
    void detail() throws Exception {
        when(smsTemplateService.getSmsTemplate(7L)).thenReturn(template());

        mockMvc.perform(get("/infra/sms-template/get").param("id", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("登录验证码"));
    }

    @Test
    @DisplayName("分页返回模板名称")
    void page() throws Exception {
        when(smsTemplateService.getSmsTemplatePage(any(SmsTemplatePageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(template()), 1L));

        mockMvc.perform(get("/infra/sms-template/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].name").value("登录验证码"));
    }

    @Test
    @DisplayName("批量删除把编号列表交给服务")
    void removeList() throws Exception {
        mockMvc.perform(delete("/infra/sms-template/delete-list").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(smsTemplateService).deleteSmsTemplateList(eq(List.of(1L, 2L)));
    }

    @Test
    @DisplayName("发送短信时用户编号传 null")
    void send() throws Exception {
        SmsTemplateSendReqVO req = new SmsTemplateSendReqVO();
        req.setMobile("13800000000");
        req.setTemplateCode("LOGIN");
        req.setTemplateParams(Map.of("code", "1234"));
        when(smsSendService.sendSingleSmsToAdmin(any(), any(), any(), any())).thenReturn(9L);

        mockMvc.perform(post("/infra/sms-template/send-sms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(9));

        verify(smsSendService).sendSingleSmsToAdmin(eq("13800000000"), isNull(), eq("LOGIN"),
                eq(Map.of("code", "1234")));
    }

    @Test
    @DisplayName("手机号为空时返回 400，且不发送")
    void missingMobile() throws Exception {
        SmsTemplateSendReqVO req = new SmsTemplateSendReqVO();
        req.setTemplateCode("LOGIN");

        mockMvc.perform(post("/infra/sms-template/send-sms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(smsSendService, never()).sendSingleSmsToAdmin(any(), any(), any(), any());
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页")
    void exportSetsPageSizeNone() throws Exception {
        when(smsTemplateService.getSmsTemplatePage(any(SmsTemplatePageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(template()), 1L));

        MvcResult result = mockMvc.perform(get("/infra/sms-template/export-excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(smsTemplateService).getSmsTemplatePage(argThat((SmsTemplatePageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
