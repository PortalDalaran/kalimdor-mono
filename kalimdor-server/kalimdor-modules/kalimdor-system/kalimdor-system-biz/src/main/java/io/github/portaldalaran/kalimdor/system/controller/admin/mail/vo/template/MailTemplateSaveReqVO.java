package io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理后台-邮件模版创建/修改RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class MailTemplateSaveReqVO {

    /**
     * 编号
     */
    private Long id;

    /**
     * 模版名称
     *
     * @apiNote 必填
     */
    @NotNull(message = "名称不能为空")
    private String name;

    /**
     * 模版编号
     *
     * @apiNote 必填
     */
    @NotNull(message = "模版编号不能为空")
    private String code;

    /**
     * 发送的邮箱账号编号
     *
     * @apiNote 必填
     */
    @NotNull(message = "发送的邮箱账号编号不能为空")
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
    @NotEmpty(message = "标题不能为空")
    private String title;

    /**
     * 内容
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "内容不能为空")
    private String content;

    /**
     * 状态
     *
     * @apiNote 必填, 参见CommonStatusEnum枚举
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
