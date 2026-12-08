package io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 管理后台-邮件发送ReqVO
 *
 * @author aohee@163.com
 */
@Data
public class MailTemplateSendReqVO {
    /**
     * 接收邮箱
     */
    @NotEmpty(message = "接收邮箱不能为空")
    private List<String> toMails;

    /**
     * 抄送邮箱
     */
    private List<String> ccMails;

    /**
     * 密送邮箱
     */
    private List<String> bccMails;
    /**
     * 模板编码
     *
     * @apiNote 必填
     */
    @NotNull(message = "模板编码不能为空")
    private String templateCode;

    /**
     * 模板参数
     */
    private Map<String, Object> templateParams;
}
