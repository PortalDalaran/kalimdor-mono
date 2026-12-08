package io.github.portaldalaran.kalimdor.framework.crypt.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 加密包配置参数
 *
 * @author aohee@163.com
 */
@Data
@ConfigurationProperties(prefix = "kalimdor.crypt")
public class CryptProperties {
    private String rsaPublicKey = "RFatRjJa5UwaUFMd7pmVjp6jj0aBj75VspeVop55hZcH/GYetA5ykiXPzPI8bL1PsmZMZcqbeIA7gDQaJaU39pJIZoBzIFOlsURFFShLpIhoD8/gSYBXH4i+JcTqE2UEtP8OJLZG1iAXA+0vqjL0n/JbUvNlz1W1vJNvYuTJphST2z6xLkDmKy/R7WoqDK/0LJvAi5Et9dWKFqLQ2pF7jpjV";
    private String rsaPrivateKey = "RFF5QnFVj7jBVoIwTIsa8nJVjpmyjjU5jcmnooZQjomjjgaVjFeRcGh8XgPEEF23ax1xclW+rCcFpXLcGCEwpEuszJMpGFCD7UpcjdxphXuZFnosvui5Uu5dd+sOgW2hA3KUYyti2Ni+1d1UnXctm+6/KhPf54h7/U8NgDAxtYt9pbPgv3k5uvyq2kYiaJlLqEnAYVCdb/s4lg/mNi+btMLTCiz2joRVjjm5oHVi+RSl97Tma62cZYQ7ZsdRgpM1IYl69BH9m6bDbAcUoTGi+ZDlG9T0GEGZcG4rW18fWOx56sliwltmeA1mocK59VmP2Sr8+6ah12Ui3vXhfvnBKcx7oHTspTlxFrjlN4gABG2z58jZS2MoQnk7izihjkxNGuVOUvvEuvBl8bh6QpZVjBXz97yUQ9xHSJewMxbIK77x4Xgr9a8FVPPZbHaLgLzii1MCo1t1jWNndzPw5bqEkmzTFMPCGdC5GMXcu0RLfIf5pp5G9KPeT9/gbJdYP0hmA1SypBYqI418n+3821Hu1WWoEHOHTFy1dM36QRN1zlLLSpc/+bydDnTHEENdM738zRx7jImjbqvYZdrO94BVfrzv31nX5fH2cx1nErA9Tp2tar3PWafQ4KqmRx3oTZG9SvIuXTOqmw9s9h1qPM++hicJF3yGbnZjRFg4jqlMronGK8k0uDLDRsFAGuZFNvmQIamDCcNYph1gOgHKkudQUvtiF4dUwfG9IugxB+kIU0bOvUap7FYxBnZVjZDI0T1t3gYUm9MEat3LFnArMTueyHffzme+uyC2yDwX9D7xSVxOoyKoqnerT4f/1rHbJuvB1h7GNsoYLJanKQF=";
    private String aesKey = "F6jhZ56zB7Rrp2BIGqQ4";
    private String desKey = "FC+Es5gIZloOR4ZV6WkXQdR=";
    private String sm2PublicKeyX = "1dGrvG8waQydgT8R5H5Ke7y/a5UfcPs2G96MY2ZZZ6m=";
    private String sm2PublicKeyY = "wvCk90qY13f0cLgjtJKCwyCjbLpFYUOxQqMeByfsUVE=";
    private String sm2PrivateKey = "jFF/sxac+mHBeZi8m5B7kV3mZb6//lf/LbMJcvGK9SK4";
    private String shaType = "sha-256";
    private String sm4Key = "021I37jRkUlen5xEtLW5Fj==";
    private String sm4Iv = "F6jhB72CZsggeljOu7fWBp==";
    private String sm4Mode = "SM4/CBC/PKCS7Padding";
}
