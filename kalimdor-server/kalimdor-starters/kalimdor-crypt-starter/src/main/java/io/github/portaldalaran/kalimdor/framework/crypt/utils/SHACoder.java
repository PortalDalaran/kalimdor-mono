package io.github.portaldalaran.kalimdor.framework.crypt.utils;

import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * SHA-256加密
 *
 * @author aohee@163.com
 */
@Slf4j
public class SHACoder {
    public static final String SHA_224 = "sha-224";
    public static final String SHA_256 = "sha-256";
    public static final String SHA_384 = "sha-384";
    public static final String SHA_512 = "sha-512";

    public static String getSha224(String value) throws Exception {
        return getSHA(value, SHA_224);
    }

    public static String getSha256(String value) throws Exception {
        return getSHA(value, SHA_256);
    }

    public static String getSha256(byte[] value) throws Exception {
        return getSHA(value, SHA_256);
    }

    public static String getSha384(String value) throws Exception {
        return getSHA(value, SHA_384);
    }

    public static String getSha512(String value) throws Exception {
        return getSHA(value, SHA_512);
    }

    /**
     * 实现SHA256加密
     *
     * @param value 加密源数据
     * @return 加密后的数据
     */
    public static String getSHA(String value, String type) throws Exception {

        //1、获取消息摘要对象 SHA-256
        MessageDigest messageDigest = MessageDigest.getInstance(type);
        // 2、使用指定的字节更新摘要
        messageDigest.update(value.getBytes(StandardCharsets.UTF_8));
        //生成
        byte[] bytes = messageDigest.digest();
        StringBuilder stringBuffer = new StringBuilder();
        for (byte aByte : bytes) {
            String temp = Integer.toHexString(aByte & 0xFF);
            if (temp.length() == 1) {
                //1得到一位的进行补0操作
                stringBuffer.append("0");
            }
            stringBuffer.append(temp);
        }
        return stringBuffer.toString();
    }

    /**
     * 实现SHA256加密
     *
     * @param content 加密源数据
     * @return 加密后的数据
     */
    public static String getSHA(byte[] content, String type) throws Exception {

        //1、获取消息摘要对象 SHA-256
        MessageDigest messageDigest = MessageDigest.getInstance(type);
        // 2、使用指定的字节更新摘要
        messageDigest.update(content);
        //生成
        byte[] bytes = messageDigest.digest();
        StringBuilder stringBuffer = new StringBuilder();
        for (byte aByte : bytes) {
            String temp = Integer.toHexString(aByte & 0xFF);
            if (temp.length() == 1) {
                //1得到一位的进行补0操作
                stringBuffer.append("0");
            }
            stringBuffer.append(temp);
        }
        return stringBuffer.toString();
    }
}
