package io.github.portaldalaran.kalimdor.infra.controller.admin.config;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging.ConfigPagingCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging.ConfigPagingPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging.ConfigPagingQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging.ConfigPagingSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigPagingDO;
import io.github.portaldalaran.kalimdor.infra.enums.config.ConfigTypeEnum;
import io.github.portaldalaran.kalimdor.infra.service.config.ConfigPagingService;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link ConfigPagingController} 切片：创建校验、保存自定义配置时改写类型，
 * 以及 {@code @RequestQueryParam} 的列表和分页。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class ConfigPagingControllerTest extends MockMvcTestSupport {

    @Mock
    private ConfigPagingService<ConfigPagingDO> configPagingService;

    @InjectMocks
    private ConfigPagingController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static ConfigPagingCreateReqVO createReq() {
        ConfigPagingCreateReqVO req = new ConfigPagingCreateReqVO();
        req.setModelName("用户");
        req.setModelCode("system_user");
        req.setType(ConfigTypeEnum.SYSTEM.code());
        return req;
    }

    @Test
    @DisplayName("创建分页配置返回编号")
    void createPaging() throws Exception {
        when(configPagingService.create(any(ConfigPagingCreateReqVO.class))).thenReturn(3L);

        mockMvc.perform(post("/infra/config-paging/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(createReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    @DisplayName("实体编码为空时返回 400，且不调用服务")
    void missingModelCode() throws Exception {
        ConfigPagingCreateReqVO req = createReq();
        req.setModelCode(null);

        mockMvc.perform(post("/infra/config-paging/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(configPagingService, never()).create(any());
    }

    @Test
    @DisplayName("保存自定义配置时把类型改成自定义")
    void saveCustomForcesType() throws Exception {
        ConfigPagingSaveReqVO req = new ConfigPagingSaveReqVO();
        req.setModelName("用户");
        req.setModelCode("system_user");
        req.setType(ConfigTypeEnum.SYSTEM.code());

        mockMvc.perform(put("/infra/config-paging/save-custom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        ArgumentCaptor<ConfigPagingSaveReqVO> captor = ArgumentCaptor.forClass(ConfigPagingSaveReqVO.class);
        verify(configPagingService).saveCustom(captor.capture());
        assertEquals(ConfigTypeEnum.CUSTOM.code(), captor.getValue().getType());
    }

    @Test
    @DisplayName("批量删除返回服务结果")
    void removeBatch() throws Exception {
        when(configPagingService.deleteBatch(eq(List.of(1L, 2L)))).thenReturn(true);

        mockMvc.perform(delete("/infra/config-paging/deleteBatch").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("列表把 modelCode@eq 写成条件")
    void listByModelCode() throws Exception {
        ConfigPagingDO row = new ConfigPagingDO();
        row.setModelCode("system_user");
        row.setModelName("用户");
        when(configPagingService.getList(any(ConfigPagingQueryReqVO.class))).thenReturn(List.of(row));

        mockMvc.perform(get("/infra/config-paging/list").param("modelCode@eq", "system_user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].modelName").value("用户"));

        ArgumentCaptor<ConfigPagingQueryReqVO> captor = ArgumentCaptor.forClass(ConfigPagingQueryReqVO.class);
        verify(configPagingService).getList(captor.capture());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "modelCode", "eq", "system_user");
        assertNull(captor.getValue().getModelCode());
    }

    @Test
    @DisplayName("精简列表按实体名称等值绑定")
    void simpleListByModelName() throws Exception {
        ConfigPagingDO row = new ConfigPagingDO();
        row.setModelName("用户");
        when(configPagingService.getList(any(ConfigPagingQueryReqVO.class))).thenReturn(List.of(row));

        mockMvc.perform(get("/infra/config-paging/simple-list").param("modelName", "用户"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].modelName").value("用户"));

        ArgumentCaptor<ConfigPagingQueryReqVO> captor = ArgumentCaptor.forClass(ConfigPagingQueryReqVO.class);
        verify(configPagingService).getList(captor.capture());
        assertEquals("用户", captor.getValue().getModelName());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "modelName", "", "用户");
    }

    @Test
    @DisplayName("分页写入页码和类型")
    void pageByType() throws Exception {
        ConfigPagingDO row = new ConfigPagingDO();
        row.setModelCode("system_user");
        when(configPagingService.page(any(ConfigPagingPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row), 1L));

        mockMvc.perform(get("/infra/config-paging/page")
                        .param("type", "2")
                        .param("pageNo", "3")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].modelCode").value("system_user"));

        ArgumentCaptor<ConfigPagingPageReqVO> captor = ArgumentCaptor.forClass(ConfigPagingPageReqVO.class);
        verify(configPagingService).page(captor.capture());
        assertEquals(2, captor.getValue().getType());
        assertEquals(3, captor.getValue().getPageNo());
        assertEquals(5, captor.getValue().getPageSize());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "type", "", "2");
    }
}
