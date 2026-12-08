package io.github.portaldalaran.kalimdor.infra.dal.mysql.config;

import java.util.*;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.taming.pojo.QueryCriteria;
import io.github.portaldalaran.taming.pojo.PageCriteria;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.query.LambdaQueryWrapperX;
import io.github.portaldalaran.taming.mybatisplus.QueryCriteriaWrapperBuilder;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.mapper.BaseMapperX;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigParameterDO;
import org.apache.ibatis.annotations.Mapper;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter.*;

/**
 * 参数配置 Mapper
 *
 * @author admin
 */
@Mapper
public interface ConfigParameterMapper extends BaseMapperX<ConfigParameterDO> {
    default PageResult<ConfigParameterDO> selectPage(ConfigParameterPageReqVO pageReqVO) {
        QueryCriteriaWrapperBuilder<ConfigParameterDO> queryCriteriaWrapperBuilder = new QueryCriteriaWrapperBuilder<ConfigParameterDO>(){};
        queryCriteriaWrapperBuilder.build(pageReqVO);

        PageParam pageParam = new PageParam(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        return selectPage(pageParam, queryCriteriaWrapperBuilder.getQueryWrapper());
    }

    default List<ConfigParameterDO> selectList(ConfigParameterQueryReqVO reqVO) {
        QueryCriteriaWrapperBuilder<ConfigParameterDO> queryCriteriaWrapperBuilder = new QueryCriteriaWrapperBuilder<ConfigParameterDO>(){};
        queryCriteriaWrapperBuilder.build(reqVO);
        return selectList(queryCriteriaWrapperBuilder.getQueryWrapper());
    }
 
}
