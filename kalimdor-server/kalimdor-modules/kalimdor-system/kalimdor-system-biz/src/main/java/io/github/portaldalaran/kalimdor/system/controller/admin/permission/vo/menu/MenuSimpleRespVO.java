package io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.menu;

import lombok.Data;

/**
 * 管理后台-菜单精简信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class MenuSimpleRespVO {

    /**
     * 菜单编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 菜单名称
     *
     * @apiNote 必填
     */
    private String name;

    /**
     * 父菜单ID
     *
     * @apiNote 必填
     */
    private Long parentId;

    /**
     * 类型
     *
     * @apiNote 必填, 参见MenuTypeEnum枚举类
     */
    private Integer type;
}
