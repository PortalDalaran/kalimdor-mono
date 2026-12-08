package io.github.portaldalaran.kalimdor.system.controller.admin.permission;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.menu.MenuListReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.menu.MenuSaveVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.MenuDO;
import io.github.portaldalaran.kalimdor.system.service.permission.MenuService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link MenuController} 切片：创建校验、列表排序与禁用菜单过滤。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class MenuControllerTest extends MockMvcTestSupport {

    @Mock
    private MenuService menuService;

    @InjectMocks
    private MenuController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static MenuSaveVO saveReq() {
        MenuSaveVO req = new MenuSaveVO();
        req.setName("用户管理");
        req.setType(2);
        req.setSort(1);
        req.setParentId(0L);
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        return req;
    }

    private static MenuDO menu(Long id, String name, int sort) {
        MenuDO menu = new MenuDO();
        menu.setId(id);
        menu.setName(name);
        menu.setSort(sort);
        menu.setStatus(CommonStatusEnum.ENABLE.getCode());
        return menu;
    }

    @Test
    @DisplayName("创建菜单返回编号")
    void create() throws Exception {
        when(menuService.createMenu(any())).thenReturn(3L);

        mockMvc.perform(post("/system/menu/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    @DisplayName("菜单名称为空时返回 400")
    void createBlankName() throws Exception {
        MenuSaveVO req = saveReq();
        req.setName("");

        mockMvc.perform(post("/system/menu/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("列表按 sort 升序")
    void listSorted() throws Exception {
        when(menuService.getMenuList(any(MenuListReqVO.class))).thenReturn(new ArrayList<>(List.of(
                menu(2L, "后", 5),
                menu(1L, "先", 1))));

        mockMvc.perform(get("/system/menu/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("先"))
                .andExpect(jsonPath("$.data[1].name").value("后"));
    }

    @Test
    @DisplayName("精简列表先过滤禁用菜单")
    void simpleListFiltersDisabled() throws Exception {
        List<MenuDO> source = new ArrayList<>(List.of(menu(1L, "可见", 1)));
        when(menuService.getMenuListByTenant(any())).thenReturn(source);
        when(menuService.filterDisableMenus(source)).thenReturn(source);

        mockMvc.perform(get("/system/menu/list-all-simple"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(menuService).filterDisableMenus(source);
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void deleteMenu() throws Exception {
        mockMvc.perform(delete("/system/menu/delete").param("id", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(menuService).deleteMenu(3L);
    }
}
