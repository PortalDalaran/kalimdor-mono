package io.github.portaldalaran.kalimdor.system.controller.admin.permission;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.menu.MenuListReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.menu.MenuRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.menu.MenuSaveVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.menu.MenuSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.convert.permission.MenuConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.MenuDO;
import io.github.portaldalaran.kalimdor.system.service.permission.MenuService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-菜单
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/menu")
@Validated
public class MenuController {

    @Resource
    private MenuService menuService;

    /**
     * 创建菜单
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:menu:create')")
    public CommonResult<Long> createMenu(@Valid @RequestBody MenuSaveVO createReqVO) {
        Long menuId = menuService.createMenu(createReqVO);
        return success(menuId);
    }

    /**
     * 修改菜单
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:menu:update')")
    public CommonResult<Boolean> updateMenu(@Valid @RequestBody MenuSaveVO updateReqVO) {
        menuService.updateMenu(updateReqVO);
        return success(true);
    }

    /**
     * 删除菜单
     *
     * @param id 菜单编号(必填)
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:menu:delete')")
    public CommonResult<Boolean> deleteMenu(@RequestParam("id") Long id) {
        menuService.deleteMenu(id);
        return success(true);
    }

    /**
     * 批量删除菜单
     *
     * @param ids 编号列表(必填)
     */
    @DeleteMapping("/delete-list")

    @PreAuthorize("@ss.hasPermission('system:menu:delete')")
    public CommonResult<Boolean> deleteMenuList(@RequestParam("ids") List<Long> ids) {
        menuService.deleteMenuList(ids);
        return success(true);
    }

    /**
     * 获取菜单列表
     *
     * @apiNote 用于【菜单管理】界面
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermission('system:menu:query')")
    public CommonResult<List<MenuRespVO>> getMenuList(MenuListReqVO reqVO) {
        List<MenuDO> list = menuService.getMenuList(reqVO);
        list.sort(Comparator.comparing(MenuDO::getSort));
        List<MenuRespVO> result = MenuConvert.INSTANCE.convertListResp(list);
        return success(result);
    }

    /**
     * 获取菜单精简信息列表
     *
     * @apiNote 只包含被开启的菜单，用于【角色分配菜单】功能的选项，在多租户的场景下会只返回租户所在套餐有的菜单
     */
    @GetMapping({"/list-all-simple", "simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('system:menu:query','common:query')")
    public CommonResult<List<MenuSimpleRespVO>> getSimpleMenuList() {
        List<MenuDO> list = menuService.getMenuListByTenant(
                new MenuListReqVO().setStatus(CommonStatusEnum.ENABLE.getCode()));
        list = menuService.filterDisableMenus(list);
        list.sort(Comparator.comparing(MenuDO::getSort));
        List<MenuSimpleRespVO> result = MenuConvert.INSTANCE.convertListSimpleResp(list);
        return success(result);
    }

    /**
     * 获取菜单信息
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasAnyPermissions('system:menu:query','common:query')")
    public CommonResult<MenuRespVO> getMenu(Long id) {
        MenuDO menu = menuService.getMenu(id);
        MenuRespVO respVO = MenuConvert.INSTANCE.convertResp(menu);
        return success(respVO);
    }
}
