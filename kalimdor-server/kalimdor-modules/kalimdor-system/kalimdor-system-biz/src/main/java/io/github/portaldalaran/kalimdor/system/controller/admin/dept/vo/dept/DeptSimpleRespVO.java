package io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理后台-部门精简信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeptSimpleRespVO {

    /**
     * 部门编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 部门名称
     *
     * @apiNote 必填
     */
    private String name;

    /**
     * 父部门ID
     *
     * @apiNote 必填
     */
    private Long parentId;
}
