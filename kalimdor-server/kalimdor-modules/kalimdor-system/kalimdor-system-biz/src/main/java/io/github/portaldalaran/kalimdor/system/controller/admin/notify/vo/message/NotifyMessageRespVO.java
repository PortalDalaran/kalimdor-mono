package io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.message;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 管理后台-站内信ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class NotifyMessageRespVO {

    /**
     * ID
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 用户编号
     *
     * @apiNote 必填
     */
    private Long userId;

    /**
     * 用户类型
     *
     * @apiNote 必填, 参见UserTypeEnum枚举
     */
    private Byte userType;

    /**
     * 模版编号
     *
     * @apiNote 必填
     */
    private Long templateId;

    /**
     * 模板编码
     *
     * @apiNote 必填
     */
    private String templateCode;

    /**
     * 模版发送人名称
     *
     * @apiNote 必填
     */
    private String templateNickname;

    /**
     * 模版内容
     *
     * @apiNote 必填
     */
    private String templateContent;

    /**
     * 模版类型
     *
     * @apiNote 必填
     */
    private Integer templateType;

    /**
     * 模版参数
     *
     * @apiNote 必填
     */
    private Map<String, Object> templateParams;

    /**
     * 是否已读
     *
     * @apiNote 必填
     */
    private Boolean readStatus;

    /**
     * 阅读时间
     */
    private LocalDateTime readTime;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
