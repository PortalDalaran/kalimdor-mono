package io.github.portaldalaran.kalimdor.framework.core.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录用户信息
 *
 * @author aohee@163.com
 */
@Data
public class LoginUser {

    public static final String INFO_KEY_NICKNAME = "nickname";
    public static final String INFO_KEY_DEPT_ID = "deptId";
    public static final String INFO_KEY_HOTEL_ID = "hotelId";

    /**
     * 用户编号
     */
    private Long id;
    /**
     * 用户类型
     * <p>
     * 关联 {@link UserTypeEnum}
     */
    private Integer userType;
    /**
     * 额外的用户信息
     */
    private Map<String, String> info;
    /**
     * 租户编号
     */
    private Long tenantId;
    /**
     * 授权范围
     */
    private List<String> scopes;
    /**
     * 过期时间
     */
    private LocalDateTime expiresTime;

    // ========== 上下文 ==========
    /**
     * 上下文字段，不进行持久化
     * <p>
     * 1. 用于基于 LoginUser 维度的临时缓存
     */
    @JsonIgnore
    private Map<String, Object> context;

    /**
     * 访问的租户编号
     */
    private Long visitTenantId;

    public void setContext(String key, Object value) {
        if (context == null) {
            context = new HashMap<>();
        }
        context.put(key, value);
    }


    public <T> T getContext(String key, Class<T> type) {
        if (context == null) {
            return null;
        }
        Object value = context.get(key);
        if (value == null) {
            return null;
        }
        // 如果值已经是目标类型，直接返回
        if (type.isInstance(value)) {
            return type.cast(value);
        }
        // 否则尝试强制转换
        try {
            // 如果是基本类型和包装类型的转换
            if (value.getClass().isAssignableFrom(type)) {
                return type.cast(value);
            }
            // 尝试通过序列化反序列化进行类型转换
            if (value instanceof String && !type.equals(String.class)) {
                return JsonUtils.parseObject((String) value, type);
            }
            // 直接尝试强制转换
            return type.cast(value);
        } catch (ClassCastException e) {
            // 如果无法转换，返回null或者抛出异常，根据需要选择
            return null;
        }
    }

}
