package io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理后台-租户套餐精简ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class TenantPackageSimpleRespVO {

    /**
     * 套餐编号
     *
     * @apiNote 必填
     */
    @NotNull(message = "套餐编号不能为空")
    private Long id;

    /**
     * 套餐名
     *
     * @apiNote 必填
     */
    @NotNull(message = "套餐名不能为空")
    private String name;
}
