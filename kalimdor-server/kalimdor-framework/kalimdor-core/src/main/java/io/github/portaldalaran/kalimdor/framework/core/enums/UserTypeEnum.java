package io.github.portaldalaran.kalimdor.framework.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 全局用户类型枚举
 *
 * @author aohee@163.com
 */
@AllArgsConstructor
@Getter
public enum UserTypeEnum implements BaseEnum<Integer, String> {
    // 面向 c 端，普通用户
    MEMBER(1, "会员"),
    // 面向 b 端，管理后台
    ADMIN(2, "管理员"),
    // 面向 app 端，
    APP(3, "app"),
    // 面向 pad 端，
    PAD(4, "pad"),
    // 面向智能体（AI Agent / MCP Client），通过 OAuth2 client_credentials 获取 token，仅可访问 /mcp-api/**
    MCP(5, "mcp"),
    //小程序
    MINI_APP(6, "miniapp");


    @EnumValue
    private final Integer code;
    private final String desc;

    public static UserTypeEnum valueOf(Integer value) {
        return Arrays.stream(UserTypeEnum.values()).filter(userType -> userType.getCode().equals(value)).findFirst().orElse(null);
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
        return Arrays.stream(values()).mapToInt(UserTypeEnum::code).boxed().toArray(Integer[]::new);
    }

}
