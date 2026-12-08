package io.github.portaldalaran.kalimdor.framework.commons.exception;

import java.text.MessageFormat;

/**
 * 通用异常
 */
public class CommonException extends RuntimeException {

    public CommonException(Throwable e) {
        super(ExceptionUtils.getMessage(e), e);
    }

    public CommonException(String message) {
        super(message);
    }

    public CommonException(String messageTemplate, Object... params) {
        super(MessageFormat.format(messageTemplate, params));
    }

    public CommonException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public CommonException(String message, Throwable throwable, boolean enableSuppression, boolean writableStackTrace) {
        super(message, throwable, enableSuppression, writableStackTrace);
    }

    public CommonException(Throwable throwable, String messageTemplate, Object... params) {
        super(MessageFormat.format(messageTemplate, params), throwable);
    }
}
