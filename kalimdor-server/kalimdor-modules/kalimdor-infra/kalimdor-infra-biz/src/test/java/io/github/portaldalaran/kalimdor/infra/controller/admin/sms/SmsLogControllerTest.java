package io.github.portaldalaran.kalimdor.infra.controller.admin.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.log.SmsLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsLogDO;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsLogService;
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
 * {@link SmsLogController} 切片：分页与导出不分页。
 * 模板类型、用户类型、发送状态、接收状态留空，避免字典转换。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class SmsLogControllerTest extends MockMvcTestSupport {

    @Mock
    private SmsLogService smsLogService;

    @InjectMocks
    private SmsLogController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static SmsLogDO row() {
        SmsLogDO log = new SmsLogDO();
        log.setId(8L);
        log.setMobile("13800000000");
        return log;
    }

    @Test
    @DisplayName("分页返回手机号")
    void page() throws Exception {
        when(smsLogService.getSmsLogPage(any(SmsLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        mockMvc.perform(get("/infra/sms-log/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].mobile").value("13800000000"));
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页")
    void exportSetsPageSizeNone() throws Exception {
        when(smsLogService.getSmsLogPage(any(SmsLogPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row()), 1L));

        MvcResult result = mockMvc.perform(get("/infra/sms-log/export-excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(smsLogService).getSmsLogPage(argThat((SmsLogPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
