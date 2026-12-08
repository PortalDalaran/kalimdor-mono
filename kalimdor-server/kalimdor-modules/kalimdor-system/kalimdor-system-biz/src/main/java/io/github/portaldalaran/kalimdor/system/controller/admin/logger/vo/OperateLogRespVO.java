package io.github.portaldalaran.kalimdor.system.controller.admin.logger.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台-操作日志ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@ExcelIgnoreUnannotated
public class OperateLogRespVO {

    /**
     * 日志编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("日志编号")
    private Long id;

    /**
     * 链路追踪编号
     *
     * @apiNote 必填
     */
    private String traceId;

    /**
     * 用户编号
     *
     * @apiNote 必填
     */
    private Long userId;

    /**
     * 用户昵称
     *
     * @apiNote 必填
     */
    @ExcelProperty("操作人")
    private String userName;

    /**
     * 操作模块类型
     *
     * @apiNote 必填
     */
    @ExcelProperty("操作模块类型")
    private String type;

    /**
     * 操作名
     *
     * @apiNote 必填
     */
    @ExcelProperty("操作名")
    private String subType;

    /**
     * 操作模块业务编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("操作模块业务编号")
    private Long bizId;

    /**
     * 操作明细
     */
    private String action;

    /**
     * 拓展字段
     */
    private String extra;

    /**
     * 请求方法名
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "请求方法名不能为空")
    private String requestMethod;

    /**
     * 请求地址
     *
     * @apiNote 必填
     */
    private String requestUrl;

    /**
     * 用户IP
     *
     * @apiNote 必填
     */
    private String userIp;

    /**
     * 浏览器UserAgent
     *
     * @apiNote 必填
     */
    private String userAgent;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
