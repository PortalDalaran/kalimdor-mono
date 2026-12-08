package io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import io.github.portaldalaran.kalimdor.system.enums.DictTypeConstants;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台-字典类型信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@ExcelIgnoreUnannotated
public class DictTypeRespVO {

    /**
     * 字典类型编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("字典主键")
    private Long id;

    /**
     * 字典名称
     *
     * @apiNote 必填
     */
    @ExcelProperty("字典名称")
    private String name;

    /**
     * 字典类型
     *
     * @apiNote 必填
     */
    @ExcelProperty("字典类型")
    private String type;

    /**
     * 状态
     *
     * @apiNote 必填, 参见CommonStatusEnum枚举类
     */
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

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
