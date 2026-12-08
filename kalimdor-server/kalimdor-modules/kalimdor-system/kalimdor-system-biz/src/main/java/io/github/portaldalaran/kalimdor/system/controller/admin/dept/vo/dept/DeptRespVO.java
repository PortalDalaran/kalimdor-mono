package io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台-部门信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class DeptRespVO {

    /**
     * 部门编号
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
     */
    private Long parentId;

    /**
     * 显示顺序
     *
     * @apiNote 必填
     */
    private Integer sort;

    /**
     * 负责人的用户编号
     */
    private Long leaderUserId;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 状态
     *
     * @apiNote 必填, 见CommonStatusEnum枚举
     */
    private Integer status;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
