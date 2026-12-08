package io.github.portaldalaran.kalimdor.framework.crypt.sm;

import org.bouncycastle.util.encoders.Base64;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link SM2Coder} 密钥对、加解密往返与签名验签。使用运行时生成的密钥，不写死密钥串。
 *
 * @author aohee@163.com
 */
class SM2CoderTest {

    @Test
    void generateKeyPair_shouldProduceBase64EncodableKeys() {
        SM2KeyPair keyPair = SM2.Instance().generateKeyPair();

        assertThat(keyPair.getPublicKeyX()).isNotEmpty();
        assertThat(keyPair.getPublicKeyY()).isNotEmpty();
        assertThat(keyPair.getPrivateKey()).isNotEmpty();
        assertThat(Base64.toBase64String(keyPair.getPrivateKey())).isNotBlank();
    }

    @Test
    void encryptDecrypt_shouldRoundTrip_whenGeneratedKeyPair() throws Exception {
        SM2KeyPair keyPair = SM2.Instance().generateKeyPair();
        String publicKeyX = Base64.toBase64String(keyPair.getPublicKeyX());
        String publicKeyY = Base64.toBase64String(keyPair.getPublicKeyY());
        String privateKey = Base64.toBase64String(keyPair.getPrivateKey());
        String text = "{\"json\":1,\"msg\":\"hello sm2\"}";

        String encrypted = SM2Coder.encrypt(text, publicKeyX, publicKeyY);
        String decrypted = SM2Coder.decrypt(encrypted, privateKey);

        assertThat(encrypted).isNotEqualTo(text);
        assertThat(decrypted).isEqualTo(text);
    }

    @Test
    void encryptDecrypt_shouldRoundTrip_whenChineseText() throws Exception {
        SM2KeyPair keyPair = SM2.Instance().generateKeyPair();
        String publicKeyX = Base64.toBase64String(keyPair.getPublicKeyX());
        String publicKeyY = Base64.toBase64String(keyPair.getPublicKeyY());
        String privateKey = Base64.toBase64String(keyPair.getPrivateKey());
        String text = "Kalimdor 脚手架示例";

        String decrypted = SM2Coder.decrypt(SM2Coder.encrypt(text, publicKeyX, publicKeyY), privateKey);

        assertThat(decrypted).isEqualTo(text);
    }

    @Test
    void signVerify_shouldSucceed_whenSameKeyPair() throws Exception {
        SM2KeyPair keyPair = SM2.Instance().generateKeyPair();
        String publicKeyX = Base64.toBase64String(keyPair.getPublicKeyX());
        String publicKeyY = Base64.toBase64String(keyPair.getPublicKeyY());
        String privateKey = Base64.toBase64String(keyPair.getPrivateKey());
        byte[] data = "toBeSigned".getBytes(StandardCharsets.UTF_8);

        String signature = SM2Coder.sign(data, privateKey, null);

        assertThat(signature).isNotBlank();
        assertThat(SM2Coder.verifySign(data, signature, publicKeyX, publicKeyY, null)).isTrue();
    }

    @Test
    void signVerify_shouldFail_whenDataIsTampered() throws Exception {
        SM2KeyPair keyPair = SM2.Instance().generateKeyPair();
        String publicKeyX = Base64.toBase64String(keyPair.getPublicKeyX());
        String publicKeyY = Base64.toBase64String(keyPair.getPublicKeyY());
        String privateKey = Base64.toBase64String(keyPair.getPrivateKey());

        String signature = SM2Coder.sign("origin".getBytes(StandardCharsets.UTF_8), privateKey, null);

        assertThat(SM2Coder.verifySign("tampered".getBytes(StandardCharsets.UTF_8),
                signature, publicKeyX, publicKeyY, null)).isFalse();
    }
}
