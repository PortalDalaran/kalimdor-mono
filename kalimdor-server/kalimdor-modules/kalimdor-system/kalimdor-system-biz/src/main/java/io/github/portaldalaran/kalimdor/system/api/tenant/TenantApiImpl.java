package io.github.portaldalaran.kalimdor.system.api.tenant;

import io.github.portaldalaran.kalimdor.framework.core.api.tenant.TenantCommonApi;
import io.github.portaldalaran.kalimdor.system.service.tenant.TenantService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 多租户API实现类
 *
 * @author aohee@163.com
 */
@Service
public class TenantApiImpl implements TenantCommonApi {

    @Resource
    private TenantService tenantService;

    @Override
    public List<Long> getTenantIdList() {
        return tenantService.getTenantIdList();
    }

    @Override
    public void validateTenant(Long id) {
        tenantService.validTenant(id);
    }

}
