package io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.client;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台 - 社交客户端ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class SocialClientRespVO {

    /**
     * 编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 应用名
     *
     * @apiNote 必填
     */
    private String name;

    /**
     * 社交平台的类型
     *
     * @apiNote 必填
     */
    private Integer socialType;

    /**
     * 用户类型
     *
     * @apiNote 必填
     */
    private Integer userType;

    /**
     * 客户端编号
     *
     * @apiNote 必填
     */
    private String clientId;

    /**
     * 客户端密钥
     *
     * @apiNote 必填
     */
    private String clientSecret;

    /**
     * 授权方的网页应用编号
     *
     * @apiNote 必填
     */
    private String agentId;

    /**
     * 状态
     *
     * @apiNote 必填
     */
    private Integer status;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
