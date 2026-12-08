package io.github.portaldalaran.kalimdor.framework.crypt;


import io.github.portaldalaran.kalimdor.framework.core.helper.SpringBeanHelper;
import io.github.portaldalaran.kalimdor.framework.crypt.config.CryptProperties;
import io.github.portaldalaran.kalimdor.framework.crypt.constant.ErrorCodeCryptConstants;
import io.github.portaldalaran.kalimdor.framework.crypt.exception.CryptException;
import io.github.portaldalaran.kalimdor.framework.crypt.sm.SM2Coder;
import io.github.portaldalaran.kalimdor.framework.crypt.sm.SM4Coder;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.AESCoder;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.DESCoder;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.RSACoder;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.SHACoder;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.util.encoders.Base64;

import java.nio.charset.StandardCharsets;


/**
 * 加密工具类
 *
 * @author aohee@163.com
 */
@Slf4j
public class CryptHelper {

    private static volatile CryptProperties cryptProperties;

    public CryptHelper(CryptProperties cryptProperties) {
        CryptHelper.cryptProperties = cryptProperties;
    }

    private static CryptProperties getCryptProperties() {
        CryptProperties local = cryptProperties;
        if (local != null) {
            return local;
        }
        try {
            local = SpringBeanHelper.getBean(CryptProperties.class);
            cryptProperties = local;
            return local;
        } catch (Throwable ex) {
            return new CryptProperties();
        }
    }

    public static String decryptByRSA(String data) {
        try {
            return RSACoder.decryptByPrivateKey(data, RSACoder.getPrivateKey(getCryptProperties().getRsaPrivateKey()));
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.RSA_DECRYPT_ERROR);
        }
    }

    public static String encryptByRSA(String text) {

        try {
            return RSACoder.encryptByPublicKey(text, RSACoder.getPublicKey(getCryptProperties().getRsaPublicKey()));
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.RSA_ENCRYPT_ERROR);
        }
    }

    public static String getSHA(String value) {
        try {
            return SHACoder.getSHA(value, getCryptProperties().getShaType());
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.GET_SHA_ERROR);
        }
    }

    public static String getSHA(String value, String shaType) {
        try {
            return SHACoder.getSHA(value, shaType);
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.GET_SHA_ERROR);
        }
    }

    /**
     * DES加密
     *
     * @param content 字符串内容
     */
    public static String encryptByDES(String content) {
        try {
            return DESCoder.encrypt(content, getCryptProperties().getDesKey());
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.DES_ENCRYPT_ERROR);
        }
    }

    /**
     * DES解密
     *
     * @param content 字符串内容
     */
    public static String decryptByDES(String content) {
        try {
            return DESCoder.decrypt(content, getCryptProperties().getDesKey());
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.DES_DECRYPT_ERROR);
        }
    }

    /**
     * AES加密
     *
     * @param content 字符串内容
     */
    public static String encryptByAES(String content) {
        try {
            return AESCoder.encrypt(content, getCryptProperties().getAesKey());
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.AES_ENCRYPT_ERROR);
        }
    }

    /**
     * AES解密
     *
     * @param content 字符串内容
     */
    public static String decryptByAES(String content) {
        try {
            return AESCoder.decrypt(content, getCryptProperties().getAesKey());
        } catch (Exception e) {
            log.error("", e);
            // 修复错误码常量
            throw new CryptException(ErrorCodeCryptConstants.AES_DECRYPT_ERROR);
        }
    }

    /**
     * 私钥解密
     *
     * @param input 待解密数据
     * @return 解密后数据
     */
    public static String decryptBySM2(String input) {
        try {
            return SM2Coder.decrypt(input, getCryptProperties().getSm2PrivateKey());
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.SM2_DECRYPT_ERROR);
        }
    }

    /**
     * 公钥加密
     *
     * @param input 待加密数据
     * @return 加密后数据
     */
    public static String encryptBySM2(String input) {
        try {
            CryptProperties properties = getCryptProperties();
            return SM2Coder.encrypt(input, properties.getSm2PublicKeyX(), properties.getSm2PublicKeyY());
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.SM2_ENCRYPT_ERROR);
        }
    }

    /**
     * 私钥签名
     *
     * @param input 待签名数据
     * @param id    用户标识
     * @return 签名后数据
     */
    public static String signBySM2(String input, byte[] id) {
        try {
            return SM2Coder.sign(input.getBytes(StandardCharsets.UTF_8), getCryptProperties().getSm2PrivateKey(), id);
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.SM2_SIGN_ERROR);
        }
    }

    /**
     * 公钥验证签名
     *
     * @param input   原始数据
     * @param signStr 签名 by Base64
     * @param id      用户标识
     * @return 是否验证通过
     */
    public static boolean verifySignBySM2(String input, String signStr, byte[] id) {
        try {
            CryptProperties properties = getCryptProperties();
            return SM2Coder.verifySign(input.getBytes(StandardCharsets.UTF_8), signStr, properties.getSm2PublicKeyX(), properties.getSm2PublicKeyY(), id);
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.SM2_SIGN_ERROR);
        }
    }

    /**
     * SM4 加密
     *
     * @param input 待加密数据
     * @return 加密后数据
     */
    public static String encryptBySM4(String input) {
        try {
            CryptProperties properties = getCryptProperties();
            byte[] result = SM4Coder.encrypt(input.getBytes(StandardCharsets.UTF_8), Base64.decode(properties.getSm4Key()), properties.getSm4Mode(), Base64.decode(properties.getSm4Iv()));
            return Base64.toBase64String(result);
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.SM4_ENCRYPT_ERROR);
        }
    }

    /**
     * SM4 解密
     *
     * @param input 密文数据
     * @return 解密后数据
     */
    public static String decryptBySM4(String input) {
        try {
            CryptProperties properties = getCryptProperties();
            byte[] result = SM4Coder.decrypt(Base64.decode(input), Base64.decode(properties.getSm4Key()), properties.getSm4Mode(), Base64.decode(properties.getSm4Iv()));
            //因为在no padding模式下必须为16位，添加了空的byte所以在decrypt后要trim不然equals会不用样
            return new String(result).trim();
        } catch (Exception e) {
            log.error("", e);
            throw new CryptException(ErrorCodeCryptConstants.SM4_DECRYPT_ERROR);
        }
    }
}
