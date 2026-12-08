package io.github.portaldalaran.kalimdor.auth.service.logger;

import io.github.portaldalaran.kalimdor.auth.api.logger.dto.LoginLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.logger.vo.LoginLogPageReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.logger.LoginLogDO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import jakarta.validation.Valid;

/**
 * 登录日志 Service 接口
 * @author aohee@163.com
 */
public interface LoginLogService {

    /**
     * 获得登录日志分页
     *
     * @param pageReqVO 分页条件
     * @return 登录日志分页
     */
    PageResult<LoginLogDO> getLoginLogPage(LoginLogPageReqVO pageReqVO);

    /**
     * 创建登录日志
     *
     * @param reqDTO 日志信息
     */
    void createLoginLog(@Valid LoginLogCreateReqDTO reqDTO);

}
