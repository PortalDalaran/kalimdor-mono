package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.client;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理后台 - OAuth2 客户端分页 Request VO
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OAuth2ClientPageReqVO extends PageParam {

    /**
     * 应用名
     */
    private String name;

    /**
     * 状态
     *
     * @apiNote 参见 CommonStatusEnum 枚举
     */
    private Integer status;

}
