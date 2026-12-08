package io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import io.github.portaldalaran.kalimdor.system.enums.DictTypeConstants;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台-岗位信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@ExcelIgnoreUnannotated
public class PostRespVO {

    /**
     * 岗位序号
     *
     * @apiNote 必填
     */
    @ExcelProperty("岗位序号")
    private Long id;

    /**
     * 岗位名称
     *
     * @apiNote 必填
     */
    @ExcelProperty("岗位名称")
    private String name;

    /**
     * 岗位编码
     *
     * @apiNote 必填
     */
    @ExcelProperty("岗位编码")
    private String code;

    /**
     * 显示顺序
     *
     * @apiNote 必填
     */
    @ExcelProperty("岗位排序")
    private Integer sort;

    /**
     * 状态,参见CommonStatusEnum枚举类
     *
     * @apiNote 必填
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
