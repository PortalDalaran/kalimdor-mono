package io.github.portaldalaran.kalimdor.system.controller.admin.mail;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account.MailAccountPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account.MailAccountSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailAccountDO;
import io.github.portaldalaran.kalimdor.system.service.mail.MailAccountService;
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
 * {@link MailAccountController} 切片：邮箱格式校验与精简列表。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class MailAccountControllerTest extends MockMvcTestSupport {

    @Mock
    private MailAccountService mailAccountService;

    @InjectMocks
    private MailAccountController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static MailAccountSaveReqVO saveReq() {
        MailAccountSaveReqVO req = new MailAccountSaveReqVO();
        req.setMail("ops@kalimdor.cn");
        req.setUsername("ops");
        req.setPassword("secret");
        req.setHost("smtp.kalimdor.cn");
        req.setPort(465);
        req.setSslEnable(true);
        req.setStarttlsEnable(false);
        return req;
    }

    private static MailAccountDO account(Long id, String mail) {
        MailAccountDO account = new MailAccountDO();
        account.setId(id);
        account.setMail(mail);
        return account;
    }

    @Test
    @DisplayName("创建邮箱账号返回编号")
    void create() throws Exception {
        when(mailAccountService.createMailAccount(any())).thenReturn(3L);

        mockMvc.perform(post("/system/mail-account/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    @DisplayName("邮箱格式错误时返回 400，且不调用服务")
    void invalidMail() throws Exception {
        MailAccountSaveReqVO req = saveReq();
        req.setMail("not-an-email");

        mockMvc.perform(post("/system/mail-account/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(mailAccountService, never()).createMailAccount(any());
    }

    @Test
    @DisplayName("分页返回邮箱")
    void page() throws Exception {
        when(mailAccountService.getMailAccountPage(any(MailAccountPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(account(3L, "ops@kalimdor.cn")), 1L));

        mockMvc.perform(get("/system/mail-account/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].mail").value("ops@kalimdor.cn"));
    }

    @Test
    @DisplayName("精简列表返回编号和邮箱")
    void simpleList() throws Exception {
        when(mailAccountService.getMailAccountList()).thenReturn(List.of(account(3L, "ops@kalimdor.cn")));

        mockMvc.perform(get("/system/mail-account/simple-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(3))
                .andExpect(jsonPath("$.data[0].mail").value("ops@kalimdor.cn"));
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void remove() throws Exception {
        mockMvc.perform(delete("/system/mail-account/delete").param("id", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(mailAccountService).deleteMailAccount(3L);
    }
}
