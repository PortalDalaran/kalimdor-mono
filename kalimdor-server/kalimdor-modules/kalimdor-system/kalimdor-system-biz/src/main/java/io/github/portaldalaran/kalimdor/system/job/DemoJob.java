package io.github.portaldalaran.kalimdor.system.job;

import io.github.portaldalaran.kalimdor.framework.job.core.handler.JobHandler;
import io.github.portaldalaran.kalimdor.framework.tenant.core.context.TenantContextHolder;
import io.github.portaldalaran.kalimdor.framework.tenant.core.job.TenantJob;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.user.AdminUserDO;
import io.github.portaldalaran.kalimdor.system.dal.mysql.user.AdminUserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DemoJob implements JobHandler {

    @Resource
    private AdminUserMapper adminUserMapper;

    @Override
    @TenantJob // 标记多租户
    public String execute(String param) {
        System.out.println("当前租户：" + TenantContextHolder.getTenantId());
        List<AdminUserDO> users = adminUserMapper.selectList();
        return "用户数量：" + users.size();
    }

}
