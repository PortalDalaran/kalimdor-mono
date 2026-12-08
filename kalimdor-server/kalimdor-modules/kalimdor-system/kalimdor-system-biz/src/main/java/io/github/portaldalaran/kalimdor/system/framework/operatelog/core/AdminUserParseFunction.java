package io.github.portaldalaran.kalimdor.system.framework.operatelog.core;


import com.mzt.logapi.service.IParseFunction;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.user.AdminUserDO;
import io.github.portaldalaran.kalimdor.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * 管理员名字的 {@link IParseFunction} 实现类
 *
 * @author HUIHUI
 */
@Slf4j
@Component
public class AdminUserParseFunction implements IParseFunction {

    public static final String NAME = "getAdminUserById";

    @Resource
    private AdminUserService adminUserService;

    @Override
    public String functionName() {
        return NAME;
    }

    @Override
    public String apply(Object value) {
        if (StringUtils.isBlank(value.toString())) {
            return "";
        }

        // 获取用户信息
        AdminUserDO user = adminUserService.getUser(Long.valueOf(value.toString()));
        if (user == null) {
            log.warn("[apply][获取用户{{}}为空", value);
            return "";
        }
        // 返回格式 芋道源码(13888888888)
        String nickname = user.getNickname();
        if (StringUtils.isEmpty(user.getMobile())) {
            return nickname;
        }
        return String.format("%s(%s)", nickname, user.getMobile());
    }

}
