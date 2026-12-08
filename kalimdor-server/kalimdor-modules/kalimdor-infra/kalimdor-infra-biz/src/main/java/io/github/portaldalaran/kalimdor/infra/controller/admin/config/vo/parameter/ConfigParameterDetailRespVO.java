package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 *
 * 参数配置DetailResponseVO
 *
 * @author admin
 *
 */
@Data
@ToString(callSuper = true)
public class ConfigParameterDetailRespVO {


    /**
     * 参数主键
     *
     */
    private Long id;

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
