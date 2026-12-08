package io.github.portaldalaran.kalimdor.infra.convert.area;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.*;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaDistrictDO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 *
 * 行政区划Convert
 *
 * @author aohee@163.com
 *
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AreaDistrictConvert {

    AreaDistrictConvert INSTANCE = Mappers.getMapper(AreaDistrictConvert.class);

    /**
     * CreateReqVO转为DO
     *
     * @param createReqVO createReqVO
     * @return DO
     */
    AreaDistrictDO convert(AreaDistrictCreateReqVO createReqVO);

    /**
     * UpdateReqVO转为DO
     *
     * @param updateReqVO updateReqVO
     * @return DO
     */
    AreaDistrictDO convert(AreaDistrictUpdateReqVO updateReqVO);

    /**
     * DO转化为ListRespVO
     *
     * @param bean DO
     * @return ListRespVO
     */
    AreaDistrictListRespVO convert(AreaDistrictDO bean);

    /**
     * DO转化为 DetailRespVO
     *
     * @param bean DO
     * @return DetailRespVO
     */
    AreaDistrictDetailRespVO convertDetail(AreaDistrictDO bean);

    /**
     * 批量把DO转化为ListRespVO
     *
     * @param list DO list
     * @return ListRespVO
     */
    List<AreaDistrictListRespVO> convertList(List<AreaDistrictDO> list);

    /**
     * 批量把DO转化为SimpleRespVO
     *
     * @param list DOlist
     * @return SimpleRespVO
     */
    List<AreaDistrictSimpleRespVO> convertSimpleList(List<AreaDistrictDO> list);

    /**
     * 把PageResult中的DO转化为RespVO
     *
     * @param page PageResult DO
     * @return PageResult ListRespVO
     */
    PageResult<AreaDistrictListRespVO> convertPage(PageResult<AreaDistrictDO> page);
}
