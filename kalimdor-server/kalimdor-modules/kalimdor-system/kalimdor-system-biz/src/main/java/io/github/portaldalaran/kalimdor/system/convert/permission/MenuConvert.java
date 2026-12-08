package io.github.portaldalaran.kalimdor.system.convert.permission;

import io.github.portaldalaran.kalimdor.system.api.permission.dto.MenuRespDTO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.menu.MenuRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.menu.MenuSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.MenuDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 菜单Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface MenuConvert {

    MenuConvert INSTANCE = Mappers.getMapper(MenuConvert.class);


    /**
     * 转换为菜单RespVO
     *
     * @param list
     * @return
     */
    List<MenuRespVO> convertListResp(List<MenuDO> list);

    /**
     * 转换为菜单精简RespVO
     *
     * @param list
     * @return
     */
    List<MenuSimpleRespVO> convertListSimpleResp(List<MenuDO> list);

    /**
     * 转换为菜单RespVO
     *
     * @param menu
     * @return
     */
    MenuRespVO convertResp(MenuDO menu);

    /**
     * 转换为菜单RespDTO
     *
     * @param menuList
     * @return
     */
    List<MenuRespDTO> convertListRespDTO(List<MenuDO> menuList);
}
