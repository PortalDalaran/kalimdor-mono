package io.github.portaldalaran.kalimdor.auth.controller.admin.logger.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.core.constant.DictTypeConstants;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台-登录日志ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@ExcelIgnoreUnannotated
public class LoginLogRespVO {

    /**
     * 日志编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("日志主键")
    private Long id;

    /**
     * 日志类型
     *
     * @apiNote 必填，参见LoginLogTypeEnum枚举类
     */
    @ExcelProperty(value = "日志类型", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.LOGIN_TYPE)
    private Integer logType;

    /**
     * 用户编号
     */
    private Long userId;

    /**
     * 用户类型
     *
     * @apiNote 必填，参见UserTypeEnum枚举
     */
    private Integer userType;

    /**
     * 链路追踪编号
     */
    private String traceId;

    /**
     * 用户账号
     *
     * @apiNote 必填
     */
    @ExcelProperty("用户账号")
    private String username;

    /**
     * 登录结果
     *
     * @apiNote 必填，参见LoginResultEnum枚举类
     */
    @ExcelProperty(value = "登录结果", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.LOGIN_RESULT)
    private Integer result;

    /**
     * 用户IP
     *
     * @apiNote 必填
     */
    @ExcelProperty("登录IP")
    private String userIp;

    /**
     * 浏览器UserAgent
     */
    @ExcelProperty("浏览器UA")
    private String userAgent;

    /**
     * 登录时间
     */
    @ExcelProperty("登录时间")
    private LocalDateTime createTime;

}
