package io.github.portaldalaran.kalimdor.auth.convert.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.client.OAuth2ClientRespVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2ClientDO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface OAuth2ClientConvert {

    OAuth2ClientConvert INSTANCE = Mappers.getMapper(OAuth2ClientConvert.class);


    OAuth2ClientRespVO convertResp(OAuth2ClientDO client);

    PageResult<OAuth2ClientRespVO> convertPage(PageResult<OAuth2ClientDO> pageResult);
}
