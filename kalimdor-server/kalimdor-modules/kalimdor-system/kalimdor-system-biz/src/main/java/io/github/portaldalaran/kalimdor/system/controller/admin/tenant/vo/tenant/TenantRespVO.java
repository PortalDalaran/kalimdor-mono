package io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.tenant;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import io.github.portaldalaran.kalimdor.system.enums.DictTypeConstants;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理后台-租户ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@ExcelIgnoreUnannotated
public class TenantRespVO {

    /**
     * 租户编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("租户编号")
    private Long id;

    /**
     * 租户名
     *
     * @apiNote 必填
     */
    @ExcelProperty("租户名")
    private String name;

    /**
     * 联系人
     *
     * @apiNote 必填
     */
    @ExcelProperty("联系人")
    private String contactName;

    /**
     * 联系手机
     */
    @ExcelProperty("联系手机")
    private String contactMobile;

    /**
     * 租户状态
     *
     * @apiNote 必填
     */
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

    /**
     * 绑定域名数组
     */
    private List<String> websites;

    /**
     * 租户套餐编号
     *
     * @apiNote 必填
     */
    private Long packageId;

    /**
     * 过期时间
     *
     * @apiNote 必填
     */
    private LocalDateTime expireTime;

    /**
     * 账号数量
     *
     * @apiNote 必填
     */
    private Integer accountCount;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
