package io.github.portaldalaran.kalimdor.auth.controller.admin.logger;

import io.github.portaldalaran.kalimdor.auth.controller.admin.logger.vo.LoginLogPageReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.logger.LoginLogDO;
import io.github.portaldalaran.kalimdor.auth.service.logger.LoginLogService;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link LoginLogController} 切片：分页与导出不分页。日志类型和结果留空，避免字典转换。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class LoginLogControllerTest extends MockMvcTestSupport {

    @Mock
    private LoginLogService loginLogService;

    @InjectMocks
    private LoginLogController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static LoginLogDO row() {
        LoginLogDO log = new LoginLogDO();
        log.setId(4L);
        log.setUsername("admin");
        return log;
    }

    @Test
    @DisplayName("分页返回用户名")
    void page() throws Exception {
        when(loginLogService.getLoginLogPage(any(LoginLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        mockMvc.perform(get("/auth/login-log/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].username").value("admin"));
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页")
    void exportSetsPageSizeNone() throws Exception {
        when(loginLogService.getLoginLogPage(any(LoginLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        MvcResult result = mockMvc.perform(get("/auth/login-log/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(loginLogService).getLoginLogPage(argThat((LoginLogPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
