package io.github.portaldalaran.kalimdor.framework.tenant.core.db;

import io.github.portaldalaran.kalimdor.framework.orm.mybatis.dataobject.SimpleBaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 拓展多租户的 BaseDO 基类
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class TenantSimpleBaseDO extends SimpleBaseDO {

    /**
     * 多租户编号
     */
    private Long tenantId;

}
