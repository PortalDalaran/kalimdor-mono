package io.github.portaldalaran.kalimdor.infra.convert.area;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.*;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaStreetDO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 *
 * 街道社区Convert
 *
 * @author aohee@163.com
 *
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AreaStreetConvert {

    AreaStreetConvert INSTANCE = Mappers.getMapper(AreaStreetConvert.class);

    /**
     * CreateReqVO转为DO
     *
     * @param createReqVO createReqVO
     * @return DO
     */
    AreaStreetDO convert(AreaStreetCreateReqVO createReqVO);

    /**
     * UpdateReqVO转为DO
     *
     * @param updateReqVO updateReqVO
     * @return DO
     */
    AreaStreetDO convert(AreaStreetUpdateReqVO updateReqVO);

    /**
     * DO转化为ListRespVO
     *
     * @param bean DO
     * @return ListRespVO
     */
    AreaStreetListRespVO convert(AreaStreetDO bean);

    /**
     * DO转化为 DetailRespVO
     *
     * @param bean DO
     * @return DetailRespVO
     */
    AreaStreetDetailRespVO convertDetail(AreaStreetDO bean);

    /**
     * 批量把DO转化为ListRespVO
     *
     * @param list DO list
     * @return ListRespVO
     */
    List<AreaStreetListRespVO> convertList(List<AreaStreetDO> list);

    /**
     * 批量把DO转化为SimpleRespVO
     *
     * @param list DOlist
     * @return SimpleRespVO
     */
    List<AreaStreetSimpleRespVO> convertSimpleList(List<AreaStreetDO> list);

    /**
     * 把PageResult中的DO转化为RespVO
     *
     * @param page PageResult DO
     * @return PageResult ListRespVO
     */
    PageResult<AreaStreetListRespVO> convertPage(PageResult<AreaStreetDO> page);
}
