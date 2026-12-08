package io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * 管理后台-用户更新密码RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class UserUpdatePasswordReqVO {

    /**
     * 用户编号
     *
     * @apiNote 必填
     */
    @NotNull(message = "用户编号不能为空")
    private Long id;

    /**
     * 密码
     *
     * @apiNote 必填, 长度为4-16位
     */
    @NotEmpty(message = "密码不能为空")
    @Length(min = 4, max = 16, message = "密码长度为 4-16 位")
    private String password;
}
