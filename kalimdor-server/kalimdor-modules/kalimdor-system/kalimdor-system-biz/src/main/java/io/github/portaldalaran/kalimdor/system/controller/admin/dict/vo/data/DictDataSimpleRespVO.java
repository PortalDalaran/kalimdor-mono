package io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data;

import lombok.Data;

/**
 * 管理后台-数据字典精简ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class DictDataSimpleRespVO {

    /**
     * 字典类型
     *
     * @apiNote 必填
     */
    private String dictType;

    /**
     * 字典键值
     *
     * @apiNote 必填
     */
    private String value;

    /**
     * 字典标签
     *
     * @apiNote 必填
     */
    private String label;

    /**
     * 颜色类型
     *
     * @apiNote default、primary、success、info、warning、danger
     */
    private String colorType;

    /**
     * css样式
     */
    private String cssClass;
}
