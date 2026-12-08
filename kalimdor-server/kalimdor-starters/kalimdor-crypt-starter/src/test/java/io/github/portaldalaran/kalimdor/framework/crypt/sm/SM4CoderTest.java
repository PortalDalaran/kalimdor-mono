package io.github.portaldalaran.kalimdor.framework.crypt.sm;

import org.bouncycastle.util.encoders.Base64;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static io.github.portaldalaran.kalimdor.framework.crypt.sm.SM4Coder.generateIv;
import static io.github.portaldalaran.kalimdor.framework.crypt.sm.SM4Coder.resolveSm4Iv;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * {@link SM4Coder} 往返、IV 与错误密钥。
 *
 * @author aohee@163.com
 */
class SM4CoderTest {

    private static final String KEY_BASE64 = "pUQo0ehpjyKithyyXXDFhA==";
    private static final String MODE_CBC_PKCS7 = "SM4/CBC/PKCS7Padding";

    @Test
    void encryptDecrypt_shouldRoundTrip_whenCbcPkcs7() throws Exception {
        String text = "{\"json\":1,\"msg\":\"hello sm4\"}";
        byte[] key = Base64.decode(KEY_BASE64);
        byte[] iv = resolveSm4Iv(generateIv(16));

        byte[] encrypted = SM4Coder.encrypt(text.getBytes(StandardCharsets.UTF_8), key, MODE_CBC_PKCS7, iv);
        String decrypted = new String(
                SM4Coder.decrypt(Base64.decode(Base64.toBase64String(encrypted)), key, MODE_CBC_PKCS7, iv),
                StandardCharsets.UTF_8);

        assertThat(decrypted).isEqualTo(text);
        assertThat(encrypted).isNotEqualTo(text.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void encryptDecrypt_shouldRoundTrip_whenChineseText() throws Exception {
        String text = "Kalimdor 脚手架示例";
        byte[] key = Base64.decode(KEY_BASE64);
        byte[] iv = resolveSm4Iv(generateIv(16));

        byte[] encrypted = SM4Coder.encrypt(text.getBytes(StandardCharsets.UTF_8), key, MODE_CBC_PKCS7, iv);
        String decrypted = new String(SM4Coder.decrypt(encrypted, key, MODE_CBC_PKCS7, iv),
                StandardCharsets.UTF_8);

        assertThat(decrypted).isEqualTo(text);
    }

    @Test
    void encryptDecrypt_shouldRoundTrip_whenModeAliasUsed() throws Exception {
        String text = "mode alias";
        byte[] key = Base64.decode(KEY_BASE64);
        byte[] iv = resolveSm4Iv(generateIv(16));

        byte[] encrypted = SM4Coder.encrypt(text.getBytes(StandardCharsets.UTF_8), key, "CBC", iv);
        String decrypted = new String(SM4Coder.decrypt(encrypted, key, "CBC", iv),
                StandardCharsets.UTF_8);

        assertThat(decrypted).isEqualTo(text);
    }

    @Test
    void decrypt_shouldFail_whenKeyIsWrong() throws Exception {
        String text = "secret payload";
        byte[] key = Base64.decode(KEY_BASE64);
        byte[] wrongKey = Base64.decode("AAAAAAAAAAAAAAAAAAAAAA==");
        byte[] iv = resolveSm4Iv(generateIv(16));

        byte[] encrypted = SM4Coder.encrypt(text.getBytes(StandardCharsets.UTF_8), key, MODE_CBC_PKCS7, iv);

        assertThatThrownBy(() -> SM4Coder.decrypt(encrypted, wrongKey, MODE_CBC_PKCS7, iv))
                .isInstanceOf(Exception.class);
    }

    @Test
    void generateIv_shouldReturnRequestedLengthOrFallbackTo16() {
        assertThat(generateIv(12)).hasSize(12);
        assertThat(generateIv(16)).hasSize(16);
        assertThat(generateIv(8)).hasSize(16);
        assertThat(generateIv(0)).hasSize(16);
    }

    @Test
    void generateKey_shouldReturnBase64Of16Bytes() throws Exception {
        byte[] key = Base64.decode(SM4Coder.generateKey());
        assertThat(key).hasSize(16);
    }

    @Test
    void resolveSm4Iv_shouldReturnNull_whenNullOrEmpty() {
        assertThat(resolveSm4Iv(null)).isNull();
        assertThat(resolveSm4Iv("")).isNull();
    }

    @Test
    void resolveSm4Iv_shouldAcceptUtf8IvOf12Or16Bytes() {
        assertThat(resolveSm4Iv("123456789012")).hasSize(12);
        assertThat(resolveSm4Iv("1234567890123456")).hasSize(16);
    }

    @Test
    void resolveSm4Iv_shouldAcceptBase64EncodedIv() {
        String base64Iv = Base64.toBase64String("1234567890123456".getBytes(StandardCharsets.UTF_8));
        assertThat(resolveSm4Iv(base64Iv)).hasSize(16);
    }

    @Test
    void resolveSm4Iv_shouldThrow_whenLengthIsInvalid() {
        // 非法输入都是 RuntimeException，具体类型取决于先走到 UTF-8 长度校验还是 Base64 解码。
        assertThatThrownBy(() -> resolveSm4Iv("short"))
                .isInstanceOf(RuntimeException.class);
    }
}
