package io.github.portaldalaran.kalimdor.system.controller.admin.mail;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.log.MailLogPageReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailLogDO;
import io.github.portaldalaran.kalimdor.system.service.mail.MailLogService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link MailLogController} 切片：分页与按编号查询模板标题。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class MailLogControllerTest extends MockMvcTestSupport {

    @Mock
    private MailLogService mailLogService;

    @InjectMocks
    private MailLogController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static MailLogDO row() {
        MailLogDO log = new MailLogDO();
        log.setId(9L);
        log.setTemplateTitle("您的验证码");
        return log;
    }

    @Test
    @DisplayName("分页返回模板标题")
    void page() throws Exception {
        when(mailLogService.getMailLogPage(any(MailLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        mockMvc.perform(get("/system/mail-log/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].templateTitle").value("您的验证码"));
    }

    @Test
    @DisplayName("按编号查询返回模板标题")
    void getById() throws Exception {
        when(mailLogService.getMailLog(9L)).thenReturn(row());

        mockMvc.perform(get("/system/mail-log/get").param("id", "9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.templateTitle").value("您的验证码"));
    }
}
