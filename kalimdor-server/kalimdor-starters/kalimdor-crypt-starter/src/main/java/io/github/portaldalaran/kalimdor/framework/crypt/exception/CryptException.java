package io.github.portaldalaran.kalimdor.framework.crypt.exception;


import io.github.portaldalaran.kalimdor.framework.core.exception.ErrorCode;
import io.github.portaldalaran.kalimdor.framework.core.exception.KalimdorException;

/**
 * 加密异常方法
 *
 * @author aohee@163.com
 */
public class CryptException extends KalimdorException {
    public CryptException(ErrorCode code) {
        super(code);
    }

    public CryptException(String code, String message) {
        super(code, message);
    }
}
