package io.github.portaldalaran.kalimdor.system.controller.admin.dict;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data.DictDataPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data.DictDataSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictDataDO;
import io.github.portaldalaran.kalimdor.system.service.dict.DictDataService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link DictDataController} 切片：校验、精简列表只查启用，以及导出不分页。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class DictDataControllerTest extends MockMvcTestSupport {

    @Mock
    private DictDataService dictDataService;

    @InjectMocks
    private DictDataController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static DictDataSaveReqVO saveReq() {
        DictDataSaveReqVO req = new DictDataSaveReqVO();
        req.setSort(1);
        req.setLabel("男");
        req.setValue("1");
        req.setDictType("system_user_sex");
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        return req;
    }

    private static DictDataDO row(Long id, String label) {
        DictDataDO data = new DictDataDO();
        data.setId(id);
        data.setLabel(label);
        data.setValue("1");
        data.setDictType("system_user_sex");
        return data;
    }

    @Test
    @DisplayName("创建字典数据返回编号")
    void create() throws Exception {
        when(dictDataService.createDictData(any())).thenReturn(11L);

        mockMvc.perform(post("/system/dict-data/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(11));
    }

    @Test
    @DisplayName("标签为空时返回 400，且不调用服务")
    void blankLabel() throws Exception {
        DictDataSaveReqVO req = saveReq();
        req.setLabel("");

        mockMvc.perform(post("/system/dict-data/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(dictDataService, never()).createDictData(any());
    }

    @Test
    @DisplayName("状态不在枚举内时返回 400")
    void illegalStatus() throws Exception {
        DictDataSaveReqVO req = saveReq();
        req.setStatus(9);

        mockMvc.perform(post("/system/dict-data/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("精简列表只查启用且不限类型")
    void simpleListEnabledOnly() throws Exception {
        when(dictDataService.getDictDataList(eq(CommonStatusEnum.ENABLE.getCode()), isNull()))
                .thenReturn(List.of(row(11L, "男")));

        mockMvc.perform(get("/system/dict-data/simple-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].label").value("男"))
                .andExpect(jsonPath("$.data[0].dictType").value("system_user_sex"));

        verify(dictDataService).getDictDataList(eq(CommonStatusEnum.ENABLE.getCode()), isNull());
    }

    @Test
    @DisplayName("分页返回标签")
    void page() throws Exception {
        when(dictDataService.getDictDataPage(any(DictDataPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row(11L, "男")), 1L));

        mockMvc.perform(get("/system/dict-data/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].label").value("男"));
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void remove() throws Exception {
        mockMvc.perform(delete("/system/dict-data/delete").param("id", "11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(dictDataService).deleteDictData(11L);
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页，状态为空时仍写出 Excel")
    void exportSetsPageSizeNone() throws Exception {
        when(dictDataService.getDictDataPage(any(DictDataPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row(11L, "男")), 1L));

        MvcResult result = mockMvc.perform(get("/system/dict-data/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(dictDataService).getDictDataPage(argThat((DictDataPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
