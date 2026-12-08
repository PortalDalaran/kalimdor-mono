package io.github.portaldalaran.kalimdor.framework.crypt.constant;


import io.github.portaldalaran.kalimdor.framework.core.exception.ErrorCode;

/**
 * Crypt错误号
 *
 * @author aohee@163.com
 */
public interface ErrorCodeCryptConstants {

    ErrorCode RSA_DECRYPT_ERROR = new ErrorCode(110201, "RSA decrypt error!");
    ErrorCode RSA_ENCRYPT_ERROR = new ErrorCode(110202, "RSA encrypt error!");

    ErrorCode GET_SHA_ERROR = new ErrorCode(110203, "get SHA error!");
    ErrorCode DES_DECRYPT_ERROR = new ErrorCode(110204, "DES decrypt error!");
    ErrorCode DES_ENCRYPT_ERROR = new ErrorCode(110205, "DES encrypt error!");

    ErrorCode AES_DECRYPT_ERROR = new ErrorCode(110206, "AES decrypt error!");
    ErrorCode AES_ENCRYPT_ERROR = new ErrorCode(110207, "AES encrypt error!");

    ErrorCode SM2_DECRYPT_ERROR = new ErrorCode(110208, "SM2 decrypt error!");
    ErrorCode SM2_ENCRYPT_ERROR = new ErrorCode(110209, "SM2 encrypt error!");

    ErrorCode SM2_SIGN_ERROR = new ErrorCode(110210, "SM2 sign error!");
    ErrorCode SM4_DECRYPT_ERROR = new ErrorCode(110211, "SM4 decrypt error!");
    ErrorCode SM4_ENCRYPT_ERROR = new ErrorCode(110212, "SM4 encrypt error!");
}
