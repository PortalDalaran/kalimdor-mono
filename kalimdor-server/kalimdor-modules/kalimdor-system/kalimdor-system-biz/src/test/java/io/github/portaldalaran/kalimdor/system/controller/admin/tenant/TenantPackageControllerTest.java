package io.github.portaldalaran.kalimdor.system.controller.admin.tenant;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages.TenantPackagePageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages.TenantPackageSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.tenant.TenantPackageDO;
import io.github.portaldalaran.kalimdor.system.service.tenant.TenantPackageService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link TenantPackageController} 切片：套餐校验、精简列表只查启用、批量删除。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class TenantPackageControllerTest extends MockMvcTestSupport {

    @Mock
    private TenantPackageService tenantPackageService;

    @InjectMocks
    private TenantPackageController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static TenantPackageSaveReqVO saveReq() {
        TenantPackageSaveReqVO req = new TenantPackageSaveReqVO();
        req.setName("基础套餐");
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        req.setMenuIds(Set.of(1L));
        return req;
    }

    private static TenantPackageDO pkg(Long id, String name) {
        return TenantPackageDO.builder()
                .id(id)
                .name(name)
                .status(CommonStatusEnum.ENABLE.getCode())
                .menuIds(Set.of(1L))
                .build();
    }

    @Test
    @DisplayName("创建套餐返回编号")
    void create() throws Exception {
        when(tenantPackageService.createTenantPackage(any())).thenReturn(2L);

        mockMvc.perform(post("/system/tenant-package/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(2));
    }

    @Test
    @DisplayName("套餐名为空时返回 400，且不调用服务")
    void blankName() throws Exception {
        TenantPackageSaveReqVO req = saveReq();
        req.setName("");

        mockMvc.perform(post("/system/tenant-package/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(tenantPackageService, never()).createTenantPackage(any());
    }

    @Test
    @DisplayName("状态不在枚举内时返回 400")
    void illegalStatus() throws Exception {
        TenantPackageSaveReqVO req = saveReq();
        req.setStatus(9);

        mockMvc.perform(post("/system/tenant-package/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("分页返回套餐名")
    void page() throws Exception {
        when(tenantPackageService.getTenantPackagePage(any(TenantPackagePageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(pkg(2L, "基础套餐")), 1L));

        mockMvc.perform(get("/system/tenant-package/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].name").value("基础套餐"));
    }

    @Test
    @DisplayName("精简列表只查询启用状态")
    void simpleListEnabledOnly() throws Exception {
        when(tenantPackageService.getTenantPackageListByStatus(CommonStatusEnum.ENABLE.getCode()))
                .thenReturn(List.of(pkg(2L, "基础套餐")));

        mockMvc.perform(get("/system/tenant-package/simple-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(2))
                .andExpect(jsonPath("$.data[0].name").value("基础套餐"));

        verify(tenantPackageService).getTenantPackageListByStatus(eq(CommonStatusEnum.ENABLE.getCode()));
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void remove() throws Exception {
        mockMvc.perform(delete("/system/tenant-package/delete").param("id", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(tenantPackageService).deleteTenantPackage(2L);
    }

    @Test
    @DisplayName("批量删除把编号列表交给服务")
    void removeList() throws Exception {
        mockMvc.perform(delete("/system/tenant-package/delete-list").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(tenantPackageService).deleteTenantPackageList(eq(List.of(1L, 2L)));
    }
}
