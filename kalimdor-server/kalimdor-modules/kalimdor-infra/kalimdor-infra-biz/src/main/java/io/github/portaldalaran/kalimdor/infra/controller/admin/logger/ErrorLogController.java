package io.github.portaldalaran.kalimdor.infra.controller.admin.logger;


import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.core.utils.PageResultUtils;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.errorlog.ErrorLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.errorlog.ErrorLogRespVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.ErrorLogDO;
import io.github.portaldalaran.kalimdor.infra.service.logger.ErrorLogService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder.getLoginUserId;
import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-错误日志
 */
@RestController
@RequestMapping("/infra/error-log")
@Validated
public class ErrorLogController {

    public static final String MODULE_NAME = "错误日志";

    @Resource
    private ErrorLogService errorLogService;

    /**
     * 更新errorLogService错误日志已处理
     *
     * @param id            errorLogService日志编号
     * @param processStatus 处理结果
     * @return
     */
    @PutMapping("/update-status")
    @PreAuthorize("@ss.hasPermission('infra:error-log:update-status')")
    @AccessLog(operateType = MethodEnum.UPDATE, operateModule = MODULE_NAME)
    public CommonResult<Boolean> updateErrorLogProcess(@RequestParam("id") Long id, @RequestParam("processStatus") Integer processStatus) {
        errorLogService.updateErrorLogProcess(id, processStatus, getLoginUserId());
        return success(true);
    }

    /**
     * 获得errorLogService错误日志分页
     *
     * @param pageReqVO 分页查询
     * @return errorLogService错误日志分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('infra:error-log:query')")
    @AccessLog(operateType = MethodEnum.PAGE, operateModule = MODULE_NAME)
    public CommonResult<PageResult<ErrorLogRespVO>> getErrorLogPage(@Valid ErrorLogPageReqVO pageReqVO) {
        PageResult<ErrorLogDO> pageResult = errorLogService.getErrorLogPage(pageReqVO);
        return success(PageResultUtils.toBean(pageResult, ErrorLogRespVO.class));
    }

    /**
     * 导出errorLogService错误日志
     *
     * @param exportReqVO
     * @param response
     * @throws IOException
     */
    @GetMapping("/export-excel")
    @PreAuthorize("@ss.hasPermission('infra:error-log:export')")
    @AccessLog(operateType = MethodEnum.EXPORT_EXCEL, operateModule = MODULE_NAME)
    public void exportErrorLogExcel(@Valid ErrorLogPageReqVO exportReqVO, HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErrorLogDO> list = errorLogService.getErrorLogPage(exportReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "错误日志.xls", "数据", ErrorLogRespVO.class, BeanUtils.toBean(list, ErrorLogRespVO.class));
    }

}
