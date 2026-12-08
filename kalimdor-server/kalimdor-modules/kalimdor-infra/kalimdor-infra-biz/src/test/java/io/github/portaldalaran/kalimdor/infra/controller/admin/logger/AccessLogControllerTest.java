package io.github.portaldalaran.kalimdor.infra.controller.admin.logger;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.accesslog.AccessLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.AccessLogDO;
import io.github.portaldalaran.kalimdor.infra.service.logger.AccessLogService;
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
 * {@link AccessLogController} 切片：分页与导出不分页。用户类型和操作分类留空，避免字典转换。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class AccessLogControllerTest extends MockMvcTestSupport {

    @Mock
    private AccessLogService accessLogService;

    @InjectMocks
    private AccessLogController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static AccessLogDO row() {
        AccessLogDO log = new AccessLogDO();
        log.setId(5L);
        log.setRequestUrl("/admin-api/system/user/page");
        return log;
    }

    @Test
    @DisplayName("分页返回请求地址")
    void page() throws Exception {
        when(accessLogService.getAccessLogPage(any(AccessLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        mockMvc.perform(get("/infra/access-log/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].requestUrl").value("/admin-api/system/user/page"));
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页")
    void exportSetsPageSizeNone() throws Exception {
        when(accessLogService.getAccessLogPage(any(AccessLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        MvcResult result = mockMvc.perform(get("/infra/access-log/export-excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(accessLogService).getAccessLogPage(argThat((AccessLogPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
