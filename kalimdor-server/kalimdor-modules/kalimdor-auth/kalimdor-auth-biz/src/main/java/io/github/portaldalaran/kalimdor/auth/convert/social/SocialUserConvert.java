package io.github.portaldalaran.kalimdor.auth.convert.social;

import io.github.portaldalaran.kalimdor.auth.api.social.dto.SocialUserBindReqDTO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user.SocialUserBindReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user.SocialUserRespVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.social.SocialUserDO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SocialUserConvert {

    SocialUserConvert INSTANCE = Mappers.getMapper(SocialUserConvert.class);

    @Mapping(source = "reqVO.type", target = "socialType")
    SocialUserBindReqDTO convert(Long userId, Integer userType, SocialUserBindReqVO reqVO);

    /**
     * 转换为响应对象
     *
     * @param socialUser
     * @return
     */
    SocialUserRespVO convertResp(SocialUserDO socialUser);

    /**
     * 转换为响应对象
     *
     * @param pageResult
     * @return
     */
    PageResult<SocialUserRespVO> convertPage(PageResult<SocialUserDO> pageResult);
}
