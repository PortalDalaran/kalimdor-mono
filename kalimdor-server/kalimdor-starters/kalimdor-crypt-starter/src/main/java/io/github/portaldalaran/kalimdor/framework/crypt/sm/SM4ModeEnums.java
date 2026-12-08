package io.github.portaldalaran.kalimdor.framework.crypt.sm;

/**
 * SM4对称加解密算法中的模式和padding方式枚举类
 *
 * @author aohee@163.com
 */
public enum SM4ModeEnums {
    /**
     *
     */
    SM4_ECB_NoPadding("SM4/ECB/NoPadding"),
    SM4_ECB_PKCS5Padding("SM4/ECB/PKCS5Padding"),
    SM4_ECB_PKCS7Padding("SM4/ECB/PKCS7Padding"),
    SM4_CBC_NoPadding("SM4/CBC/NoPadding"),
    SM4_CBC_PKCS5Padding("SM4/CBC/PKCS5Padding"),
    SM4_CBC_PKCS7Padding("SM4/CBC/PKCS7Padding"),
    SM4_GCM_NoPadding("SM4/GCM/NoPadding");

    private String name;

    SM4ModeEnums(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
