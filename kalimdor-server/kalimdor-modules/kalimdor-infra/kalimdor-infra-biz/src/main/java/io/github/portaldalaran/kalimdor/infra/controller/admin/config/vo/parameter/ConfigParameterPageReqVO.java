package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter;

import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigParameterDO;
import io.github.portaldalaran.taming.pojo.PageCriteria;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 *
 * 参数配置分页RequestVO
 *
 * @author admin
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ConfigParameterPageReqVO extends PageCriteria<ConfigParameterDO> {

    /**
     * 参数分组
     *
     */
    private String category;

    /**
     * 参数类型
     *
     */
    private Integer type;

    /**
     * 参数名称
     *
     */
    private String name;

    /**
     * 参数键名
     *
     */
    private String configKey;

    /**
     * 参数键值
     *
     */
    private String value;

    /**
     * 是否可见
     *
     */
    private Boolean visible;

    /**
     * 备注
     *
     */
    private String remark;

    /**
     * 创建时间
     *
     */
    private LocalDateTime createTime;

}
