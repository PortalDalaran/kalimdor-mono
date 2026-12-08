package io.github.portaldalaran.kalimdor.infra.controller.admin.job;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.job.vo.log.JobLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.job.JobLogDO;
import io.github.portaldalaran.kalimdor.infra.service.job.JobLogService;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link JobLogController} 切片：详情、分页、导出不分页。任务状态留空，避免字典转换。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class JobLogControllerTest extends MockMvcTestSupport {

    @Mock
    private JobLogService jobLogService;

    @InjectMocks
    private JobLogController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static JobLogDO row() {
        JobLogDO log = new JobLogDO();
        log.setId(4L);
        log.setHandlerName("accessLogCleanJob");
        return log;
    }

    @Test
    @DisplayName("详情返回处理器名字")
    void detail() throws Exception {
        when(jobLogService.getJobLog(4L)).thenReturn(row());

        mockMvc.perform(get("/infra/job-log/get").param("id", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.handlerName").value("accessLogCleanJob"));
    }

    @Test
    @DisplayName("分页返回处理器名字")
    void page() throws Exception {
        when(jobLogService.getJobLogPage(any(JobLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        mockMvc.perform(get("/infra/job-log/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].handlerName").value("accessLogCleanJob"));
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页")
    void exportSetsPageSizeNone() throws Exception {
        when(jobLogService.getJobLogPage(any(JobLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        MvcResult result = mockMvc.perform(get("/infra/job-log/export-excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(jobLogService).getJobLogPage(argThat((JobLogPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
