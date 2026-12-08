package io.github.portaldalaran.kalimdor.system.convert.tenant;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.tenant.TenantRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.tenant.TenantSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.tenant.TenantDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 租户 Convert
 *
 * @author 芋道源码
 */
@Mapper
public interface TenantConvert {

    TenantConvert INSTANCE = Mappers.getMapper(TenantConvert.class);

    default UserSaveReqVO convertUserSaveReqVO(TenantSaveReqVO bean) {
        UserSaveReqVO reqVO = new UserSaveReqVO();
        reqVO.setUsername(bean.getUsername());
        reqVO.setPassword(bean.getPassword());
        reqVO.setNickname(bean.getContactName());
        reqVO.setMobile(bean.getContactMobile());
        return reqVO;
    }

    /**
     * 转换为 Response VO
     *
     * @param tenant
     * @return
     */
    TenantRespVO convertResp(TenantDO tenant);

    /**
     * 转换为 Response VO
     *
     * @param pageResult
     * @return
     */
    PageResult<TenantRespVO> convertPage(PageResult<TenantDO> pageResult);

    /**
     * 转换为 Response VO
     *
     * @param list
     * @return
     */
    List<TenantRespVO> convertListRespVO(List<TenantDO> list);
}
