package io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.template;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理后台-站内信模版ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class NotifyTemplateRespVO {

    /**
     * ID
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 模版名称
     *
     * @apiNote 必填
     */
    private String name;

    /**
     * 模版编码
     *
     * @apiNote 必填
     */
    private String code;

    /**
     * 模版类型
     *
     * @apiNote 必填, 对应system_notify_template_type字典
     */
    private Integer type;

    /**
     * 发送人名称
     *
     * @apiNote 必填
     */
    private String nickname;

    /**
     * 模版内容
     *
     * @apiNote 必填
     */
    private String content;

    /**
     * 参数数组
     */
    private List<String> params;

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
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
