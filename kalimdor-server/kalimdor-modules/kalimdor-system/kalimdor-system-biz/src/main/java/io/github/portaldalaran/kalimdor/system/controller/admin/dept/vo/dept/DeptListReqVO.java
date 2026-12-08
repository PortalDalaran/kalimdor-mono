package io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept;

import lombok.Data;

/**
 * 管理后台-部门列表RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class DeptListReqVO {

    /**
     * 部门名称
     *
     * @apiNote 模糊匹配
     */
    private String name;

    /**
     * 展示状态
     *
     * @apiNote 参见CommonStatusEnum枚举类
     */
    private Integer status;
}
