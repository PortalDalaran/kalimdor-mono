package io.github.portaldalaran.kalimdor.framework.crypt.utils;

import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.crypto.digests.*;
import org.bouncycastle.crypto.macs.HMac;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.util.encoders.Base64;

import java.nio.charset.StandardCharsets;

/**
 * HMAC编码器工具类
 * 支持HmacSHA384、HmacSHA512、HmacSHA256、HmacSHA1、HmacMD5算法
 * 基于Bouncy Castle实现
 *
 * @author aohee@163.com
 */
@Slf4j
public class HMacUtils {

    public static final String HMAC_MD5 = "HmacMD5";
    public static final String HMAC_SHA1 = "HmacSHA1";
    public static final String HMAC_SHA256 = "HmacSHA256";
    public static final String HMAC_SHA384 = "HmacSHA384";
    public static final String HMAC_SHA512 = "HmacSHA512";

    /**
     * 使用HMAC算法对数据进行签名
     *
     * @param algorithm 算法名称
     * @param data      要签名的数据
     * @param key       密钥
     * @return 签名结果字节数组
     */
    public static byte[] sign(String algorithm, String data, String key) {
        try {
            return sign(algorithm, data.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            log.error("{}签名失败！", algorithm, e);
            return null;
        }
    }

    /**
     * 使用HMAC算法对数据进行签名
     *
     * @param algorithm 算法名称
     * @param data      要签名的数据字节数组
     * @param key       密钥字节数组
     * @return 签名结果字节数组
     */
    public static byte[] sign(String algorithm, byte[] data, byte[] key) {
        try {
            HMac hMac = getHMac(algorithm);
            hMac.init(new KeyParameter(key));
            hMac.update(data, 0, data.length);
            byte[] result = new byte[hMac.getMacSize()];
            hMac.doFinal(result, 0);
            //new String(Hex.encode(result));
            return result;
        } catch (Exception e) {
            log.error("{}签名失败！", algorithm, e);
            return null;
        }
    }

    /**
     * 使用HMAC算法对数据进行签名
     *
     * @param algorithm 算法名称
     * @param data      要签名的数据
     * @param key       密钥
     * @return 签名结果的十六进制字符串
     */
    public static String signBase64(String algorithm, String data, String key) {
        try {
            return signBase64(algorithm, data.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            log.error("{}签名失败！", algorithm, e);
            return null;
        }
    }

    /**
     * 使用HMAC算法对数据进行签名
     *
     * @param algorithm 算法名称
     * @param data      要签名的数据字节数组
     * @param key       密钥字节数组
     * @return 签名结果的十六进制字符串
     */
    public static String signBase64(String algorithm, byte[] data, byte[] key) {
        try {
            HMac hMac = getHMac(algorithm);
            hMac.init(new KeyParameter(key));
            hMac.update(data, 0, data.length);
            byte[] result = new byte[hMac.getMacSize()];
            hMac.doFinal(result, 0);
            return new String(Base64.encode(result));
        } catch (Exception e) {
            log.error("{}签名失败！", algorithm, e);
            return null;
        }
    }

    private static HMac getHMac(String algorithm) {
        return switch (algorithm) {
            case HMAC_SHA384 -> new HMac(new SHA384Digest());
            case HMAC_SHA512 -> new HMac(new SHA512Digest());
            case HMAC_SHA1 -> new HMac(new SHA1Digest());
            case HMAC_MD5 -> new HMac(new MD5Digest());
            default -> new HMac(new SHA256Digest());
        };
    }

}