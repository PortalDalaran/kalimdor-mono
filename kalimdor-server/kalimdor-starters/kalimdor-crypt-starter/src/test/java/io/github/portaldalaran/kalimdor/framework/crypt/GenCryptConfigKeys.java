package io.github.portaldalaran.kalimdor.framework.crypt;

import io.github.portaldalaran.kalimdor.framework.crypt.sm.SM2;
import io.github.portaldalaran.kalimdor.framework.crypt.sm.SM2KeyPair;
import io.github.portaldalaran.kalimdor.framework.crypt.sm.SM4Coder;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.RSACoder;
import org.bouncycastle.util.encoders.Base64;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;

/**
 * 生成 application-*.yaml 中 kalimdor.api-encrypt / kalimdor.crypt 所需密钥。
 *
 * <pre>
 * mvn -pl kalimdor-starters/kalimdor-crypt-starter -q test-compile
 * java -cp "...见脚本..." io.github.portaldalaran.kalimdor.framework.crypt.GenCryptConfigKeys
 * </pre>
 *
 * @author aohee@163.com
 */
public final class GenCryptConfigKeys {

    public static void main(String[] args) throws Exception {
        String requestKey = randomDigits(32);
        String responseKey = randomDigits(32);

        String sm4Key = SM4Coder.generateKey();
        String apiSm4Iv = SM4Coder.generateIv(16);
        // crypt 段历史配置使用 Base64 IV（解码后 16 字节）
        String cryptSm4Iv = Base64.toBase64String(SM4Coder.generateIv(16).getBytes());

        SM2KeyPair sm2 = SM2.Instance().generateKeyPair();
        String sm2X = Base64.toBase64String(sm2.getPublicKeyX());
        String sm2Y = Base64.toBase64String(sm2.getPublicKeyY());
        String sm2Private = Base64.toBase64String(sm2.getPrivateKey());

        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(1024);
        KeyPair rsa = kpg.genKeyPair();
        String rsaPublic = new String(Base64.encode(rsa.getPublic().getEncoded()));
        String rsaPrivate = new String(Base64.encode(rsa.getPrivate().getEncoded()));

        // 触达 RSACoder，保证与线上工具类同源
        RSACoder.class.getName();

        System.out.println("request-key: " + requestKey);
        System.out.println("response-key: " + responseKey);
        System.out.println("sm4-key: " + sm4Key);
        System.out.println("api-sm4-iv: " + apiSm4Iv);
        System.out.println("crypt-sm4-iv: " + cryptSm4Iv);
        System.out.println("sm2-public-key-x: " + sm2X);
        System.out.println("sm2-public-key-y: " + sm2Y);
        System.out.println("sm2-private-key: " + sm2Private);
        System.out.println("rsa-public-key: " + rsaPublic);
        System.out.println("rsa-private-key: " + rsaPrivate);
    }

    private static String randomDigits(int length) {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private GenCryptConfigKeys() {
    }
}
