package io.github.portaldalaran.kalimdor.framework.crypt.sm;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.Security;
import java.security.spec.AlgorithmParameterSpec;

/**
 * 国密SM4对称加解密算法帮助类
 *
 * @author aohee@163.com
 * @apiNote SM4分组密码算法是我国自主设计的分组对称密码算法，用于实现数据的加密/解密运算，以保证数据和信息的机密性。
 * 要保证一个对称密码算法的安全性的基本条件是其具备足够的密钥长度，
 * SM4算法与AES算法具有相同的密钥长度分组长度128比特，因此在安全性上高于3DES算法。
 */
public class SM4Coder {
    static {
        Security.addProvider(new BouncyCastleProvider());
    }


    /**
     * SM4 加密
     *
     * @param input   明文数据  当在nopadding模式下必须为16位
     * @param key     密钥
     * @param sm4Mode 加密模式和padding模式
     * @param iv      初始向量(ECB模式下传NULL)
     * @return
     * @throws Exception
     */
    public static byte[] encrypt(byte[] input, byte[] key, String sm4Mode, byte[] iv) throws Exception {
        return sm4(input, key, sm4Mode, iv, Cipher.ENCRYPT_MODE);
    }


    /**
     * SM4 解密
     *
     * @param input   密文数据  当在nopadding模式下必须为16位
     * @param key     密钥
     * @param sm4Mode 加密模式和padding模式
     * @param iv      初始向量(ECB模式下传NULL)
     * @return
     * @throws Exception
     */
    public static byte[] decrypt(byte[] input, byte[] key, String sm4Mode, byte[] iv) throws Exception {
        return sm4(input, key, sm4Mode, iv, Cipher.DECRYPT_MODE);
    }


    private static byte[] fillBytes(byte[] inputBytes) {
        byte[] tempBytes = new byte[16];
        //补byte位为16
        for (int i = 0; i < 16; i++) {
            if (i == inputBytes.length) {
                break;
            }
            tempBytes[i] = inputBytes[i];
        }
        return tempBytes;
    }

    private static byte[] sm4(byte[] input, byte[] key, String sm4Mode, byte[] iv, int mode) throws Exception {
        String transformation = normalizeMode(sm4Mode);
        AlgorithmParameterSpec parameterSpec = null;
        if (iv != null) {
            if (isGcmMode(transformation)) {
                parameterSpec = new GCMParameterSpec(128, iv);
            } else {
                parameterSpec = new IvParameterSpec(iv);
            }
        }
        byte[] inputBytes;
        if (transformation.contains("NoPadding") && !isGcmMode(transformation)) {
            inputBytes = fillBytes(input);
        } else {
            inputBytes = input;
        }


        SecretKeySpec sm4Key = new SecretKeySpec(key, "SM4");
        Cipher cipher = Cipher.getInstance(transformation, BouncyCastleProvider.PROVIDER_NAME);
        if (parameterSpec == null) {
            cipher.init(mode, sm4Key);
        } else {
            cipher.init(mode, sm4Key, parameterSpec);
        }
        return cipher.doFinal(inputBytes);
    }

    private static boolean isGcmMode(String sm4Mode) {
        return sm4Mode != null && sm4Mode.toUpperCase().contains("/GCM/");
    }

    private static String normalizeMode(String sm4Mode) {
        if (sm4Mode == null || sm4Mode.isEmpty()) {
            return "SM4/GCM/NoPadding";
        }
        String mode = sm4Mode.trim();
        if ("GCM".equalsIgnoreCase(mode)) {
            return "SM4/GCM/NoPadding";
        }
        if ("CBC".equalsIgnoreCase(mode)) {
            return "SM4/CBC/PKCS5Padding";
        }
        if ("ECB".equalsIgnoreCase(mode)) {
            return "SM4/ECB/PKCS5Padding";
        }
        return mode;
    }

    public static byte[] resolveSm4Iv(String sm4Iv) {
        if (sm4Iv == null || sm4Iv.isEmpty()) {
            return null;
        }
        byte[] utf8 = sm4Iv.getBytes(StandardCharsets.UTF_8);
        if (utf8.length == 12 || utf8.length == 16) {
            return utf8;
        }
        byte[] decoded = Base64.decode(sm4Iv);
        if (decoded.length == 12 || decoded.length == 16) {
            return decoded;
        }
        throw new IllegalArgumentException("SM4 IV 长度必须是 12 或 16 字节（UTF-8 或 Base64 解码后）");
    }


    /**
     * @return Base64 encode byte
     * @description:
     * @author wangxiaoli
     * @date: 2021/5/12 12:55
     */
    public static String generateKey() throws Exception {
        KeyGenerator kg = KeyGenerator.getInstance("SM4", BouncyCastleProvider.PROVIDER_NAME);
        kg.init(128, new SecureRandom());
        return new String(Base64.encode(kg.generateKey().getEncoded()));
    }

    private static final String CHAR_POOL = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    /**
     * 生成SM4 iv
     *
     * @param length
     * @return
     */
    public static String generateIv(int length) {
        if (length != 12 && length != 16) {
            length = 16;
        }
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(16);
        for (int i = 0; i < length; i++) {
            sb.append(CHAR_POOL.charAt(random.nextInt(CHAR_POOL.length())));
        }
        return sb.toString();
    }
}
