package io.github.portaldalaran.kalimdor.infra.convert.config;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging.*;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigPagingDO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 *
 * 分页查询配置Convert
 *
 * @author aohee@163.com
 *
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ConfigPagingConvert {

    ConfigPagingConvert INSTANCE = Mappers.getMapper(ConfigPagingConvert.class);

    /**
     * CreateReqVO转为DO
     *
     * @param createReqVO createReqVO
     * @return DO
     */
    ConfigPagingDO convert(ConfigPagingCreateReqVO createReqVO);


    /**
     * UpdateReqVO转为DO
     *
     * @param updateReqVO updateReqVO
     * @return DO
     */
    ConfigPagingDO convert(ConfigPagingUpdateReqVO updateReqVO);

    /**
     * DO转化为RespVO
     *
     * @param bean DO
     * @return RespVO
     */
    ConfigPagingRespVO convert(ConfigPagingDO bean);

    /**
     * DO转化为 DetailRespVO
     *
     * @param bean DO
     * @return DetailRespVO
     */
    ConfigPagingDetailRespVO convertDetail(ConfigPagingDO bean);

    /**
     * 批量把DO转化为RespVO
     *
     * @param list DO list
     * @return RespVO list
     */
    List<ConfigPagingRespVO> convertList(List<ConfigPagingDO> list);

    /**
     * 把PageResult中的DO转化为RespVO
     *
     * @param page PageResult DO
     * @return PageResult RespVO
     */
    PageResult<ConfigPagingRespVO> convertPage(PageResult<ConfigPagingDO> page);


    /**
     * SaveReqVO转为DO
     *
     * @param saveReqVO saveReqVO
     * @return DO
     */
    ConfigPagingDO convertSaveReqVO(ConfigPagingSaveReqVO saveReqVO);
}
