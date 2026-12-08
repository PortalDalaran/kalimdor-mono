package io.github.portaldalaran.kalimdor.framework.crypt;


import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;

import java.util.Arrays;

/**
 * 加密枚举类
 *
 * @author aohee@163.com
 */
public enum CryptEnums implements BaseEnum<Integer, String> {
    /**
     * scrypt
     */
    SCRYPT(10, "scrypt"),
    BCRYPT(11, "bcrypt"),
    SHA256(20, "sha256"),
    RSA(21, "rsa"),
    AES(22, "aes"),
    SM2(32, "sm2"),
    SM3(33, "sm3"),
    SM4(34, "sm4"),
    MD5(35, "md5");

    private Integer code;
    private String desc;

    CryptEnums(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public Integer code() {
        return this.code;
    }

    @Override
    public String desc() {
        return this.desc;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public Integer[] array() {
        return Arrays.stream(values()).map(CryptEnums::code).toArray(Integer[]::new);
    }

    /**
     * 根据描述获取枚举
     *
     * @param desc 描述
     * @return 枚举
     */
    public static CryptEnums getByDesc(String desc) {
        return Arrays.stream(values()).filter(e -> e.desc().equalsIgnoreCase(desc)).findFirst().orElse(null);
    }
}
