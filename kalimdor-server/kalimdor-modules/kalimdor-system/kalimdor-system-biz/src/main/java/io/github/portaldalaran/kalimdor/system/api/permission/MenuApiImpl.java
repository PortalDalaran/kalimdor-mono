package io.github.portaldalaran.kalimdor.system.api.permission;

import io.github.portaldalaran.kalimdor.system.api.permission.dto.MenuRespDTO;
import io.github.portaldalaran.kalimdor.system.convert.permission.MenuConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.MenuDO;
import io.github.portaldalaran.kalimdor.system.service.permission.MenuService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 菜单API接口实现类
 *
 * @author aohee@163.com
 */
@Service
public class MenuApiImpl implements MenuApi {
    @Resource
    private MenuService menuService;

    @Override
    public List<MenuRespDTO> getMenuList(Collection<Long> ids) {
        List<MenuDO> menuList = menuService.getMenuList(ids);
        return MenuConvert.INSTANCE.convertListRespDTO(menuList);
    }

    @Override
    public List<MenuRespDTO> getMenuListWithOutDisableMenus(Collection<Long> ids) {
        List<MenuDO> menuList = menuService.getMenuList(ids);
        menuList = menuService.filterDisableMenus(menuList);
        return MenuConvert.INSTANCE.convertListRespDTO(menuList);
    }
}
