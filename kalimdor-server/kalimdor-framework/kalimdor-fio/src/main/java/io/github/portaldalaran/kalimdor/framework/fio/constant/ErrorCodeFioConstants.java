package io.github.portaldalaran.kalimdor.framework.fio.constant;


import io.github.portaldalaran.kalimdor.framework.core.exception.ErrorCode;

/**
 * web module ErrorCode
 *
 * @author aohee@163.com
 */
public interface ErrorCodeFioConstants {

    /**
     * 第{}行，第{}列解析异常，数据为:{}
     */
    ErrorCode EXCEL_CONVERT_FAILED = new ErrorCode(110011, "第{}行，第{}列解析异常，数据为:{}");
    /**
     * "导入excel数据，保存失败"
     */
    ErrorCode EXCEL_SAVE_FAILED = new ErrorCode(110012, "导入excel数据，保存失败");
}
