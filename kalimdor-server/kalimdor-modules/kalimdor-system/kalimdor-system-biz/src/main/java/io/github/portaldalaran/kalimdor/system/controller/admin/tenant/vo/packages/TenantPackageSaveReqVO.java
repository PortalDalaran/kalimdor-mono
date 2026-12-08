package io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

/**
 * 管理后台-租户套餐创建/修改RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class TenantPackageSaveReqVO {

    /**
     * 套餐编号
     */
    private Long id;

    /**
     * 套餐名
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "套餐名不能为空")
    private String name;

    /**
     * 状态
     *
     * @apiNote 必填, 参见CommonStatusEnum枚举
     */
    @NotNull(message = "状态不能为空")
    @IntEnum(value = CommonStatusEnum.class, message = "状态必须是 {value}")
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
    @NotNull(message = "关联的菜单编号不能为空")
    private Set<Long> menuIds;
}
