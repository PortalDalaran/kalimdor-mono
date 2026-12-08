package io.github.portaldalaran.kalimdor.sample.api.member.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会员信息 DTO（跨模块 API 传输，不含密码）
 *
 * @author aohee@163.com
 */
@Data
public class MemberRespDTO {

    /** 会员编号 */
    private Long id;
    /** 手机号明文（仅模块间） */
    private String phone;
    /** 昵称 */
    private String nickname;
    /** 头像 URL */
    private String avatarUrl;
    /** 微信 openid */
    private String wxOpenid;
    /** 账号状态，见 CommonStatusEnum */
    private Integer status;
    /** 最近登录时间 */
    private LocalDateTime lastLoginTime;
    /** 是否已设置登录密码 */
    private Boolean hasPassword;
}
