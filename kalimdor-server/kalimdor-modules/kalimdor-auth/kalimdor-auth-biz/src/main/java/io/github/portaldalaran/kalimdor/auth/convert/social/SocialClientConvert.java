package io.github.portaldalaran.kalimdor.auth.convert.social;

import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.client.SocialClientRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.client.SocialClientSaveReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.social.SocialClientDO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SocialClientConvert {

    SocialClientConvert INSTANCE = Mappers.getMapper(SocialClientConvert.class);


    /**
     * 转换为 SocialClientDO
     *
     * @param updateReqVO
     * @return
     */
    SocialClientDO convertBySaveReqVO(SocialClientSaveReqVO updateReqVO);

    /**
     * 转换为 SocialUserBindReqDTO
     *
     * @param client
     * @return
     */
    SocialClientRespVO convertResp(SocialClientDO client);

    /**
     * 转换为 SocialUserBindReqDTO
     *
     * @param pageResult
     * @return
     */
    PageResult<SocialClientRespVO> convertPage(PageResult<SocialClientDO> pageResult);
}
