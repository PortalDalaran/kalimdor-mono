package io.github.portaldalaran.kalimdor.infra.service.logger;

import io.github.portaldalaran.kalimdor.framework.commons.text.CharSequenceUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.AccessLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.tenant.core.context.TenantContextHolder;
import io.github.portaldalaran.kalimdor.framework.tenant.core.util.TenantUtils;
import io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.accesslog.AccessLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.AccessLogDO;
import io.github.portaldalaran.kalimdor.infra.dal.mysql.logger.AccessLogMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.AccessLogDO.REQUEST_PARAMS_MAX_LENGTH;
import static io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.AccessLogDO.RESULT_MSG_MAX_LENGTH;


/**
 * API 访问日志 Service 实现类
 *
 * @author 芋道源码
 */
@Slf4j
@Service
@Validated
public class AccessLogServiceImpl implements AccessLogService {

    @Resource
    private AccessLogMapper accessLogMapper;

    @Override
    public void createAccessLog(AccessLogCreateReqDTO createDTO) {
        AccessLogDO apiAccessLog = BeanUtils.toBean(createDTO, AccessLogDO.class);
        apiAccessLog.setRequestParams(CharSequenceUtils.maxLength(apiAccessLog.getRequestParams(), REQUEST_PARAMS_MAX_LENGTH));
        apiAccessLog.setResultMsg(CharSequenceUtils.maxLength(apiAccessLog.getResultMsg(), RESULT_MSG_MAX_LENGTH));
        if (TenantContextHolder.getTenantId() != null) {
            accessLogMapper.insert(apiAccessLog);
        } else {
            // 极端情况下，上下文中没有租户时，此时忽略租户上下文，避免插入失败！
            TenantUtils.executeIgnore(() -> accessLogMapper.insert(apiAccessLog));
        }
    }

    @Override
    public PageResult<AccessLogDO> getAccessLogPage(AccessLogPageReqVO pageReqVO) {
        return accessLogMapper.selectPage(pageReqVO);
    }

    @Override
    @SuppressWarnings("DuplicatedCode")
    public Integer cleanAccessLog(Integer exceedDay, Integer deleteLimit) {
        int count = 0;
        LocalDateTime expireDate = LocalDateTime.now().minusDays(exceedDay);
        // 循环删除，直到没有满足条件的数据
        for (int i = 0; i < Short.MAX_VALUE; i++) {
            int deleteCount = accessLogMapper.deleteByCreateTimeLt(expireDate, deleteLimit);
            count += deleteCount;
            // 达到删除预期条数，说明到底了
            if (deleteCount < deleteLimit) {
                break;
            }
        }
        return count;
    }

}
