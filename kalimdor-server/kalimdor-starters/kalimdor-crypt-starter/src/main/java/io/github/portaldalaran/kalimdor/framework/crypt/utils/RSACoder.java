package io.github.portaldalaran.kalimdor.framework.crypt.utils;

import org.bouncycastle.util.encoders.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.io.*;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * RAS工具类
 *
 * @author aohee@163.com
 */
public class RSACoder {
    /**
     * 算法名称
     */
    private static final String RSA = "RSA";

    /**
     * 加密后的字节分隔长度
     */
    private static final int ENCRYPT_SEP_LENGTH = 256;

    /**
     * 明文字节分隔长度
     */
    private static final int PLAIN_SEP_LENGTH = 100;

    private static byte[] encrypt(byte[] text, PublicKey publicKey) throws NoSuchPaddingException, NoSuchAlgorithmException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException {
        Cipher cipher = Cipher.getInstance(RSA);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        return cipher.doFinal(text);
    }

    public static String encryptByPublicKey(String text, PublicKey uk) throws IOException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
        // 用这个的原因是为了支持汉字、汉字和英文混排,解密方法中同理
        text = URLEncoder.encode(text, StandardCharsets.UTF_8);
        byte[] plainByte = text.getBytes();
        return encryptByPublicKey(plainByte, uk);
    }

    public static String encryptByPublicKey(byte[] plainByte, PublicKey uk) throws IOException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
        StringBuilder sbf = new StringBuilder(200);
        ByteArrayInputStream bays = new ByteArrayInputStream(plainByte);
        byte[] readByte = new byte[PLAIN_SEP_LENGTH];
        int n;
        // 这个位置很恶心人的写了一堆，是为了支持超过117字节，每次加密100字节。
        while ((n = bays.read(readByte)) > 0) {
            if (n >= PLAIN_SEP_LENGTH) {
                sbf.append(byte2hex(encrypt(readByte, uk)));
            } else {
                byte[] tt = new byte[n];
                System.arraycopy(readByte, 0, tt, 0, n);
                sbf.append(byte2hex(encrypt(tt, uk)));
            }
        }

        return sbf.toString();
    }

    /**
     * 用公钥加密
     *
     * @param plainByte
     * @param enCodePublicKey
     * @return
     * @throws Exception
     */
    public static String encryptByPublicKey(byte[] plainByte, String enCodePublicKey) throws Exception {
        byte[] keyBytes = Base64.decode(enCodePublicKey);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(RSA);
        PublicKey publicKey = keyFactory.generatePublic(keySpec);
        return encryptByPublicKey(plainByte, publicKey);
    }

    /**
     * 用公钥加密
     *
     * @param text
     * @param enCodePublicKey
     * @return
     * @throws Exception
     */
    public static String encryptByPublicKey(String text, String enCodePublicKey) throws Exception {
        text = URLEncoder.encode(text, StandardCharsets.UTF_8);
        byte[] plainByte = text.getBytes();
        return encryptByPublicKey(plainByte, enCodePublicKey);
    }

    /**
     * 解密用私钥解密
     *
     * @param data
     * @param publicKey
     * @return
     */
    public static String decryptByPublicKey(String data, PublicKey publicKey) throws IOException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
        StringBuilder sb = new StringBuilder(100);
        ByteArrayInputStream bais = new ByteArrayInputStream(data.getBytes());
        // 此处之所以是 256，而不是128的原因是因为有一个16进行的转换，所以由128变为了256
        byte[] readByte = new byte[256];
        int n = 0;
        while ((n = bais.read(readByte)) > 0) {
            if (n >= ENCRYPT_SEP_LENGTH) {
                sb.append(new String(decrypt(hex2byte(readByte), publicKey)));
            }
        }
        return URLDecoder.decode(sb.toString(), StandardCharsets.UTF_8);
    }

    public static String decryptByPrivateKey(String data, PrivateKey rk) throws Exception {
        String rrr = "";
        StringBuilder sb = new StringBuilder(100);

        ByteArrayInputStream bais = new ByteArrayInputStream(data.getBytes());

        // 此处之所以是 256，而不是128的原因是因为有一个16进行的转换，所以由128变为了256

        byte[] readByte = new byte[256];
        int n = 0;
        while ((n = bais.read(readByte)) > 0) {
            if (n >= ENCRYPT_SEP_LENGTH) {
                sb.append(new String(decrypt(hex2byte(readByte), rk)));
            }
        }
        rrr = URLDecoder.decode(sb.toString(), StandardCharsets.UTF_8);

        return rrr;
    }

    public static String decryptByPrivateKey(String data, String privateKey) throws Exception {
        String rrr = "";
        StringBuilder sb = new StringBuilder(100);

        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(Base64.decode(privateKey));
        KeyFactory keyFactory = KeyFactory.getInstance(RSA);
        PrivateKey rk = keyFactory.generatePrivate(pkcs8KeySpec);
        ByteArrayInputStream bais = new ByteArrayInputStream(data.getBytes());

        // 此处之所以是 256，而不是128的原因是因为有一个16进行的转换，所以由128变为了256

        byte[] readByte = new byte[256];
        int n = 0;
        while ((n = bais.read(readByte)) > 0) {
            if (n >= ENCRYPT_SEP_LENGTH) {
                sb.append(new String(decrypt(hex2byte(readByte), rk)));
            }
        }
        rrr = URLDecoder.decode(sb.toString(), StandardCharsets.UTF_8);

        return rrr;
    }

    private static byte[] decrypt(byte[] src, PrivateKey rk) throws NoSuchPaddingException, NoSuchAlgorithmException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException {
        Cipher cipher = Cipher.getInstance(RSA);
        cipher.init(Cipher.DECRYPT_MODE, rk);
        return cipher.doFinal(src);
    }

    private static byte[] decrypt(byte[] src, PublicKey rk) throws NoSuchPaddingException, NoSuchAlgorithmException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException {
        Cipher cipher = Cipher.getInstance(RSA);
        cipher.init(Cipher.DECRYPT_MODE, rk);
        return cipher.doFinal(src);
    }

    public static String byte2hex(byte[] b) {
        StringBuilder hs = new StringBuilder();
        String stmp = "";
        for (byte value : b) {
            stmp = Integer.toHexString(value & 0xFF);
            if (stmp.length() == 1) {
                hs.append("0").append(stmp);
            } else {
                hs.append(stmp);
            }
        }
        return hs.toString().toUpperCase();
    }

    public static byte[] hex2byte(byte[] b) {
        if ((b.length % 2) != 0) {
            throw new IllegalArgumentException("长度不是偶数");
        }

        byte[] b2 = new byte[b.length / 2];

        for (int n = 0; n < b.length; n += 2) {
            String item = new String(b, n, 2);
            b2[n / 2] = (byte) Integer.parseInt(item, 16);
        }
        return b2;
    }

    public static PrivateKey getPrivateKeyByPath(String keyPath) throws IOException, ClassNotFoundException {
        FileInputStream f = new FileInputStream(keyPath);
        ObjectInputStream b = new ObjectInputStream(f);
        RSAPrivateKey prk = (RSAPrivateKey) b.readObject();
        b.close();
        f.close();
        return prk;

    }


    public static PrivateKey getPrivateKey(String privateKeyStr) throws NoSuchAlgorithmException, InvalidKeySpecException {
        byte[] keyBytes = Base64.decode(privateKeyStr);
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(RSA);
        return keyFactory.generatePrivate(pkcs8KeySpec);
    }

    public static PublicKey getPublicKey(String publicKeyStr) throws InvalidKeySpecException, NoSuchAlgorithmException {

        byte[] keyBytes = Base64.decode(publicKeyStr);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(RSA);
        return keyFactory.generatePublic(keySpec);

    }

    /**
     * 初始化KEY通过屏幕打印，可以传入私钥生成文件路径
     */
    public static void generateKey(String privilegePath) throws IOException, NoSuchAlgorithmException {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance(RSA);
        kpg.initialize(1024);
        KeyPair kp = kpg.genKeyPair();
        PublicKey pbkey = kp.getPublic();
        PrivateKey prkey = kp.getPrivate();
        if (privilegePath != null && !privilegePath.trim().isEmpty()) {
            FileOutputStream f2 = new FileOutputStream(privilegePath);
            ObjectOutputStream b2 = new ObjectOutputStream(f2);
            b2.writeObject(prkey);
            b2.close();
            f2.close();

        }
        System.err.println("私:" + new String(Base64.encode(prkey.getEncoded())));
        System.err.println("公:" + new String(Base64.encode(pbkey.getEncoded())));
    }

    /**
     * 用私钥对信息生成数字签名
     *
     * @param data       加密数据
     * @param privateKey 私钥
     * @return
     * @throws Exception
     */
    public static String sign(byte[] data, String privateKey) throws Exception {
        // 解密由base64编码的私钥
        byte[] keyBytes = Base64.decode(privateKey);

        // 构造PKCS8EncodedKeySpec对象
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(keyBytes);
        // KEY_ALGORITHM 指定的加密算法
        KeyFactory keyFactory = KeyFactory.getInstance(RSA);
        // 取私钥匙对象
        PrivateKey priKey = keyFactory.generatePrivate(pkcs8KeySpec);

        // 用私钥对信息生成数字签名
        Signature signature = Signature.getInstance(RSA);
        signature.initSign(priKey);
        signature.update(data);

        return new String(Base64.encode(signature.sign()));
    }

    /** */
    /**
     * 校验数字签名
     *
     * @param data      加密数据
     * @param publicKey 公钥
     * @param sign      数字签名
     * @return 校验成功返回true 失败返回false
     * @throws Exception
     */
    public static boolean verify(byte[] data, String publicKey, String sign) throws Exception {
        // 解密由base64编码的公钥
        byte[] keyBytes = Base64.decode(publicKey);

        // 构造X509EncodedKeySpec对象
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);

        // KEY_ALGORITHM 指定的加密算法
        KeyFactory keyFactory = KeyFactory.getInstance(RSA);

        // 取公钥匙对象
        PublicKey pubKey = keyFactory.generatePublic(keySpec);

        Signature signature = Signature.getInstance(RSA);
        signature.initVerify(pubKey);
        signature.update(data);

        // 验证签名是否正常
        return signature.verify(Base64.decode(sign));
    }


}
