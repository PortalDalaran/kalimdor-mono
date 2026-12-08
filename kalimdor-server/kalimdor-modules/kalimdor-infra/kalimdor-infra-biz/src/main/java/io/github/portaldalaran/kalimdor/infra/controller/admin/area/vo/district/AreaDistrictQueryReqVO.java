package io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district;

import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaDistrictDO;
import io.github.portaldalaran.taming.pojo.QueryCriteria;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;


/**
 *
 * 行政区划list查询RequestVO
 *
 * @author aohee@163.com
 *
 */
@Data
public class AreaDistrictQueryReqVO extends QueryCriteria<AreaDistrictDO> {

    /**
     * ID
     *
     */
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
     *
     */
    private Boolean hasChild;

    /**
     * 等级
     *
     */
    private Long deep;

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

}
