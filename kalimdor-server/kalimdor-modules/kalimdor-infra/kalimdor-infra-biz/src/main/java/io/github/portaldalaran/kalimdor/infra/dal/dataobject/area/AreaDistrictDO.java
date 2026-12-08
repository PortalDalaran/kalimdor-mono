package io.github.portaldalaran.kalimdor.infra.dal.dataobject.area;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.dataobject.BaseDO;
import io.github.portaldalaran.kalimdor.framework.tenant.core.aop.TenantIgnore;
import lombok.*;

import java.math.BigDecimal;

/**
 *
 * 行政区划DO
 *
 * @author aohee@163.com
 *
 */
@TableName(value = "infra_area_district", autoResultMap = true)
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@KeySequence("infra_area_district_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TenantIgnore
public class AreaDistrictDO extends BaseDO {

    /**
     * ID
     *
     */
    @TableId
    private Long id;

    /**
     * 父ID
     *
     */
    private Long parentId;

    /**
     * 简称
     *
     */
    private String abbr;

    /**
     * 名称
     *
     */
    private String name;

    /**
     * 编码
     *
     */
    private String code;

    /**
     * 区号
     *
     */
    private String zoneCode;

    /**
     * 统计用区划代码
     *
     */
    private String statsCode;

    /**
     * 城乡分类代码
     *
     */
    private String townCode;

    /**
     * 邮编
     *
     */
    private String postcode;

    /**
     * 拼音
     *
     */
    private String spell;

    /**
     * 首字母
     *
     */
    private String initial;

    /**
     * 简拼
     *
     */
    private String logogram;

    /**
     * 英文
     *
     */
    private String englishName;

    /**
     * 纬度
     *
     */
    private BigDecimal latitude;

    /**
     * 经度
     *
     */
    private BigDecimal longitude;

    /**
     * 包含子集
     * <p>
     * <p>
     * 枚举 TODO infra_boolean_string {@link } 对应的类
     */
    private Boolean hasChild;

    /**
     * 等级
     *
     */
    private Long deep;


}
