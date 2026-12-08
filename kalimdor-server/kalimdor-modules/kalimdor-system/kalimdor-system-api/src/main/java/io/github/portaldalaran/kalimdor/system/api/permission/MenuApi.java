package io.github.portaldalaran.kalimdor.system.api.permission;

import io.github.portaldalaran.kalimdor.system.api.permission.dto.MenuRespDTO;

import java.util.Collection;
import java.util.List;

/**
 * 菜单API接口
 *
 * @author aohee@163.com
 */
public interface MenuApi {


    /**
     * 获得菜单数组
     *
     * @param ids 菜单编号数组
     * @return 菜单数组
     */
    List<MenuRespDTO> getMenuList(Collection<Long> ids);


    /**
     * 获得菜单数组，过滤掉关闭的菜单及其子菜单
     *
     * @param ids 菜单编号数组
     * @return 过滤后的菜单列表
     */
    List<MenuRespDTO> getMenuListWithOutDisableMenus(Collection<Long> ids);
}
