package io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理后台-邮件模板ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class MailTemplateRespVO {

    /**
     * 编号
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
     * 模版编号
     *
     * @apiNote 必填
     */
    private String code;

    /**
     * 发送的邮箱账号编号
     *
     * @apiNote 必填
     */
    private Long accountId;

    /**
     * 发送人名称
     */
    private String nickname;

    /**
     * 标题
     *
     * @apiNote 必填
     */
    private String title;

    /**
     * 内容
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
