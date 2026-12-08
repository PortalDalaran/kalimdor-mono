package io.github.portaldalaran.kalimdor.system.service.logger;

import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.OperateLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.api.logger.dto.OperateLogPageReqDTO;
import io.github.portaldalaran.kalimdor.system.controller.admin.logger.vo.OperateLogPageReqVO;
import io.github.portaldalaran.kalimdor.system.convert.logger.OperateLogConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.logger.OperateLogDO;
import io.github.portaldalaran.kalimdor.system.dal.mysql.logger.OperateLogMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 操作日志 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class OperateLogServiceImpl implements OperateLogService {

    @Resource
    private OperateLogMapper operateLogMapper;

    @Override
    public void createOperateLog(OperateLogCreateReqDTO createReqDTO) {
        OperateLogDO log = OperateLogConvert.INSTANCE.convertDOByDTO(createReqDTO);
        operateLogMapper.insert(log);
    }

    @Override
    public PageResult<OperateLogDO> getOperateLogPage(OperateLogPageReqVO pageReqVO) {
        return operateLogMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<OperateLogDO> getOperateLogPage(OperateLogPageReqDTO pageReqDTO) {
        return operateLogMapper.selectPage(pageReqDTO);
    }

}
