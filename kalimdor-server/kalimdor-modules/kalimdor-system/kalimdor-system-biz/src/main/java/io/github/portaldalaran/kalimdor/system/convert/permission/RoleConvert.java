package io.github.portaldalaran.kalimdor.system.convert.permission;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.api.permission.dto.RoleRespDTO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RoleRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RoleSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RoleSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.RoleDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 菜单Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface RoleConvert {

    RoleConvert INSTANCE = Mappers.getMapper(RoleConvert.class);


    /**
     * 转换为菜单RespVO
     *
     * @param list
     * @return
     */
    List<RoleRespVO> convertListResp(List<RoleDO> list);

    /**
     * 转换为菜单精简RespVO
     *
     * @param list
     * @return
     */
    List<RoleSimpleRespVO> convertListSimpleResp(List<RoleDO> list);

    /**
     * 转换为菜单RespVO
     *
     * @param role
     * @return
     */
    RoleRespVO convertResp(RoleDO role);

    /**
     * 转换为菜单RespVO
     *
     * @param list
     * @return
     */
    default PageResult<RoleRespVO> convertPage(List<RoleDO> list) {
        List<RoleRespVO> result = convertListResp(list);
        return new PageResult<>(result, (long) list.size());
    }

    /**
     * 转换为菜单DO
     *
     * @param createReqVO
     */
    RoleDO convertDOBySaveReqVO(RoleSaveReqVO createReqVO);

    /**
     * 转换为菜单DO
     *
     * @param role
     * @return
     */
    RoleSaveReqVO convertSaveReqVO(RoleDO role);

    /**
     * 转换为角色RespDTO
     *
     * @param roleList
     * @return
     */
    List<RoleRespDTO> convertListRespDTO(List<RoleDO> roleList);
}
