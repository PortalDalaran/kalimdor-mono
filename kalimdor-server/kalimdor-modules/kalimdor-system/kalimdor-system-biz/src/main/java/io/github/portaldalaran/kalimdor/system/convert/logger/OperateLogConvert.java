package io.github.portaldalaran.kalimdor.system.convert.logger;

import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.OperateLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.api.logger.dto.OperateLogRespDTO;
import io.github.portaldalaran.kalimdor.system.controller.admin.logger.vo.OperateLogRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.logger.OperateLogDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 操作日志Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface OperateLogConvert {

    OperateLogConvert INSTANCE = Mappers.getMapper(OperateLogConvert.class);

    /**
     * 将DO转换为RespDTO
     *
     * @param operateLogPage
     * @return
     */
    PageResult<OperateLogRespDTO> convertPageDTO(PageResult<OperateLogDO> operateLogPage);

    /**
     * 将DTO转换为DO
     *
     * @param createReqDTO
     * @return
     */
    OperateLogDO convertDOByDTO(OperateLogCreateReqDTO createReqDTO);

    /**
     * 转换分页
     *
     * @param pageResult
     * @return
     */
    PageResult<OperateLogRespVO> convertPage(PageResult<OperateLogDO> pageResult);

    /**
     * 转换列表
     *
     * @param list
     * @return
     */
    List<OperateLogRespVO> convertListResp(List<OperateLogDO> list);

}
