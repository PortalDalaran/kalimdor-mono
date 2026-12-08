package io.github.portaldalaran.kalimdor.sample.dal.dataobject.member;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.typehandler.crypt.SM4CryptHandler;
import io.github.portaldalaran.kalimdor.framework.tenant.core.db.TenantBaseDO;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 会员 DO（小程序 C 端账号）
 *
 * @author aohee@163.com
 */
@TableName(value = "member_info", autoResultMap = true)
@KeySequence("member_info_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 手机号（SM4 密文存储） */
    @TableField(typeHandler = SM4CryptHandler.class)
    private String phone;

    /** 登录密码（BCrypt，可选） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 头像 URL */
    private String avatarUrl;

    /** 微信 openid */
    private String wxOpenid;

    /** 微信 unionid */
    private String wxUnionid;

    /** 账号状态，见 CommonStatusEnum */
    private Integer status;

    /** 手机号绑定时间 */
    private LocalDateTime phoneBindTime;

    /** 最近登录时间 */
    private LocalDateTime lastLoginTime;

    /** 最近登录 IP */
    private String lastLoginIp;
}
