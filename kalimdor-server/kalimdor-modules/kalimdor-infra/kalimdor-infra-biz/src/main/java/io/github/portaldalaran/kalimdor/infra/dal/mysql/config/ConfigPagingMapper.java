package io.github.portaldalaran.kalimdor.infra.dal.mysql.config;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.mapper.BaseMapperX;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging.ConfigPagingPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging.ConfigPagingQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigPagingDO;
import io.github.portaldalaran.taming.mybatisplus.QueryCriteriaWrapperBuilder;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 分页查询配置 Mapper
 *
 * @author aohee@163.com
 */
@Mapper
public interface ConfigPagingMapper extends BaseMapperX<ConfigPagingDO> {
    default PageResult<ConfigPagingDO> selectPage(ConfigPagingPageReqVO pageReqVO) {
        QueryCriteriaWrapperBuilder<ConfigPagingDO> queryCriteriaWrapperBuilder = new QueryCriteriaWrapperBuilder<ConfigPagingDO>() {
        };
        queryCriteriaWrapperBuilder.build(pageReqVO);

        PageParam pageParam = new PageParam(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        return selectPage(pageParam, queryCriteriaWrapperBuilder.getQueryWrapper());
    }

    default List<ConfigPagingDO> selectList(ConfigPagingQueryReqVO reqVO) {
        QueryCriteriaWrapperBuilder<ConfigPagingDO> queryCriteriaWrapperBuilder = new QueryCriteriaWrapperBuilder<ConfigPagingDO>() {
        };
        queryCriteriaWrapperBuilder.build(reqVO);
        return selectList(queryCriteriaWrapperBuilder.getQueryWrapper());
    }

}
