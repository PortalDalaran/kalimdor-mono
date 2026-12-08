package io.github.portaldalaran.kalimdor.system.controller.admin.mail;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template.MailTemplateSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template.MailTemplateSendReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailTemplateDO;
import io.github.portaldalaran.kalimdor.system.service.mail.MailSendService;
import io.github.portaldalaran.kalimdor.system.service.mail.MailTemplateService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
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
 * {@link MailTemplateController} 切片：创建校验。发送接口依赖登录用户，只测参数失败路径。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class MailTemplateControllerTest extends MockMvcTestSupport {

    @Mock
    private MailTemplateService mailTemplateService;

    @Mock
    private MailSendService mailSendService;

    @InjectMocks
    private MailTemplateController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static MailTemplateSaveReqVO saveReq() {
        MailTemplateSaveReqVO req = new MailTemplateSaveReqVO();
        req.setName("验证码");
        req.setCode("verify-code");
        req.setAccountId(3L);
        req.setTitle("您的验证码");
        req.setContent("验证码 {code}");
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        return req;
    }

    private static MailTemplateDO template(Long id, String name) {
        MailTemplateDO template = new MailTemplateDO();
        template.setId(id);
        template.setName(name);
        return template;
    }

    @Test
    @DisplayName("创建邮件模板返回编号")
    void create() throws Exception {
        when(mailTemplateService.createMailTemplate(any())).thenReturn(7L);

        mockMvc.perform(post("/system/mail-template/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(7));
    }

    @Test
    @DisplayName("标题为空时返回 400，且不调用服务")
    void blankTitle() throws Exception {
        MailTemplateSaveReqVO req = saveReq();
        req.setTitle("");

        mockMvc.perform(post("/system/mail-template/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(mailTemplateService, never()).createMailTemplate(any());
    }

    @Test
    @DisplayName("精简列表返回模板名")
    void simpleList() throws Exception {
        when(mailTemplateService.getMailTemplateList()).thenReturn(List.of(template(7L, "验证码")));

        mockMvc.perform(get("/system/mail-template/simple-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("验证码"));
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void remove() throws Exception {
        mockMvc.perform(delete("/system/mail-template/delete").param("id", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(mailTemplateService).deleteMailTemplate(7L);
    }

    @Test
    @DisplayName("发送邮件缺少收件人时返回 400，且不调用发送服务")
    void sendMissingRecipients() throws Exception {
        MailTemplateSendReqVO req = new MailTemplateSendReqVO();
        req.setTemplateCode("verify-code");

        mockMvc.perform(post("/system/mail-template/send-mail")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(mailSendService, never()).sendSingleMailToAdmin(any(), any(), any(), any(), any(), any());
    }
}
