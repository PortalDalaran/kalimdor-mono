package io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 管理后台-租户套餐ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class TenantPackageRespVO {

    /**
     * 套餐编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 套餐名
     *
     * @apiNote 必填
     */
    private String name;

    /**
     * 状态
     *
     * @apiNote 必填, 参见CommonStatusEnum枚举
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 关联的菜单编号
     *
     * @apiNote 必填
     */
    private Set<Long> menuIds;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
