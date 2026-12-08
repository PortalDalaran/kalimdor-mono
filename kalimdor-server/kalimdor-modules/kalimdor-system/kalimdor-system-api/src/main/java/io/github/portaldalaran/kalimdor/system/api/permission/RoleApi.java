package io.github.portaldalaran.kalimdor.system.api.permission;

import io.github.portaldalaran.kalimdor.system.api.permission.dto.RoleRespDTO;

import java.util.Collection;
import java.util.List;

/**
 * 角色API接口
 *
 * @author aohee@163.com
 */
public interface RoleApi {

    /**
     * 校验角色们是否有效。如下情况，视为无效：
     * 1. 角色编号不存在
     * 2. 角色被禁用
     *
     * @param ids 角色编号数组
     */
    void validRoleList(Collection<Long> ids);


    /**
     * 获得角色列表
     *
     * @param ids 角色编号数组
     * @return 角色列表
     */
    List<RoleRespDTO> getRoleList(Collection<Long> ids);
}
