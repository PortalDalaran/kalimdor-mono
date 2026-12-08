package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.write.style.ColumnWidth;
import cn.idev.excel.annotation.write.style.ContentStyle;
import cn.idev.excel.annotation.write.style.HeadFontStyle;
import cn.idev.excel.annotation.write.style.HeadStyle;
import cn.idev.excel.enums.poi.HorizontalAlignmentEnum;
import cn.idev.excel.enums.poi.VerticalAlignmentEnum;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 *
 * 参数配置ExcelVO
 *
 * @author admin
 *
 */
@Data
@Accessors(chain = false)
@ExcelIgnoreUnannotated
@HeadFontStyle(fontHeightInPoints = 12)
@HeadStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER, verticalAlignment = VerticalAlignmentEnum.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER, verticalAlignment = VerticalAlignmentEnum.CENTER)
@ColumnWidth(12)
public class ConfigParameterExcelVO {


    /**
     * 参数主键
     *
     */
    @ExcelProperty("ID")
    private Long id;

    /**
     * 参数分组
     *
     */
    @ExcelProperty("参数分组")
    private String category;

    /**
     * 参数类型
     *
     */
    @ExcelProperty(value = "参数类型", converter = DictConvert.class)
    @DictFormat("infra_config_type")
    private Integer type;

    /**
     * 参数名称
     *
     */
    @ExcelProperty("参数名称")
    private String name;

    /**
     * 参数键名
     *
     */
    @ExcelProperty("参数键名")
    private String configKey;

    /**
     * 参数键值
     *
     * @description 配置值，直接导出原始值
     *
     */
    @ExcelProperty("参数键值")
    private String value;

    /**
     * 是否可见
     *
     * @description 使用了DictConvert，根据infra_boolean_string定义，确定该值范围
     *
     */
    @ExcelProperty(value = "是否可见", converter = DictConvert.class)
    @DictFormat("infra_boolean_string")
    private Boolean visible;

    /**
     * 备注
     *
     */
    @ExcelProperty("备注")
    private String remark;

    /**
     * 创建时间
     *
     */
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
