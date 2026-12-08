package io.github.portaldalaran.kalimdor.auth.controller.admin.logger;

import io.github.portaldalaran.kalimdor.auth.controller.admin.logger.vo.LoginLogPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.logger.vo.LoginLogRespVO;
import io.github.portaldalaran.kalimdor.auth.convert.logger.LoginLogConvert;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.logger.LoginLogDO;
import io.github.portaldalaran.kalimdor.auth.service.logger.LoginLogService;
import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-登录日志
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/auth/login-log")
@Validated
public class LoginLogController {
    public static final String MODULE_NAME = "登录日志";

    @Resource
    private LoginLogService loginLogService;

    /**
     * 获得登录日志分页列表
     *
     * @param pageReqVO 分页请求
     * @return 登录日志分页列表
     * @apiNote 必填
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('auth:login-log:query')")
    @AccessLog(operateType = MethodEnum.PAGE, operateModule = MODULE_NAME)
    public CommonResult<PageResult<LoginLogRespVO>> getLoginLogPage(@Valid LoginLogPageReqVO pageReqVO) {
        PageResult<LoginLogDO> pageResult = loginLogService.getLoginLogPage(pageReqVO);
        PageResult<LoginLogRespVO> result = LoginLogConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 导出登录日志Excel
     *
     * @param response    HTTP响应
     * @param exportReqVO 导出请求
     * @throws IOException IO异常
     * @apiNote 必填
     */
    @GetMapping("/export")
    @PreAuthorize("@ss.hasPermission('auth:login-log:export')")
    @AccessLog(operateType = MethodEnum.EXPORT_EXCEL, operateModule = MODULE_NAME)
    public void exportLoginLog(HttpServletResponse response, @Valid LoginLogPageReqVO exportReqVO) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<LoginLogDO> list = loginLogService.getLoginLogPage(exportReqVO).getList();
        List<LoginLogRespVO> respList = LoginLogConvert.INSTANCE.convertRespList(list);
        // 输出
        ExcelUtils.write(response, "登录日志.xls", "数据列表", LoginLogRespVO.class,
                respList);
    }

}