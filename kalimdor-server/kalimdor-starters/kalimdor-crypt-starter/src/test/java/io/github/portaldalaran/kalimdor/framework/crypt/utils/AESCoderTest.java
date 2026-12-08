package io.github.portaldalaran.kalimdor.framework.crypt.utils;

import org.bouncycastle.util.encoders.Base64;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * {@link AESCoder} 字节数组与字符串两种重载的加解密往返。
 *
 * @author aohee@163.com
 */
class AESCoderTest {

    private static final String KEY = "96103715984234343991809655248883";

    @Test
    void encryptDecrypt_shouldRoundTrip_whenByteOverload() throws Exception {
        String text = "{\"code\":0,\"data\":{\"list\":[{\"id\":1,\"name\":\"sample\"}],\"total\":1},\"msg\":\"\"}";
        byte[] password = KEY.getBytes(StandardCharsets.UTF_8);

        byte[] encrypted = AESCoder.encrypt(text.getBytes(StandardCharsets.UTF_8), password);
        String decrypted = AESCoder.decrypt(Base64.decode(Base64.toBase64String(encrypted)), password);

        assertThat(encrypted).isNotEqualTo(text.getBytes(StandardCharsets.UTF_8));
        assertThat(decrypted).isEqualTo(text);
    }

    @Test
    void encryptDecrypt_shouldRoundTrip_whenChineseText() throws Exception {
        String text = "Kalimdor 脚手架示例";
        byte[] password = KEY.getBytes(StandardCharsets.UTF_8);

        byte[] encrypted = AESCoder.encrypt(text.getBytes(StandardCharsets.UTF_8), password);
        String decrypted = AESCoder.decrypt(encrypted, password);

        assertThat(decrypted).isEqualTo(text);
    }

    @Test
    void encryptDecrypt_shouldRoundTrip_whenStringOverload() throws Exception {
        String text = "string overload payload";
        String base64Key = Base64.toBase64String(KEY.getBytes(StandardCharsets.UTF_8));

        String encrypted = AESCoder.encrypt(text, base64Key);
        String decrypted = AESCoder.decrypt(encrypted, base64Key);

        assertThat(encrypted).isNotEqualTo(text);
        assertThat(decrypted).isEqualTo(text);
    }

    @Test
    void decrypt_shouldFail_whenCipherTextIsCorrupted() {
        byte[] password = KEY.getBytes(StandardCharsets.UTF_8);
        byte[] corrupted = "not-a-valid-cipher-block".getBytes(StandardCharsets.UTF_8);

        assertThatThrownBy(() -> AESCoder.decrypt(corrupted, password))
                .isInstanceOf(Exception.class);
    }

    @Test
    void hex2Util_shouldRoundTripBytes() {
        byte[] source = {0x00, 0x0F, (byte) 0xAB, (byte) 0xFF, 0x10};
        String hex = Hex2Util.parseByte2HexStr(source);

        assertThat(hex).isNotBlank();
        assertThat(Hex2Util.parseHexStr2Byte(hex)).containsExactly(source);
    }

    @Test
    void md5_shouldProduceKnownDigest() {
        assertThat(MD5Utils.MD5Lower("123456")).isEqualTo("e10adc3949ba59abbe56e057f20f883e");
        assertThat(MD5Utils.MD5Upper("123456")).isEqualTo("E10ADC3949BA59ABBE56E057F20F883E");
        assertThat(MD5Utils.MD5Lower("123456", "salt")).isNotEqualTo(MD5Utils.MD5Lower("123456"));
    }
}
