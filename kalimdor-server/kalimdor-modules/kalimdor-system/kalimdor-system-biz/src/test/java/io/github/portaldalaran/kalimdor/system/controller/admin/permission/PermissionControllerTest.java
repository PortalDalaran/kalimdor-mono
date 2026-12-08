package io.github.portaldalaran.kalimdor.system.controller.admin.permission;

import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.permission.PermissionAssignRoleDataScopeReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.permission.PermissionAssignRoleMenuReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.permission.PermissionAssignUserRoleReqVO;
import io.github.portaldalaran.kalimdor.system.enums.permission.DataScopeEnum;
import io.github.portaldalaran.kalimdor.system.service.permission.PermissionService;
import io.github.portaldalaran.kalimdor.system.service.tenant.TenantService;
import io.github.portaldalaran.kalimdor.system.service.tenant.handler.TenantMenuHandler;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.HashSet;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link PermissionController} 切片：角色菜单过滤、数据范围校验与用户角色分配。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class PermissionControllerTest extends MockMvcTestSupport {

    @Mock
    private PermissionService permissionService;

    @Mock
    private TenantService tenantService;

    @InjectMocks
    private PermissionController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    @Test
    @DisplayName("查询角色菜单编号")
    void listRoleMenus() throws Exception {
        when(permissionService.getRoleMenuListByRoleId(8L)).thenReturn(Set.of(1L, 2L));

        mockMvc.perform(get("/system/permission/list-role-menus").param("roleId", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    @DisplayName("赋予角色菜单时剔掉租户未开通的菜单")
    void assignRoleMenuFiltersTenantMenus() throws Exception {
        doAnswer(invocation -> {
            TenantMenuHandler handler = invocation.getArgument(0);
            handler.handle(Set.of(1L));
            return null;
        }).when(tenantService).handleTenantMenu(any());

        PermissionAssignRoleMenuReqVO req = new PermissionAssignRoleMenuReqVO();
        req.setRoleId(8L);
        req.setMenuIds(new HashSet<>(Set.of(1L, 2L)));

        mockMvc.perform(post("/system/permission/assign-role-menu")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(permissionService).assignRoleMenu(eq(8L), eq(Set.of(1L)));
    }

    @Test
    @DisplayName("赋予角色菜单缺少角色编号时返回 400")
    void assignRoleMenuMissingRoleId() throws Exception {
        mockMvc.perform(post("/system/permission/assign-role-menu")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("数据范围不在枚举内时返回 400")
    void assignDataScopeIllegal() throws Exception {
        PermissionAssignRoleDataScopeReqVO req = new PermissionAssignRoleDataScopeReqVO();
        req.setRoleId(8L);
        req.setDataScope(99);

        mockMvc.perform(post("/system/permission/assign-role-data-scope")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("赋予全部数据权限")
    void assignDataScopeAll() throws Exception {
        PermissionAssignRoleDataScopeReqVO req = new PermissionAssignRoleDataScopeReqVO();
        req.setRoleId(8L);
        req.setDataScope(DataScopeEnum.ALL.code());

        mockMvc.perform(post("/system/permission/assign-role-data-scope")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(permissionService).assignRoleDataScope(eq(8L), eq(DataScopeEnum.ALL.code()), any());
    }

    @Test
    @DisplayName("查询用户角色缺少用户编号时返回 400")
    void listUserRolesMissingUserId() throws Exception {
        mockMvc.perform(get("/system/permission/list-user-roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("赋予用户角色")
    void assignUserRole() throws Exception {
        PermissionAssignUserRoleReqVO req = new PermissionAssignUserRoleReqVO();
        req.setUserId(5L);
        req.setRoleIds(Set.of(8L));

        mockMvc.perform(post("/system/permission/assign-user-role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(permissionService).assignUserRole(5L, Set.of(8L));
    }
}
