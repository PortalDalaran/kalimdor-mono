package io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.client;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理后台 - 社交客户端分页RequestVO
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SocialClientPageReqVO extends PageParam {

    /**
     * 应用名
     */
    private String name;

    /**
     * 社交平台的类型
     */
    private Integer socialType;

    /**
     * 用户类型
     */
    private Integer userType;

    /**
     * 客户端编号
     */
    private String clientId;

    /**
     * 状态
     */
    private Integer status;
}
