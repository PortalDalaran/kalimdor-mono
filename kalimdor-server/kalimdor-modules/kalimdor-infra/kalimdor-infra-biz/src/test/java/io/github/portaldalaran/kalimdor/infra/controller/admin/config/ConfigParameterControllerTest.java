package io.github.portaldalaran.kalimdor.infra.controller.admin.config;

import cn.idev.excel.FastExcelFactory;
import io.github.portaldalaran.kalimdor.framework.core.api.dict.DictDataCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.api.dict.dto.DictDataRespDTO;
import io.github.portaldalaran.kalimdor.framework.core.helper.DictHelper;
import io.github.portaldalaran.kalimdor.framework.fio.excel.vo.ImportExcelRespVO;
import io.github.portaldalaran.kalimdor.infra.constants.DictTypeConstants;
import io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter.ConfigParameterCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter.ConfigParameterExcelVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter.ConfigParameterExportReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter.ConfigParameterPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter.ConfigParameterQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigParameterDO;
import io.github.portaldalaran.kalimdor.infra.enums.config.ConfigTypeEnum;
import io.github.portaldalaran.kalimdor.infra.service.config.ConfigParameterService;
import io.github.portaldalaran.kalimdor.infra.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.infra.support.QueryCriteriaChecks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link ConfigParameterController} 切片：创建校验、按键取值、导入模板和导入，
 * 以及 {@code @RequestQueryParam} 的列表、分页和导出。
 * 导入的类型和可见性走字典，单测里临时种上后清掉。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class ConfigParameterControllerTest extends MockMvcTestSupport {

    @Mock
    private ConfigParameterService<ConfigParameterDO> configParameterService;

    @InjectMocks
    private ConfigParameterController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static ConfigParameterCreateReqVO createReq() {
        ConfigParameterCreateReqVO req = new ConfigParameterCreateReqVO();
        req.setCategory("biz");
        req.setType(1);
        req.setName("站点名");
        req.setConfigKey("site.name");
        req.setValue("星光之地");
        req.setVisible(true);
        return req;
    }

    private static ConfigParameterDO row(Boolean visible) {
        ConfigParameterDO row = new ConfigParameterDO();
        row.setConfigKey("site.name");
        row.setValue("星光之地");
        row.setVisible(visible);
        return row;
    }

    @Test
    @DisplayName("创建参数返回编号")
    void createParameter() throws Exception {
        when(configParameterService.create(any(ConfigParameterCreateReqVO.class))).thenReturn(6L);

        mockMvc.perform(post("/infra/config-parameter/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(createReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(6));
    }

    @Test
    @DisplayName("参数键为空时返回 400，且不调用服务")
    void missingKey() throws Exception {
        ConfigParameterCreateReqVO req = createReq();
        req.setConfigKey(null);

        mockMvc.perform(post("/infra/config-parameter/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(configParameterService, never()).create(any());
    }

    @Test
    @DisplayName("键不存在时返回空值")
    void keyMissing() throws Exception {
        when(configParameterService.getConfigByKey("missing")).thenReturn(null);

        mockMvc.perform(get("/infra/config-parameter/get-config-by-key").param("key", "missing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("可见参数返回键值")
    void visibleValue() throws Exception {
        when(configParameterService.getConfigByKey("site.name")).thenReturn(row(true));

        mockMvc.perform(get("/infra/config-parameter/get-config-by-key").param("key", "site.name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("星光之地"));
    }

    @Test
    @DisplayName("不可见参数返回业务错误码")
    void hiddenValue() throws Exception {
        when(configParameterService.getConfigByKey("site.name")).thenReturn(row(false));

        mockMvc.perform(get("/infra/config-parameter/get-config-by-key").param("key", "site.name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ErrorCodeConstants.CONFIG_GET_VALUE_ERROR_IF_VISIBLE.getCode()));
    }

    @Test
    @DisplayName("导入模板写出空表")
    void importTemplate() throws Exception {
        MvcResult result = mockMvc.perform(get("/infra/config-parameter/import-excel-template"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
    }

    @Test
    @DisplayName("导入把解析后的参数和 mode 交给服务")
    void importExcel() throws Exception {
        seedConfigDict();
        try {
            when(configParameterService.importExcel(anyList(), eq("auto"))).thenReturn(ImportExcelRespVO.builder().build());
            ConfigParameterExcelVO row = new ConfigParameterExcelVO();
            row.setName("站点名");
            row.setConfigKey("site.name");
            row.setValue("星光之地");
            row.setType(ConfigTypeEnum.SYSTEM.getCode());
            row.setVisible(true);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            FastExcelFactory.write(out, ConfigParameterExcelVO.class).sheet("sheet1").doWrite(List.of(row));

            mockMvc.perform(multipart("/infra/config-parameter/import-excel")
                            .file(new MockMultipartFile("file", "config.xlsx",
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", out.toByteArray())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0));

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<ConfigParameterExcelVO>> captor = ArgumentCaptor.forClass(List.class);
            verify(configParameterService).importExcel(captor.capture(), eq("auto"));
            ConfigParameterExcelVO parsed = captor.getValue().get(0);
            assertEquals("site.name", parsed.getConfigKey());
            assertEquals(ConfigTypeEnum.SYSTEM.getCode(), parsed.getType());
            assertEquals(Boolean.TRUE, parsed.getVisible());
        } finally {
            DictHelper.init(null);
            DictHelper.clearCache();
        }
    }

    @Test
    @DisplayName("列表把 configKey@eq 写成条件并返回名称")
    void listByKey() throws Exception {
        ConfigParameterDO row = new ConfigParameterDO();
        row.setName("站点名");
        row.setConfigKey("site.name");
        when(configParameterService.getList(any(ConfigParameterQueryReqVO.class))).thenReturn(List.of(row));

        mockMvc.perform(get("/infra/config-parameter/list").param("configKey@eq", "site.name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].name").value("站点名"));

        ArgumentCaptor<ConfigParameterQueryReqVO> captor = ArgumentCaptor.forClass(ConfigParameterQueryReqVO.class);
        verify(configParameterService).getList(captor.capture());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "configKey", "eq", "site.name");
        assertNull(captor.getValue().getConfigKey());
    }

    @Test
    @DisplayName("精简列表按分组等值绑定")
    void simpleListByCategory() throws Exception {
        ConfigParameterDO row = new ConfigParameterDO();
        row.setName("站点名");
        row.setCategory("biz");
        when(configParameterService.getList(any(ConfigParameterQueryReqVO.class))).thenReturn(List.of(row));

        mockMvc.perform(get("/infra/config-parameter/simple-list").param("category", "biz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("站点名"));

        ArgumentCaptor<ConfigParameterQueryReqVO> captor = ArgumentCaptor.forClass(ConfigParameterQueryReqVO.class);
        verify(configParameterService).getList(captor.capture());
        assertEquals("biz", captor.getValue().getCategory());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "category", "", "biz");
    }

    @Test
    @DisplayName("分页写入页码和 name@like")
    void pageByName() throws Exception {
        ConfigParameterDO row = new ConfigParameterDO();
        row.setName("站点名");
        when(configParameterService.page(any(ConfigParameterPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row), 1L));

        mockMvc.perform(get("/infra/config-parameter/page")
                        .param("name@like", "站点")
                        .param("pageNo", "2")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].name").value("站点名"));

        ArgumentCaptor<ConfigParameterPageReqVO> captor = ArgumentCaptor.forClass(ConfigParameterPageReqVO.class);
        verify(configParameterService).page(captor.capture());
        assertEquals(2, captor.getValue().getPageNo());
        assertEquals(10, captor.getValue().getPageSize());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "name", "like", "站点");
    }

    @Test
    @DisplayName("导出按条件取数并使用传入文件名")
    void exportExcel() throws Exception {
        ConfigParameterDO row = new ConfigParameterDO();
        row.setName("站点名");
        row.setConfigKey("site.name");
        when(configParameterService.getList(any(ConfigParameterQueryReqVO.class))).thenReturn(List.of(row));

        MvcResult result = mockMvc.perform(get("/infra/config-parameter/export-excel")
                        .param("configKey@eq", "site.name")
                        .param("exportFileName", "站点参数"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);

        ArgumentCaptor<ConfigParameterQueryReqVO> captor = ArgumentCaptor.forClass(ConfigParameterQueryReqVO.class);
        verify(configParameterService).getList(captor.capture());
        ConfigParameterExportReqVO query = (ConfigParameterExportReqVO) captor.getValue();
        assertEquals("站点参数", query.getExportFileName());
        assertEquals("sheet1", query.getExportSheetName());
        QueryCriteriaChecks.assertCriteria(query, "configKey", "eq", "site.name");
    }

    /**
     * 参数类型和是否可见的字典。只在导入用例里种，结束时清掉。
     */
    private void seedConfigDict() {
        DictDataCommonApi api = mock(DictDataCommonApi.class);
        when(api.getDictDataList(any())).thenAnswer(invocation -> switch (invocation.getArgument(0, String.class)) {
            case DictTypeConstants.CONFIG_TYPE -> List.of(dict("1", "系统内置"), dict("2", "自定义"));
            case DictTypeConstants.BOOLEAN_STRING -> List.of(dict("true", "是"), dict("false", "否"));
            default -> List.of();
        });
        DictHelper.init(api);
        DictHelper.clearCache();
    }

    private DictDataRespDTO dict(String value, String label) {
        DictDataRespDTO row = new DictDataRespDTO();
        row.setValue(value);
        row.setLabel(label);
        return row;
    }
}
