package io.github.portaldalaran.kalimdor.framework.web.encrypt.config;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

/**
 * HTTP API 加解密配置
 *
 * @author 芋道源码
 */
@ConfigurationProperties(prefix = "kalimdor.api-encrypt")
@Validated
@Data
public class ApiEncryptProperties {

    /**
     * 是否开启
     */
    @NotNull(message = "是否开启不能为空")
    private Boolean enable;

    /**
     * 请求头（响应头）名称
     * 1. 如果该请求头非空，则表示请求参数已被「前端」加密，「后端」需要解密
     * 2. 如果该响应头非空，则表示响应结果已被「后端」加密，「前端」需要解密
     */
    @NotEmpty(message = "请求头（响应头）名称不能为空")
    private String header = "X-Api-Encrypt";

    /**
     * 对称加密算法，用于请求/响应的加解密
     * 【对称加密】：AES SM4
     * 【非对称加密】: RSA SM2
     */
    @NotEmpty(message = "对称加密算法不能为空")
    private String algorithm;

    /**
     * 统一例外 URL 列表
     */
    private List<String> excludeUrls = new ArrayList<>();

    /**
     * 统一例外 Content-Type 列表
     */
    private List<String> excludeContentTypes = new ArrayList<>();

    /**
     * 请求的解密密钥
     * <p>
     * 注意：
     * 1. 如果是【对称加密】时，它「后端」对应的是“密钥”。对应的，「前端」也对应的也是“密钥”。
     * 2. 如果是【非对称加密】时，它「后端」对应的是“私钥”。对应的，「前端」对应的是“公钥”。（重要！！！）
     */
    private String requestKey;

    /**
     * 响应的加密密钥
     * <p>
     * 注意：
     * 1. 如果是【对称加密】时，它「后端」对应的是“密钥”。对应的，「前端」也对应的也是“密钥”。
     * 2. 如果是【非对称加密】时，它「后端」对应的是“公钥”。对应的，「前端」对应的是“私钥”。（重要！！！）
     */
    private String responseKey;

    /**
     * SM4 密钥
     */
    private String sm4Key;

    /**
     * SM4 向量
     */
    private String sm4Iv;

    /**
     * SM4 模式
     */
    private String sm4Mode;

    /**
     * SM2 公钥 X
     */
    private String sm2PublicKeyX;

    /**
     * SM2 公钥 Y
     */
    private String sm2PublicKeyY;

    /**
     * SM2 私钥
     */
    private String sm2PrivateKey;
}
