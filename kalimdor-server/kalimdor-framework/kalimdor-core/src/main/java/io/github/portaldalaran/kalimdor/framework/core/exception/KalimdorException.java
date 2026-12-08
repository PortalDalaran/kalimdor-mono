package io.github.portaldalaran.kalimdor.framework.core.exception;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 异常基类
 *
 * @author aohee@163.com
 */
@Getter
@Setter
@Slf4j
public class KalimdorException extends RuntimeException {
    /**
     * 错误编码
     */
    private String code;
    /**
     * 错误提示
     */
    private String message;
    /**
     * 错误提示参数
     */
    private List<Object> params;

    public KalimdorException(ErrorCode errorCode, Object... params) {
        this.message = errorCode.getMsg();
        this.code = errorCode.getCode().toString();
        if (params != null) {
            this.params = List.of(params);
        }
    }

    public KalimdorException(String code, String message, Object... params) {
        this.message = message;
        this.code = code;
        if (params != null) {
            this.params = List.of(params);
        }
    }
}
