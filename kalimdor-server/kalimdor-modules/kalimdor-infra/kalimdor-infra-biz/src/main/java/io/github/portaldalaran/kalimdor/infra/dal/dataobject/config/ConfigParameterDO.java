package io.github.portaldalaran.kalimdor.infra.dal.dataobject.config;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.dataobject.BaseDO;
import io.github.portaldalaran.kalimdor.framework.tenant.core.aop.TenantIgnore;
import io.github.portaldalaran.kalimdor.infra.enums.config.ConfigTypeEnum;
import io.github.portaldalaran.talons.annotation.UniqueField;
import lombok.*;

/**
 *
 * 参数配置DO
 *
 * @author admin
 *
 */
@TableName(value = "infra_config_parameter", autoResultMap = true)
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@KeySequence("infra_config_parameter_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TenantIgnore
public class ConfigParameterDO extends BaseDO {

    /**
     * 参数主键
     *
     */
    @TableId
    private Long id;

    /**
     * 参数分组
     *
     */
    private String category;

    /**
     * 参数类型
     * 枚举  infra_config_type {@link ConfigTypeEnum } 对应的类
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
    @UniqueField(message = "参数键名已存在")
    private String configKey;

    /**
     * 参数键值
     */
    private String value;

    /**
     * 是否可见
     * 枚举  TODO infra_boolean_string {@link } 对应的类
     */
    private Boolean visible;

    /**
     * 备注
     *
     */
    private String remark;


}
