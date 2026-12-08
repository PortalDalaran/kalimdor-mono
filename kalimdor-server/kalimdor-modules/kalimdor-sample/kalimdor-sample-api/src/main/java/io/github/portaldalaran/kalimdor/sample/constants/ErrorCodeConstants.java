package io.github.portaldalaran.kalimdor.sample.constants;

import io.github.portaldalaran.kalimdor.framework.core.exception.ErrorCode;

/**
 * sample 模块错误码（段 1-001-xxx）
 *
 * @author aohee@163.com
 */
public interface ErrorCodeConstants {

    ErrorCode SAMPLE_ITEM_NOT_EXISTS = new ErrorCode(1_001_001_001, "示例内容不存在");

    ErrorCode MEMBER_NOT_EXISTS = new ErrorCode(1_001_002_001, "会员不存在");
    ErrorCode MEMBER_MOBILE_EXISTS = new ErrorCode(1_001_002_002, "手机号已被其他账号使用");
    ErrorCode MEMBER_DISABLED = new ErrorCode(1_001_002_003, "账号已被禁用");
}
