package io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import io.github.portaldalaran.kalimdor.system.enums.DictTypeConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 管理后台-角色信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@ExcelIgnoreUnannotated
public class RoleRespVO {

    /**
     * 角色编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("角色序号")
    private Long id;

    /**
     * 角色名称
     *
     * @apiNote 必填
     */
    @ExcelProperty("角色名称")
    private String name;

    /**
     * 角色标志
     *
     * @apiNote 必填
     */
    @NotBlank(message = "角色标志不能为空")
    @ExcelProperty("角色标志")
    private String code;

    /**
     * 显示顺序
     *
     * @apiNote 必填
     */
    @ExcelProperty("角色排序")
    private Integer sort;

    /**
     * 状态
     *
     * @apiNote 必填, 参见CommonStatusEnum枚举类
     */
    @ExcelProperty(value = "角色状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

    /**
     * 角色类型
     *
     * @apiNote 必填, 参见RoleTypeEnum枚举类
     */
    private Integer type;

    /**
     * 备注
     */
    private String remark;

    /**
     * 数据范围
     *
     * @apiNote 必填, 参见DataScopeEnum枚举类
     */
    @ExcelProperty(value = "数据范围", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.DATA_SCOPE)
    private Integer dataScope;

    /**
     * 数据范围(指定部门数组)
     */
    private Set<Long> dataScopeDeptIds;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
