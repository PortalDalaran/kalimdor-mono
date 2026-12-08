package io.github.portaldalaran.kalimdor.infra.convert.config;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter.*;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigParameterDO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 *
 * 参数配置Convert
 *
 * @author admin
 *
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ConfigParameterConvert {

    ConfigParameterConvert INSTANCE = Mappers.getMapper(ConfigParameterConvert.class);

    /**
     * CreateReqVO转为DO
     *
     * @param createReqVO createReqVO
     * @return DO
     */
    ConfigParameterDO convert(ConfigParameterCreateReqVO createReqVO);

    /**
     * DO转为CreateReqVO
     *
     * @param entity DO
     * @return CreateReqVO
     */
    ConfigParameterCreateReqVO convertCreateReqVO(ConfigParameterDO entity);

    /**
     * UpdateReqVO转为DO
     *
     * @param updateReqVO updateReqVO
     * @return DO
     */
    ConfigParameterDO convert(ConfigParameterUpdateReqVO updateReqVO);

    /**
     * DO转为UpdateReqVO
     *
     * @param entity DO
     * @return UpdateReqVO
     */
    ConfigParameterUpdateReqVO convertUpdateReqVO(ConfigParameterDO entity);

    /**
     * DO转化为RespVO
     *
     * @param bean DO
     * @return RespVO
     */
    ConfigParameterRespVO convert(ConfigParameterDO bean);

    /**
     * DO转化为 DetailRespVO
     *
     * @param bean DO
     * @return DetailRespVO
     */
    ConfigParameterDetailRespVO convertDetail(ConfigParameterDO bean);

    /**
     * 批量把DO转化为RespVO
     *
     * @param list DO list
     * @return RespVO list
     */
    List<ConfigParameterRespVO> convertList(List<ConfigParameterDO> list);

    /**
     * 把PageResult中的DO转化为RespVO
     *
     * @param page PageResult DO
     * @return PageResult RespVO
     */
    PageResult<ConfigParameterRespVO> convertPage(PageResult<ConfigParameterDO> page);

    /**
     * 批量把DO转化为ExcelVO
     *
     * @param list DO list
     * @return ExcelVO list
     */
    List<ConfigParameterExcelVO> convertExportExcel(List<ConfigParameterDO> list);

    /**
     * 批量把ExcelVO转化为DO
     *
     * @param list ExcelVO list
     * @return DO list
     */
    List<ConfigParameterDO> convertImportExcel(List<ConfigParameterExcelVO> list);

}
