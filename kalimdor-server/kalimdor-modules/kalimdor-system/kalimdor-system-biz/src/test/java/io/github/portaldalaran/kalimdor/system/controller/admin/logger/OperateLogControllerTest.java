package io.github.portaldalaran.kalimdor.system.controller.admin.logger;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.logger.vo.OperateLogPageReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.logger.OperateLogDO;
import io.github.portaldalaran.kalimdor.system.service.logger.OperateLogService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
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
 * {@link OperateLogController} 切片：分页字段与导出不分页。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class OperateLogControllerTest extends MockMvcTestSupport {

    @Mock
    private OperateLogService operateLogService;

    @InjectMocks
    private OperateLogController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static OperateLogDO row() {
        OperateLogDO log = new OperateLogDO();
        log.setId(4L);
        log.setType("用户");
        log.setSubType("创建");
        log.setBizId(1L);
        return log;
    }

    @Test
    @DisplayName("分页返回操作名")
    void page() throws Exception {
        when(operateLogService.getOperateLogPage(any(OperateLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        mockMvc.perform(get("/system/operate-log/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].subType").value("创建"))
                .andExpect(jsonPath("$.data.list[0].type").value("用户"));
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页")
    void exportSetsPageSizeNone() throws Exception {
        when(operateLogService.getOperateLogPage(any(OperateLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        MvcResult result = mockMvc.perform(get("/system/operate-log/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(operateLogService).getOperateLogPage(argThat((OperateLogPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
