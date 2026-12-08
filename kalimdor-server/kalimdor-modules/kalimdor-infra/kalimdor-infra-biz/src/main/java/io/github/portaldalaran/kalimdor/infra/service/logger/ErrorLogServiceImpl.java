package io.github.portaldalaran.kalimdor.infra.service.logger;


import io.github.portaldalaran.kalimdor.framework.commons.text.CharSequenceUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.ErrorLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.tenant.core.context.TenantContextHolder;
import io.github.portaldalaran.kalimdor.framework.tenant.core.util.TenantUtils;
import io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.errorlog.ErrorLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.ErrorLogDO;
import io.github.portaldalaran.kalimdor.infra.dal.mysql.logger.ErrorLogMapper;
import io.github.portaldalaran.kalimdor.infra.enums.logger.ErrorLogProcessStatusEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.ErrorLogDO.REQUEST_PARAMS_MAX_LENGTH;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.API_ERROR_LOG_NOT_FOUND;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.API_ERROR_LOG_PROCESSED;


/**
 * API 错误日志 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class ErrorLogServiceImpl implements ErrorLogService {

    @Resource
    private ErrorLogMapper errorLogMapper;

    @Override
    public void createErrorLog(ErrorLogCreateReqDTO createDTO) {
        ErrorLogDO apiErrorLog = BeanUtils.toBean(createDTO, ErrorLogDO.class)
                .setProcessStatus(ErrorLogProcessStatusEnum.INIT.getCode());
        apiErrorLog.setRequestParams(CharSequenceUtils.maxLength(apiErrorLog.getRequestParams(), REQUEST_PARAMS_MAX_LENGTH));
        try {
            if (TenantContextHolder.getTenantId() != null) {
                errorLogMapper.insert(apiErrorLog);
            } else {
                // 极端情况下，上下文中没有租户时，此时忽略租户上下文，避免插入失败！
                TenantUtils.executeIgnore(() -> errorLogMapper.insert(apiErrorLog));
            }
        } catch (Exception ex) {
            // 兜底处理，目前只有 yudao-cloud 会发生：https://gitee.com/yudaocode/yudao-cloud-mini/issues/IC1O0A
            log.error("[createApiErrorLog][记录时({}) 发生异常]", createDTO, ex);
        }
    }

    @Override
    public PageResult<ErrorLogDO> getErrorLogPage(ErrorLogPageReqVO pageReqVO) {
        return errorLogMapper.selectPage(pageReqVO);
    }

    @Override
    public void updateErrorLogProcess(Long id, Integer processStatus, Long processUserId) {
        ErrorLogDO errorLog = errorLogMapper.selectById(id);
        if (errorLog == null) {
            throw exception(API_ERROR_LOG_NOT_FOUND);
        }
        if (!ErrorLogProcessStatusEnum.INIT.getCode().equals(errorLog.getProcessStatus())) {
            throw exception(API_ERROR_LOG_PROCESSED);
        }
        // 标记处理
        errorLogMapper.updateById(ErrorLogDO.builder().id(id).processStatus(processStatus)
                .processUserId(processUserId).processTime(LocalDateTime.now()).build());
    }

    @Override
    @SuppressWarnings("DuplicatedCode")
    public Integer cleanErrorLog(Integer exceedDay, Integer deleteLimit) {
        int count = 0;
        LocalDateTime expireDate = LocalDateTime.now().minusDays(exceedDay);
        // 循环删除，直到没有满足条件的数据
        for (int i = 0; i < Short.MAX_VALUE; i++) {
            int deleteCount = errorLogMapper.deleteByCreateTimeLt(expireDate, deleteLimit);
            count += deleteCount;
            // 达到删除预期条数，说明到底了
            if (deleteCount < deleteLimit) {
                break;
            }
        }
        return count;
    }

}
