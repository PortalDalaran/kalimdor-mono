package io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user;

import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import io.github.portaldalaran.kalimdor.system.enums.DictTypeConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 用户Excel导入VO
 *
 * @author aohee@163.com
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = false) // 设置 chain = false，避免用户导入有问题
public class UserImportExcelVO {

    /**
     * 登录名称
     */
    @ExcelProperty("登录名称")
    private String username;

    /**
     * 用户名称
     */
    @ExcelProperty("用户名称")
    private String nickname;

    /**
     * 部门编号
     */
    @ExcelProperty("部门编号")
    private Long deptId;

    /**
     * 用户邮箱
     */
    @ExcelProperty("用户邮箱")
    private String email;

    /**
     * 手机号码
     */
    @ExcelProperty("手机号码")
    private String mobile;

    /**
     * 用户性别
     *
     * @apiNote 参见SexEnum枚举类
     */
    @ExcelProperty(value = "用户性别", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.USER_SEX)
    private Integer sex;

    /**
     * 账号状态
     *
     * @apiNote 参见CommonStatusEnum枚举类
     */
    @ExcelProperty(value = "账号状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;
}
