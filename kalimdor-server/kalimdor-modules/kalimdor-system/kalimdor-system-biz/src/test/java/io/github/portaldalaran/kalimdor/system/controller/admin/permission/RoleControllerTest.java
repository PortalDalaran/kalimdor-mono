package io.github.portaldalaran.kalimdor.system.controller.admin.permission;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RolePageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RoleSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.RoleDO;
import io.github.portaldalaran.kalimdor.system.service.permission.RoleService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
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
 * {@link RoleController} 切片：校验、排序与统一返回码。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class RoleControllerTest extends MockMvcTestSupport {

    @Mock
    private RoleService roleService;

    @InjectMocks
    private RoleController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static RoleSaveReqVO saveReq() {
        RoleSaveReqVO req = new RoleSaveReqVO();
        req.setName("管理员");
        req.setCode("admin");
        req.setSort(1);
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        return req;
    }

    private static RoleDO role(Long id, String name, int sort) {
        RoleDO role = new RoleDO();
        role.setId(id);
        role.setName(name);
        role.setCode(name);
        role.setSort(sort);
        role.setStatus(CommonStatusEnum.ENABLE.getCode());
        return role;
    }

    @Nested
    @DisplayName("POST /system/role/create")
    class Create {

        @Test
        @DisplayName("合法请求返回角色编号")
        void success() throws Exception {
            when(roleService.createRole(any(), eq(null))).thenReturn(8L);

            mockMvc.perform(post("/system/role/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(saveReq())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(8));
        }

        @Test
        @DisplayName("角色名称为空时返回 400，且不调用服务")
        void blankName() throws Exception {
            RoleSaveReqVO req = saveReq();
            req.setName(" ");

            mockMvc.perform(post("/system/role/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400));

            verify(roleService, never()).createRole(any(), any());
        }

        @Test
        @DisplayName("状态不在枚举内时返回 400")
        void illegalStatus() throws Exception {
            RoleSaveReqVO req = saveReq();
            req.setStatus(9);

            mockMvc.perform(post("/system/role/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400));
        }
    }

    @Nested
    @DisplayName("读写")
    class ReadWrite {

        @Test
        @DisplayName("更新成功返回 true")
        void update() throws Exception {
            RoleSaveReqVO req = saveReq();
            req.setId(8L);

            mockMvc.perform(put("/system/role/update")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(true));

            verify(roleService).updateRole(any());
        }

        @Test
        @DisplayName("按编号查询返回名称")
        void getRole() throws Exception {
            when(roleService.getRole(8L)).thenReturn(role(8L, "管理员", 1));

            mockMvc.perform(get("/system/role/get").param("id", "8"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.name").value("管理员"));
        }

        @Test
        @DisplayName("精简列表按 sort 升序")
        void simpleListSorted() throws Exception {
            when(roleService.getRoleListByStatus(any())).thenReturn(new ArrayList<>(List.of(
                    role(2L, "后", 2),
                    role(1L, "先", 1))));

            mockMvc.perform(get("/system/role/simple-list"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].name").value("先"))
                    .andExpect(jsonPath("$.data[1].name").value("后"));
        }

        @Test
        @DisplayName("分页把列表长度当作 total")
        void page() throws Exception {
            when(roleService.getRolePage(any())).thenReturn(new PageResult<>(List.of(role(1L, "管理员", 1)), 9L));

            mockMvc.perform(get("/system/role/page"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.total").value(1))
                    .andExpect(jsonPath("$.data.list[0].code").value("管理员"));
        }

        @Test
        @DisplayName("删除把编号交给服务")
        void deleteRole() throws Exception {
            mockMvc.perform(delete("/system/role/delete").param("id", "8"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").value(true));

            verify(roleService).deleteRole(8L);
        }
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页，状态和数据范围为空时仍写出 Excel")
    void exportSetsPageSizeNone() throws Exception {
        RoleDO row = new RoleDO();
        row.setId(8L);
        row.setName("管理员");
        row.setCode("admin");
        row.setSort(1);
        when(roleService.getRolePage(any(RolePageReqVO.class))).thenReturn(new PageResult<>(List.of(row), 1L));

        MvcResult result = mockMvc.perform(get("/system/role/export-excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(roleService).getRolePage(argThat((RolePageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
