package io.github.portaldalaran.kalimdor.infra.dal.dataobject.config;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.dataobject.BaseDO;
import io.github.portaldalaran.kalimdor.infra.enums.config.ConfigTypeEnum;
import lombok.*;

/**
 *
 * 分页查询配置DO
 *
 * @author aohee@163.com
 *
 */
@TableName(value = "infra_config_paging", autoResultMap = true)
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@KeySequence("infra_config_paging_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfigPagingDO extends BaseDO {

    /**
     * ID
     *
     */
    @TableId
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
     * 枚举 infra_config_paging_type {@link ConfigTypeEnum} 对应的类
     */
    private Integer type;

    /**
     * 配置JSON
     *
     */
    private String configData;
}
