package io.github.portaldalaran.kalimdor.sample.api.member;

import io.github.portaldalaran.kalimdor.sample.api.member.dto.MemberRespDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 会员认证 API（供 kalimdor-auth 调用）
 *
 * @author aohee@163.com
 */
public interface MemberAuthApi {

    /** 按 ID 查询会员 */
    MemberRespDTO getMember(@NotNull Long id);

    /** 按手机号查询 */
    MemberRespDTO getByMobile(@NotBlank String mobile);

    /** 按微信 openid 查询 */
    MemberRespDTO getByWxOpenid(@NotBlank String wxOpenid);

    /** 按手机号创建或返回已有会员 */
    Long createOrGetByMobile(@NotBlank String mobile, String nickname);

    /**
     * 以手机号为账号主键创建或更新；可挂微信标识
     */
    Long createOrUpdateByMobile(@NotBlank String mobile, String wxOpenid, String wxUnionid,
                                String nickname, String avatarUrl);

    /** 按微信 openid 创建或返回已有会员 */
    Long createOrGetByWx(@NotBlank String wxOpenid, String wxUnionid, String nickname, String avatarUrl);

    /** 更新最近登录 */
    void updateLogin(@NotNull Long id, String loginIp);

    /**
     * 绑定手机号；可能归并到已有手机号账号并返回新 ID
     */
    Long bindMobile(@NotNull Long id, @NotBlank String mobile);

    /** 绑定微信 */
    void bindWx(@NotNull Long id, @NotBlank String wxOpenid, String wxUnionid);

    /** 更新登录密码（BCrypt） */
    void updatePassword(@NotNull Long id, @NotBlank String rawPassword);

    /** 校验密码 */
    boolean isPasswordMatch(@NotBlank String rawPassword, String encodedPassword);
}
