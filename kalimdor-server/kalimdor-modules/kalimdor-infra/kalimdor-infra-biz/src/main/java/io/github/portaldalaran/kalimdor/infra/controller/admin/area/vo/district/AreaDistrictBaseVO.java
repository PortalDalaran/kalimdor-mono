package io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 *
 * 行政区划 Base VO
 *
 * @author aohee@163.com
 *
 */
@Data
public class AreaDistrictBaseVO {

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
     *
     */
    @NotNull(message = "包含子集不能为空")
    private Boolean hasChild;

    /**
     * 等级
     *
     */
    private Long deep;
}
