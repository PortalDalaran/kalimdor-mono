package io.github.portaldalaran.kalimdor.infra.dal.mysql.area;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.mapper.BaseMapperX;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaDistrictDO;
import io.github.portaldalaran.taming.mybatisplus.QueryCriteriaWrapperBuilder;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 行政区划 Mapper
 *
 * @author aohee@163.com
 */
@Mapper
public interface AreaDistrictMapper extends BaseMapperX<AreaDistrictDO> {
    default PageResult<AreaDistrictDO> selectPage(AreaDistrictPageReqVO pageReqVO) {
        QueryCriteriaWrapperBuilder<AreaDistrictDO> queryCriteriaWrapperBuilder = new QueryCriteriaWrapperBuilder<>() {
        };
        queryCriteriaWrapperBuilder.build(pageReqVO);

        PageParam pageParam = new PageParam(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        return selectPage(pageParam, queryCriteriaWrapperBuilder.getQueryWrapper());
    }

    default List<AreaDistrictDO> selectList(AreaDistrictQueryReqVO reqVO) {
        QueryCriteriaWrapperBuilder<AreaDistrictDO> queryCriteriaWrapperBuilder = new QueryCriteriaWrapperBuilder<>() {
        };
        queryCriteriaWrapperBuilder.build(reqVO);
        return selectList(queryCriteriaWrapperBuilder.getQueryWrapper());
    }

}
