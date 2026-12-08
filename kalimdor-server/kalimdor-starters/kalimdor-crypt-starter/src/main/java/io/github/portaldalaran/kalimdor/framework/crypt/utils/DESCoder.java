package io.github.portaldalaran.kalimdor.framework.crypt.utils;


import org.bouncycastle.util.encoders.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import java.security.SecureRandom;

/**
 * DES加密处理工具类
 *
 * @author aohee@163.com
 */
public class DESCoder {


    /**
     * DES加密
     *
     * @param content  字符串内容
     * @param password 密钥
     */
    public static String encrypt(String content, String password) throws Exception {
        return des(content, password, Cipher.ENCRYPT_MODE);
    }


    /**
     * DES解密
     *
     * @param content  字符串内容
     * @param password 密钥
     */
    public static String decrypt(String content, String password) throws Exception {
        return des(content, password, Cipher.DECRYPT_MODE);
    }

    /**
     * DES加密/解密公共方法
     *
     * @param content  字符串内容
     * @param password 密钥
     * @param type     加密：{@link Cipher#ENCRYPT_MODE}，解密：{@link Cipher#DECRYPT_MODE}
     */
    private static String des(String content, String password, int type) throws Exception {
        SecureRandom random = new SecureRandom();
        DESKeySpec desKey = new DESKeySpec(Base64.decode(password));
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
        Cipher cipher = Cipher.getInstance("DES");
        cipher.init(type, keyFactory.generateSecret(desKey), random);

        if (type == Cipher.ENCRYPT_MODE) {
            byte[] byteContent = content.getBytes("utf-8");
            return Hex2Util.parseByte2HexStr(cipher.doFinal(byteContent));
        } else {
            byte[] byteContent = Hex2Util.parseHexStr2Byte(content);
            assert byteContent != null;
            return new String(cipher.doFinal(byteContent));
        }

    }


}
