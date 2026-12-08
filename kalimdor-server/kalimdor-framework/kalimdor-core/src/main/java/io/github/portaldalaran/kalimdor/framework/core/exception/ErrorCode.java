package io.github.portaldalaran.kalimdor.framework.core.exception;

import io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeGlobalConstants;
import io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeServiceRange;
import lombok.Data;

/**
 * 错误码对象
 *
 * @author aohee@163.com
 * @apiNote 全局错误码，占用 [0, 999], 参见 {@link ErrorCodeGlobalConstants}
 * 业务异常错误码，占用 [1 000 000 000, +∞)，参见 {@link ErrorCodeServiceRange}
 */
@Data
public class ErrorCode {

    /**
     * 错误码
     */
    private final Integer code;
    /**
     * 错误提示
     */
    private final String msg;

    public ErrorCode(Integer code, String message) {
        this.code = code;
        this.msg = message;
    }
}
