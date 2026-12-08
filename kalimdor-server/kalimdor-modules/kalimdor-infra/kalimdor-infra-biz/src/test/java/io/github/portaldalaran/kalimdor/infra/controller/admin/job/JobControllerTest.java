package io.github.portaldalaran.kalimdor.infra.controller.admin.job;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.job.vo.job.JobPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.job.vo.job.JobSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.job.JobDO;
import io.github.portaldalaran.kalimdor.infra.service.job.JobService;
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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link JobController} 切片：创建校验、触发、同步、下次执行时间、导出不分页。
 * 导出时任务状态留空，避免字典转换。下次执行时间走真实 {@code CronUtils}。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class JobControllerTest extends MockMvcTestSupport {

    @Mock
    private JobService jobService;

    @InjectMocks
    private JobController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static JobSaveReqVO saveReq() {
        JobSaveReqVO req = new JobSaveReqVO();
        req.setName("清理日志");
        req.setHandlerName("accessLogCleanJob");
        req.setCronExpression("0 0 12 * * ?");
        req.setRetryCount(0);
        req.setRetryInterval(0);
        return req;
    }

    private static JobDO job(String cron) {
        JobDO job = new JobDO();
        job.setId(8L);
        job.setName("清理日志");
        job.setHandlerName("accessLogCleanJob");
        job.setCronExpression(cron);
        return job;
    }

    @Test
    @DisplayName("创建定时任务返回编号")
    void create() throws Exception {
        when(jobService.createJob(any())).thenReturn(8L);

        mockMvc.perform(post("/infra/job/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(8));
    }

    @Test
    @DisplayName("CRON 为空时返回 400，且不调用服务")
    void missingCron() throws Exception {
        JobSaveReqVO req = saveReq();
        req.setCronExpression(null);

        mockMvc.perform(post("/infra/job/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(jobService, never()).createJob(any());
    }

    @Test
    @DisplayName("更新状态把编号和状态交给服务")
    void updateStatus() throws Exception {
        mockMvc.perform(put("/infra/job/update-status").param("id", "8").param("status", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(jobService).updateJobStatus(8L, 2);
    }

    @Test
    @DisplayName("触发任务把编号交给服务")
    void trigger() throws Exception {
        mockMvc.perform(put("/infra/job/trigger").param("id", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(jobService).triggerJob(8L);
    }

    @Test
    @DisplayName("同步任务调用服务")
    void sync() throws Exception {
        mockMvc.perform(post("/infra/job/sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(jobService).syncJob();
    }

    @Test
    @DisplayName("分页返回任务名称")
    void page() throws Exception {
        when(jobService.getJobPage(any(JobPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(job("0 0 12 * * ?")), 1L));

        mockMvc.perform(get("/infra/job/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].name").value("清理日志"));
    }

    @Test
    @DisplayName("任务不存在时下次执行时间为空列表")
    void nextTimesWhenMissing() throws Exception {
        when(jobService.getJob(8L)).thenReturn(null);

        mockMvc.perform(get("/infra/job/get_next_times").param("id", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    @DisplayName("合法 CRON 返回指定条数的下次执行时间")
    void nextTimes() throws Exception {
        when(jobService.getJob(8L)).thenReturn(job("0 0 12 * * ?"));

        mockMvc.perform(get("/infra/job/get_next_times").param("id", "8").param("count", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data", hasSize(2)));
    }

    @Test
    @DisplayName("非法 CRON 返回 500")
    void invalidCron() throws Exception {
        when(jobService.getJob(8L)).thenReturn(job("not-a-cron"));

        mockMvc.perform(get("/infra/job/get_next_times").param("id", "8").param("count", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("批量删除把编号列表交给服务")
    void removeList() throws Exception {
        mockMvc.perform(delete("/infra/job/delete-list").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(jobService).deleteJobList(eq(List.of(1L, 2L)));
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页")
    void exportSetsPageSizeNone() throws Exception {
        when(jobService.getJobPage(any(JobPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(job("0 0 12 * * ?")), 1L));

        MvcResult result = mockMvc.perform(get("/infra/job/export-excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(jobService).getJobPage(argThat((JobPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
