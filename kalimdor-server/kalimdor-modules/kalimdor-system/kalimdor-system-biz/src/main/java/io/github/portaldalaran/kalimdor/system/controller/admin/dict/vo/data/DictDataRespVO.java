package io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import io.github.portaldalaran.kalimdor.system.enums.DictTypeConstants;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台-字典数据信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@ExcelIgnoreUnannotated
public class DictDataRespVO {

    /**
     * 字典数据编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("字典编码")
    private Long id;

    /**
     * 显示顺序
     *
     * @apiNote 必填
     */
    @ExcelProperty("字典排序")
    private Integer sort;

    /**
     * 字典标签
     *
     * @apiNote 必填
     */
    @ExcelProperty("字典标签")
    private String label;

    /**
     * 字典值
     *
     * @apiNote 必填
     */
    @ExcelProperty("字典键值")
    private String value;

    /**
     * 字典类型
     *
     * @apiNote 必填
     */
    @ExcelProperty("字典类型")
    private String dictType;

    /**
     * 状态
     *
     * @apiNote 必填, 见CommonStatusEnum枚举
     */
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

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

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
