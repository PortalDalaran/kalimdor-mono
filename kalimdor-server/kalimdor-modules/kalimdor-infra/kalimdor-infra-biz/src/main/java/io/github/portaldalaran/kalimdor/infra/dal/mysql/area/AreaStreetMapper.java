package io.github.portaldalaran.kalimdor.infra.dal.mysql.area;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.mapper.BaseMapperX;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaStreetDO;
import io.github.portaldalaran.taming.mybatisplus.QueryCriteriaWrapperBuilder;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 街道社区 Mapper
 *
 * @author aohee@163.com
 */
@Mapper
public interface AreaStreetMapper extends BaseMapperX<AreaStreetDO> {
    default PageResult<AreaStreetDO> selectPage(AreaStreetPageReqVO pageReqVO) {
        QueryCriteriaWrapperBuilder<AreaStreetDO> queryCriteriaWrapperBuilder = new QueryCriteriaWrapperBuilder<>() {
        };
        queryCriteriaWrapperBuilder.build(pageReqVO);

        PageParam pageParam = new PageParam(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        return selectPage(pageParam, queryCriteriaWrapperBuilder.getQueryWrapper());
    }

    default List<AreaStreetDO> selectList(AreaStreetQueryReqVO reqVO) {
        QueryCriteriaWrapperBuilder<AreaStreetDO> queryCriteriaWrapperBuilder = new QueryCriteriaWrapperBuilder<>() {
        };
        queryCriteriaWrapperBuilder.build(reqVO);
        return selectList(queryCriteriaWrapperBuilder.getQueryWrapper());
    }

}
