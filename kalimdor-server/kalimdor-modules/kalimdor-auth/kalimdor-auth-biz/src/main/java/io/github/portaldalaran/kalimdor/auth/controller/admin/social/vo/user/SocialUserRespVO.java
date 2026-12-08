package io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台-社交用户ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class SocialUserRespVO {

    /**
     * 主键
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 社交平台类型
     *
     * @apiNote 必填
     */
    private Integer type;

    /**
     * 社交openid
     *
     * @apiNote 必填
     */
    private String openid;

    /**
     * 社交token
     *
     * @apiNote 必填
     */
    private String token;

    /**
     * 原始Token数据
     *
     * @apiNote 必填，一般是JSON格式
     */
    private String rawTokenInfo;

    /**
     * 用户昵称
     *
     * @apiNote 必填
     */
    private String nickname;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 原始用户数据
     *
     * @apiNote 必填，一般是JSON格式
     */
    private String rawUserInfo;

    /**
     * 最后一次的认证code
     *
     * @apiNote 必填
     */
    private String code;

    /**
     * 最后一次的认证state
     *
     * @apiNote 必填
     */
    private String state;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     *
     * @apiNote 必填
     */
    private LocalDateTime updateTime;
}
