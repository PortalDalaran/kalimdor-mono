package io.github.portaldalaran.kalimdor.auth.service.logger;

import io.github.portaldalaran.kalimdor.auth.api.logger.dto.LoginLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.logger.vo.LoginLogPageReqVO;
import io.github.portaldalaran.kalimdor.auth.convert.logger.LoginLogConvert;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.logger.LoginLogDO;
import io.github.portaldalaran.kalimdor.auth.dal.mysql.logger.LoginLogMapper;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 登录日志 Service 实现
 * @author aohee@163.com
 */
@Service
@Validated
public class LoginLogServiceImpl implements LoginLogService {

    @Resource
    private LoginLogMapper loginLogMapper;

    @Override
    public PageResult<LoginLogDO> getLoginLogPage(LoginLogPageReqVO pageReqVO) {
        return loginLogMapper.selectPage(pageReqVO);
    }

    @Override
    public void createLoginLog(LoginLogCreateReqDTO reqDTO) {
        LoginLogDO loginLog = LoginLogConvert.INSTANCE.convertDTO(reqDTO);
        loginLogMapper.insert(loginLog);
    }

}
