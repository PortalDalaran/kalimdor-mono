package io.github.portaldalaran.kalimdor.framework.fio.exception;


import io.github.portaldalaran.kalimdor.framework.core.exception.ErrorCode;
import io.github.portaldalaran.kalimdor.framework.core.exception.KalimdorException;

import java.util.List;

/**
 * 文件IO异常
 *
 * @author aohee@163.com
 */
public class FioException extends KalimdorException {

    public FioException(ErrorCode code, Object... params) {
        super(code);
        if (params != null) {
            setParams(List.of(params));
        }
    }

    public FioException(String code, String message) {
        super(code, message);
    }

}
