package io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.profile;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * 管理后台-用户个人中心更新密码RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class UserProfileUpdatePasswordReqVO {

    /**
     * 旧密码
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "旧密码不能为空")
    @Length(min = 4, max = 16, message = "密码长度为 4-16 位")
    private String oldPassword;

    /**
     * 新密码
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "新密码不能为空")
    @Length(min = 4, max = 16, message = "密码长度为 4-16 位")
    private String newPassword;
}
