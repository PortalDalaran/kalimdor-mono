package io.github.portaldalaran.kalimdor.auth.convert.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2AccessTokenRespVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.framework.core.api.oauth2.dto.OAuth2AccessTokenCheckRespDTO;
import io.github.portaldalaran.kalimdor.framework.core.api.oauth2.dto.OAuth2AccessTokenRespDTO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * OAuth2.0 Token相关的Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface OAuth2TokenConvert {

    OAuth2TokenConvert INSTANCE = Mappers.getMapper(OAuth2TokenConvert.class);

    /**
     * 转换访问令牌
     *
     * @param bean
     * @return
     */
    OAuth2AccessTokenRespDTO convertResp(OAuth2AccessTokenDO bean);

    /**
     * 校验访问令牌
     *
     * @param bean
     * @return
     */
    OAuth2AccessTokenCheckRespDTO convertCheckResp(OAuth2AccessTokenDO bean);

    /**
     * 转换分页
     *
     * @param pageResult
     * @return
     */
    PageResult<OAuth2AccessTokenRespVO> convertPage(PageResult<OAuth2AccessTokenDO> pageResult);

    /**
     * 管理后台 - 访问令牌 DO → RespVO
     *
     * @param bean DO
     * @return RespVO
     */
    OAuth2AccessTokenRespVO convertAccessTokenResp(OAuth2AccessTokenDO bean);

}
