package io.github.portaldalaran.kalimdor.auth.captcha.core;

import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaCacheService;
import com.anji.captcha.service.impl.CaptchaServiceFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link PictureWordCaptchaServiceImpl} 窄测——通过内存缓存替代 Redis，验证出图、校验与二次校验分支。
 */
class PictureWordCaptchaServiceImplTest {

    private static final String SECOND_KEY_PREFIX = "RUNNING:CAPTCHA:second-";
    private static final Map<String, String> STORE = new ConcurrentHashMap<>();
    private static PictureWordCaptchaServiceImpl service;

    @BeforeAll
    static void init() {
        CaptchaServiceFactory.cacheService.put("test", new InMemoryCache());
        service = new PictureWordCaptchaServiceImpl();
        Properties properties = new Properties();
        properties.setProperty("captcha.cacheType", "test");
        properties.setProperty("captcha.aes.status", "false");
        service.init(properties);
    }

    private static class InMemoryCache implements CaptchaCacheService {

        @Override
        public String type() {
            return "test";
        }

        @Override
        public void set(String key, String value, long expiresInSeconds) {
            STORE.put(key, value);
        }

        @Override
        public boolean exists(String key) {
            return STORE.containsKey(key);
        }

        @Override
        public void delete(String key) {
            STORE.remove(key);
        }

        @Override
        public String get(String key) {
            return STORE.get(key);
        }

        @Override
        public Long increment(String key, long val) {
            return new AtomicLong(0).addAndGet(val);
        }
    }

    /**
     * 生成一张验证码，返回 [token, 缓存 key, 正确文本]
     */
    private String[] issue() {
        ResponseModel response = service.get(new CaptchaVO());
        assertThat(response.isSuccess()).isTrue();
        CaptchaVO data = (CaptchaVO) response.getRepData();
        String key = STORE.keySet().stream()
                .filter(k -> k.endsWith(data.getToken()))
                .findFirst().orElseThrow();
        String text = STORE.get(key).split(",")[0];
        return new String[]{data.getToken(), key, text};
    }

    @Test
    @DisplayName("generateRandomText：长度正确且只包含约定字符")
    void generateRandomText() {
        String text = PictureWordCaptchaServiceImpl.generateRandomText(4);

        assertThat(text).hasSize(4).matches("[ABCDEFGHJKLMNPQRSTUVWXYZ23456789]+");
    }

    @Test
    @DisplayName("captchaType 固定为 pictureWord")
    void captchaType() {
        assertThat(service.captchaType()).isEqualTo("pictureWord");
    }

    @Test
    @DisplayName("get：返回 base64 图片与 token，并把文本写入缓存")
    void get() {
        String[] issued = issue();
        CaptchaVO data = (CaptchaVO) service.get(new CaptchaVO()).getRepData();

        assertThat(issued[0]).isNotBlank();
        assertThat(data.getOriginalImageBase64()).isNotBlank();
        assertThat(data.getToken()).isNotBlank();
        assertThat(STORE.values()).anyMatch(value -> value.matches("[A-Z0-9]{4},.*"));
    }

    @Test
    @DisplayName("check：token 不存在 → API_CAPTCHA_INVALID")
    void checkTokenMissing() {
        CaptchaVO captchaVO = new CaptchaVO();
        captchaVO.setToken("not-exists");
        captchaVO.setPointJson("ABCD");

        ResponseModel response = service.check(captchaVO);

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getRepMsg()).isNotBlank();
    }

    @Test
    @DisplayName("check：输入错误 → API_CAPTCHA_COORDINATE_ERROR，且缓存被消费")
    void checkWrongCode() {
        String[] issued = issue();
        STORE.put(issued[1], "ZZZZ,1234567890123456");
        CaptchaVO captchaVO = new CaptchaVO();
        captchaVO.setToken(issued[0]);
        captchaVO.setPointJson("AAAA");

        ResponseModel response = service.check(captchaVO);

        assertThat(response.isSuccess()).isFalse();
        assertThat(STORE).doesNotContainKey(issued[1]);
    }

    @Test
    @DisplayName("check 成功 → 写入二次校验缓存；verification 消费后成功")
    void checkThenVerificationSuccess() {
        String[] issued = issue();
        STORE.put(issued[1], issued[2] + ",1234567890123456");
        CaptchaVO captchaVO = new CaptchaVO();
        captchaVO.setToken(issued[0]);
        captchaVO.setPointJson(issued[2]);

        ResponseModel checked = service.check(captchaVO);
        assertThat(checked.isSuccess()).isTrue();
        assertThat(captchaVO.getResult()).isTrue();

        String secondKey = STORE.keySet().stream()
                .filter(k -> k.startsWith(SECOND_KEY_PREFIX))
                .findFirst().orElseThrow();
        String verificationCode = secondKey.substring(SECOND_KEY_PREFIX.length());

        CaptchaVO verifyVO = new CaptchaVO();
        verifyVO.setCaptchaVerification(verificationCode);
        assertThat(service.verification(verifyVO).isSuccess()).isTrue();
        assertThat(STORE).doesNotContainKey(secondKey);

        // 二次校验只能使用一次
        assertThat(service.verification(verifyVO).isSuccess()).isFalse();
    }

    @Test
    @DisplayName("verification：captchaVerification 为空 → 失败")
    void verificationBlank() {
        assertThat(service.verification(new CaptchaVO()).isSuccess()).isFalse();
    }
}
