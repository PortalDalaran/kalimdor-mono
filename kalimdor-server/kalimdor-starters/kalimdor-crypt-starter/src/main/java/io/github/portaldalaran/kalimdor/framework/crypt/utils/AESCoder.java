package io.github.portaldalaran.kalimdor.framework.crypt.utils;


import org.bouncycastle.util.encoders.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * AES加密处理工具类
 *
 * @author aohee@163.com
 */
public class AESCoder {

    /**
     * AES加密
     *
     * @param content  字符串内容
     * @param password 密钥 Base64
     */
    public static String encrypt(String content, String password) throws Exception {
        return Hex2Util.parseByte2HexStr(aes(content, password, Cipher.ENCRYPT_MODE));
    }

    /**
     * AES加密
     *
     * @param content
     * @param password
     * @return
     * @throws Exception
     */
    public static byte[] encrypt(byte[] content, byte[] password) throws Exception {
        return aes(content, password, Cipher.ENCRYPT_MODE);
    }

    /**
     * AES解密
     *
     * @param content  字符串内容
     * @param password 密钥 Base64
     */
    public static String decrypt(String content, String password) throws Exception {
        return new String(aes(content, password, Cipher.DECRYPT_MODE));
    }

    /**
     * AES解密
     *
     * @param content  字符串内容
     * @param password 密钥 Base64
     */
    public static String decrypt(byte[] content, byte[] password) throws Exception {
        return new String(aes(content, password, Cipher.DECRYPT_MODE));
    }
    /**
     * AES加密/解密 公共方法
     *
     * @param content  字符串
     * @param password 密钥 Base64
     * @param type     加密：{@link Cipher#ENCRYPT_MODE}，解密：{@link Cipher#DECRYPT_MODE}
     */
    private static byte[] aes(String content, String password, int type) throws Exception {
        byte[] byteContent;
        if (type == Cipher.ENCRYPT_MODE) {
            byteContent = content.getBytes(StandardCharsets.UTF_8);
        } else {
            byteContent = Hex2Util.parseHexStr2Byte(content);
        }
        return aes(byteContent, Base64.decode(password), type);
    }

    /**
     * AES加密/解密 公共方法
     *
     * @param byteContent byte
     * @param password    byte
     * @param type        加密：{@link Cipher#ENCRYPT_MODE}，解密：{@link Cipher#DECRYPT_MODE}
     */
    private static byte[] aes(byte[] byteContent, byte[] password, int type) throws Exception {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
        random.setSeed(password);
        generator.init(128, random);
        SecretKey secretKey = generator.generateKey();
        byte[] enCodeFormat = secretKey.getEncoded();
        SecretKeySpec key = new SecretKeySpec(enCodeFormat, "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(type, key);
//        if (type == Cipher.ENCRYPT_MODE) {
//            return Hex2Util.parseByte2HexStr(cipher.doFinal(byteContent));
//        } else {
//            return new String(cipher.doFinal(byteContent));
//        }
        return cipher.doFinal(byteContent);

    }
}
