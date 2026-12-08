package io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role;

import lombok.Data;

/**
 * 管理后台-角色精简信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class RoleSimpleRespVO {

    /**
     * 角色编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 角色名称
     *
     * @apiNote 必填
     */
    private String name;
}
