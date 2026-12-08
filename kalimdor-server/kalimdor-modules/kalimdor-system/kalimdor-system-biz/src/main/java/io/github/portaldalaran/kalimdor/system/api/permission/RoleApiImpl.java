package io.github.portaldalaran.kalimdor.system.api.permission;

import io.github.portaldalaran.kalimdor.system.api.permission.dto.RoleRespDTO;
import io.github.portaldalaran.kalimdor.system.convert.permission.RoleConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.RoleDO;
import io.github.portaldalaran.kalimdor.system.service.permission.RoleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 角色 API 实现类
 *
 * @author 芋道源码
 */
@Service
public class RoleApiImpl implements RoleApi {

    @Resource
    private RoleService roleService;

    @Override
    public void validRoleList(Collection<Long> ids) {
        roleService.validateRoleList(ids);
    }

    @Override
    public List<RoleRespDTO> getRoleList(Collection<Long> ids) {
        List<RoleDO> roleList = roleService.getRoleList(ids);
        return RoleConvert.INSTANCE.convertListRespDTO(roleList);
    }
}
