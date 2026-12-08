package io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user;

import io.github.portaldalaran.kalimdor.framework.core.constant.DictTypeConstants;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.validation.InDict;
import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理后台-用户更新状态RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class UserUpdateStatusReqVO {

    /**
     * 用户编号
     *
     * @apiNote 必填
     */
    @NotNull(message = "角色编号不能为空")
    private Long id;

    /**
     * 状态
     *
     * @apiNote 必填, 见CommonStatusEnum枚举
     */
    @NotNull(message = "状态不能为空")
    @IntEnum(value = CommonStatusEnum.class, message = "修改状态必须是 {value}")
    @InDict(type = DictTypeConstants.COMMON_STATUS)
    private Integer status;
}
