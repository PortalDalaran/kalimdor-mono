package io.github.portaldalaran.kalimdor.auth.dal.mysql.oauth2;

import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2CodeDO;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OAuth2CodeMapper extends BaseMapperX<OAuth2CodeDO> {

    default OAuth2CodeDO selectByCode(String code) {
        return selectOne(OAuth2CodeDO::getCode, code);
    }

}
