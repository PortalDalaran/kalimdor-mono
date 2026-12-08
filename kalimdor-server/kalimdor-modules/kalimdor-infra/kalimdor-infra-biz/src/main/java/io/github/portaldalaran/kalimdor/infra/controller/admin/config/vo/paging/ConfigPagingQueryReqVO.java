package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging;

import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigPagingDO;
import io.github.portaldalaran.taming.pojo.QueryCriteria;
import lombok.Data;

import java.time.LocalDateTime;


/**
 *
 * 分页查询配置list查询RequestVO
 *
 * @author aohee@163.com
 *
 */
@Data
public class ConfigPagingQueryReqVO extends QueryCriteria<ConfigPagingDO> {

    /**
     * ID
     *
     */
    private Long id;

    /**
     * 用户ID
     *
     */
    private Long userId;

    /**
     * 用户昵称
     *
     */
    private String userNickname;

    /**
     * 实体名称
     *
     */
    private String modelName;

    /**
     * 实体编码
     *
     */
    private String modelCode;

    /**
     * 类型
     *
     * @mock 0=none,1=init,2=custom
     */
    private Integer type;

    /**
     * 配置JSON
     *
     */
    private String configData;

    /**
     * 创建者
     *
     */
    private String creator;

    /**
     * 创建时间
     *
     */
    private LocalDateTime createTime;

    /**
     * 更新者
     *
     */
    private String updater;

    /**
     * 更新时间
     *
     */
    private LocalDateTime updateTime;

    /**
     * 是否删除
     *
     */
    private Boolean deleted;

    /**
     * 租户编号
     *
     */
    private Long tenantId;

}
