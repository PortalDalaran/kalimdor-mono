package io.github.portaldalaran.kalimdor.infra.controller.admin.logger;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.errorlog.ErrorLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.ErrorLogDO;
import io.github.portaldalaran.kalimdor.infra.service.logger.ErrorLogService;
import io.github.portaldalaran.kalimdor.infra.support.MockMvcTestSupport;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link ErrorLogController} 切片：处理状态、分页与导出。没有登录用户时处理人编号为 null。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class ErrorLogControllerTest extends MockMvcTestSupport {

    @Mock
    private ErrorLogService errorLogService;

    @InjectMocks
    private ErrorLogController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static ErrorLogDO row() {
        ErrorLogDO log = new ErrorLogDO();
        log.setId(6L);
        log.setExceptionMessage("空指针");
        log.setRequestUrl("/admin-api/system/user/get");
        return log;
    }

    @Test
    @DisplayName("标记处理把当前用户编号交给服务")
    void updateProcessStatus() throws Exception {
        mockMvc.perform(put("/infra/error-log/update-status")
                        .param("id", "6")
                        .param("processStatus", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(errorLogService).updateErrorLogProcess(eq(6L), eq(1), isNull());
    }

    @Test
    @DisplayName("分页返回异常信息")
    void page() throws Exception {
        when(errorLogService.getErrorLogPage(any(ErrorLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        mockMvc.perform(get("/infra/error-log/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].exceptionMessage").value("空指针"));
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页，用户类型和处理状态为空时仍写出 Excel")
    void exportSetsPageSizeNone() throws Exception {
        when(errorLogService.getErrorLogPage(any(ErrorLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        MvcResult result = mockMvc.perform(get("/infra/error-log/export-excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(errorLogService).getErrorLogPage(argThat((ErrorLogPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
