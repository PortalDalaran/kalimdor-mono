package io.github.portaldalaran.kalimdor.system.convert.tenant;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages.TenantPackageRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages.TenantPackageSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages.TenantPackageSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.tenant.TenantPackageDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 租户 Convert
 *
 * @author 芋道源码
 */
@Mapper
public interface TenantPackageConvert {

    TenantPackageConvert INSTANCE = Mappers.getMapper(TenantPackageConvert.class);

    /**
     * 转换为 Response VO
     *
     * @param tenant
     * @return
     */
    TenantPackageRespVO convertResp(TenantPackageDO tenant);

    /**
     * 转换为 Response VO
     *
     * @param pageResult
     * @return
     */
    PageResult<TenantPackageRespVO> convertPage(PageResult<TenantPackageDO> pageResult);

    /**
     * 转换为 Response VO
     *
     * @param list
     * @return
     */
    List<TenantPackageSimpleRespVO> convertListSimpleRespVO(List<TenantPackageDO> list);

    /**
     * 转换为 DO
     *
     * @param createReqVO
     * @return
     */
    TenantPackageDO convertDOBySaveReqVO(TenantPackageSaveReqVO createReqVO);
}
