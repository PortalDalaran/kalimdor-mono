package io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.template;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理后台-站内信模版创建/修改RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class NotifyTemplateSaveReqVO {

    /**
     * ID
     */
    private Long id;

    /**
     * 模版名称
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "模版名称不能为空")
    private String name;

    /**
     * 模版编码
     *
     * @apiNote 必填
     */
    @NotNull(message = "模版编码不能为空")
    private String code;

    /**
     * 模版类型
     *
     * @apiNote 必填, 对应system_notify_template_type字典
     */
    @NotNull(message = "模版类型不能为空")
    private Integer type;

    /**
     * 发送人名称
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "发送人名称不能为空")
    private String nickname;

    /**
     * 模版内容
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "模版内容不能为空")
    private String content;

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
}
