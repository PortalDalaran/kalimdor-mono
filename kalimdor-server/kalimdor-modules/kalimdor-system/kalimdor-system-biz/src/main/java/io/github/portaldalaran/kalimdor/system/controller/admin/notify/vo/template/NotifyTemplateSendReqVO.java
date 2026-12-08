package io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.template;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * 管理后台-站内信模板发送RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class NotifyTemplateSendReqVO {

    /**
     * 用户id
     *
     * @apiNote 必填
     */
    @NotNull(message = "用户id不能为空")
    private Long userId;

    /**
     * 用户类型
     *
     * @apiNote 必填
     */
    @NotNull(message = "用户类型不能为空")
    private Integer userType;

    /**
     * 模板编码
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "模板编码不能为空")
    private String templateCode;

    /**
     * 模板参数
     */
    private Map<String, Object> templateParams;
}
