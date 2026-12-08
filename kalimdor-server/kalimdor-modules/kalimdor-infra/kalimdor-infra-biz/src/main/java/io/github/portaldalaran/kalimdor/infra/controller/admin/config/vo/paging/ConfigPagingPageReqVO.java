package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging;

import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigPagingDO;
import io.github.portaldalaran.taming.pojo.PageCriteria;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 *
 * 分页查询配置分页RequestVO
 *
 * @author aohee@163.com
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ConfigPagingPageReqVO extends PageCriteria<ConfigPagingDO> {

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

}
