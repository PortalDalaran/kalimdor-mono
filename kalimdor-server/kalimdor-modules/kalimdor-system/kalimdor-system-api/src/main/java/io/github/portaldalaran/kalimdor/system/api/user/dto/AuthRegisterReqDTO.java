package io.github.portaldalaran.kalimdor.system.api.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * 管理后台 - 注册 Request VO
 *
 * @author aohee@163.com
 */
@Data
public class AuthRegisterReqDTO {
    /**
     * 用户账号
     *
     * @apiNote 必填，长度为 4-30 个字符，只能包含数字、字母
     */
    @NotBlank(message = "用户账号不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9]{4,30}$", message = "用户账号由 数字、字母 组成")
    @Size(min = 4, max = 30, message = "用户账号长度为 4-30 个字符")
    private String username;

    /**
     * 用户昵称
     *
     * @apiNote 必填，长度为1-30个字符
     */
    @NotBlank(message = "用户昵称不能为空")
    @Size(max = 30, message = "用户昵称长度不能超过 30 个字符")
    private String nickname;

    /**
     * 密码
     *
     * @apiNote 必填，长度为 4-16 位
     */
    @NotEmpty(message = "密码不能为空")
    @Length(min = 4, max = 16, message = "密码长度为 4-16 位")
    private String password;

    /**
     * 验证码
     */
    @NotEmpty(message = "验证码不能为空", groups = CodeEnableGroup.class)
    private String captchaVerification;

    /**
     * 开启验证码的
     */
    public interface CodeEnableGroup {
    }
}