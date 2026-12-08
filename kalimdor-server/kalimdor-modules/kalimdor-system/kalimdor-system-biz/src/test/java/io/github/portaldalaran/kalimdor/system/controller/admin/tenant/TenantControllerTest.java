package io.github.portaldalaran.kalimdor.system.controller.admin.tenant;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.tenant.TenantPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.tenant.TenantSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.tenant.TenantDO;
import io.github.portaldalaran.kalimdor.system.service.tenant.TenantService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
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
 * {@link TenantController} 切片：按名称/域名解析、创建时账号密码必填、导出不分页。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class TenantControllerTest extends MockMvcTestSupport {

    @Mock
    private TenantService tenantService;

    @InjectMocks
    private TenantController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static TenantSaveReqVO saveReq() {
        TenantSaveReqVO req = new TenantSaveReqVO();
        req.setName("芋道");
        req.setContactName("芋艿");
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        req.setPackageId(1L);
        req.setExpireTime(LocalDateTime.of(2027, 1, 1, 0, 0));
        req.setAccountCount(20);
        req.setUsername("admin");
        req.setPassword("admin123");
        return req;
    }

    private static TenantDO tenant(Long id, String name, Integer status) {
        return TenantDO.builder().id(id).name(name).status(status).build();
    }

    @Test
    @DisplayName("按名称返回租户编号")
    void idByName() throws Exception {
        when(tenantService.getTenantByName("芋道"))
                .thenReturn(tenant(8L, "芋道", CommonStatusEnum.ENABLE.getCode()));

        mockMvc.perform(get("/system/tenant/get-id-by-name").param("name", "芋道"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(8));
    }

    @Test
    @DisplayName("名称不存在时 data 为 null")
    void idByNameUnknown() throws Exception {
        when(tenantService.getTenantByName("没有")).thenReturn(null);

        mockMvc.perform(get("/system/tenant/get-id-by-name").param("name", "没有"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    @DisplayName("缺少租户名时返回 400")
    void idByNameMissing() throws Exception {
        mockMvc.perform(get("/system/tenant/get-id-by-name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("精简列表只查询启用租户")
    void simpleListEnabledOnly() throws Exception {
        when(tenantService.getTenantListByStatus(CommonStatusEnum.ENABLE.getCode()))
                .thenReturn(List.of(tenant(8L, "芋道", CommonStatusEnum.ENABLE.getCode())));

        mockMvc.perform(get("/system/tenant/simple-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("芋道"));

        verify(tenantService).getTenantListByStatus(eq(CommonStatusEnum.ENABLE.getCode()));
    }

    @Test
    @DisplayName("启用租户按域名返回名称")
    void websiteEnabled() throws Exception {
        when(tenantService.getTenantByWebsite("kalimdor.cn"))
                .thenReturn(tenant(8L, "芋道", CommonStatusEnum.ENABLE.getCode()));

        mockMvc.perform(get("/system/tenant/get-by-website").param("website", "kalimdor.cn"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("芋道"));
    }

    @Test
    @DisplayName("禁用租户按域名返回 null")
    void websiteDisabled() throws Exception {
        when(tenantService.getTenantByWebsite("kalimdor.cn"))
                .thenReturn(tenant(8L, "芋道", CommonStatusEnum.DISABLE.getCode()));

        mockMvc.perform(get("/system/tenant/get-by-website").param("website", "kalimdor.cn"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    @DisplayName("创建租户返回编号")
    void create() throws Exception {
        when(tenantService.createTenant(any())).thenReturn(8L);

        mockMvc.perform(post("/system/tenant/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(8));
    }

    @Test
    @DisplayName("新建缺少密码时返回 400，且不调用服务")
    void createMissingPassword() throws Exception {
        TenantSaveReqVO req = saveReq();
        req.setPassword(null);

        mockMvc.perform(post("/system/tenant/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(tenantService, never()).createTenant(any());
    }

    @Test
    @DisplayName("更新已有租户不必再传账号密码")
    void updateWithoutCredentials() throws Exception {
        TenantSaveReqVO req = saveReq();
        req.setId(8L);
        req.setUsername(null);
        req.setPassword(null);

        mockMvc.perform(put("/system/tenant/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(true));

        verify(tenantService).updateTenant(any());
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void remove() throws Exception {
        mockMvc.perform(delete("/system/tenant/delete").param("id", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(tenantService).deleteTenant(8L);
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页，状态为空时仍写出 Excel")
    void exportSetsPageSizeNone() throws Exception {
        TenantDO row = tenant(8L, "芋道", null);
        when(tenantService.getTenantPage(any(TenantPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row), 1L));

        MvcResult result = mockMvc.perform(get("/system/tenant/export-excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        MockHttpServletResponse response = result.getResponse();
        byte[] body = response.getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', body[0]);
        assertEquals('K', body[1]);
        verify(tenantService).getTenantPage(argThat((TenantPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
