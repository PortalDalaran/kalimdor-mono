package io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mzt.logapi.starter.annotation.DiffLogField;
import io.github.portaldalaran.kalimdor.framework.core.validation.Mobile;
import io.github.portaldalaran.kalimdor.system.framework.operatelog.core.DeptParseFunction;
import io.github.portaldalaran.kalimdor.system.framework.operatelog.core.PostParseFunction;
import io.github.portaldalaran.kalimdor.system.framework.operatelog.core.SexParseFunction;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.Length;

import java.util.Set;

/**
 * 管理后台-用户创建/修改RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class UserSaveReqVO {

    /**
     * 用户编号
     */
    private Long id;

    /**
     * 用户账号
     *
     * @apiNote 必填, 由数字、字母组成, 长度为4-30个字符
     */
    @NotBlank(message = "用户账号不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "用户账号由 数字、字母 组成")
    @Size(min = 4, max = 30, message = "用户账号长度为 4-30 个字符")
    @DiffLogField(name = "用户账号")
    private String username;

    /**
     * 用户昵称
     *
     * @apiNote 必填, 长度不能超过30个字符
     */
    @Size(max = 30, message = "用户昵称长度不能超过30个字符")
    @DiffLogField(name = "用户昵称")
    private String nickname;

    /**
     * 备注
     */
    @DiffLogField(name = "备注")
    private String remark;

    /**
     * 部门编号
     */
    @DiffLogField(name = "部门", function = DeptParseFunction.NAME)
    private Long deptId;

    /**
     * 岗位编号数组
     */
    @DiffLogField(name = "岗位", function = PostParseFunction.NAME)
    private Set<Long> postIds;

    /**
     * 用户邮箱
     *
     * @apiNote 长度不能超过50个字符
     */
    @Email(message = "邮箱格式不正确")
    @Size(max = 50, message = "邮箱长度不能超过 50 个字符")
    @DiffLogField(name = "用户邮箱")
    private String email;

    /**
     * 手机号码
     */
    @Mobile
    @DiffLogField(name = "手机号码")
    private String mobile;

    /**
     * 用户性别
     *
     * @apiNote 参见SexEnum枚举类
     */
    @DiffLogField(name = "用户性别", function = SexParseFunction.NAME)
    private Integer sex;

    /**
     * 用户头像
     */
    @DiffLogField(name = "用户头像")
    private String avatar;

    /**
     * 密码
     *
     * @apiNote 必填, 长度为4-16位
     */
    @Length(min = 4, max = 16, message = "密码长度为 4-16 位")
    private String password;

    @AssertTrue(message = "密码不能为空")
    @JsonIgnore
    public boolean isPasswordValid() {
        // 新增时，必须都传递 password
        // 修改时，不需要传递
        return id != null
                || StringUtils.isNotBlank(password);
    }
}
