package io.github.portaldalaran.kalimdor.system.api.logger;

import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.OperateLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.api.logger.dto.OperateLogPageReqDTO;
import io.github.portaldalaran.kalimdor.system.api.logger.dto.OperateLogRespDTO;
import io.github.portaldalaran.kalimdor.system.convert.logger.OperateLogConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.logger.OperateLogDO;
import io.github.portaldalaran.kalimdor.system.service.logger.OperateLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 操作日志 API 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class OperateLogApiImpl implements OperateLogApi {

    @Resource
    private OperateLogService operateLogService;

    @Override
    public void createOperateLog(OperateLogCreateReqDTO createReqDTO) {
        operateLogService.createOperateLog(createReqDTO);
    }

    @Override
    public PageResult<OperateLogRespDTO> getOperateLogPage(OperateLogPageReqDTO pageReqDTO) {
        PageResult<OperateLogDO> operateLogPage = operateLogService.getOperateLogPage(pageReqDTO);
        return OperateLogConvert.INSTANCE.convertPageDTO(operateLogPage);
    }

}
