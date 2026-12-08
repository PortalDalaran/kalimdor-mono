package io.github.portaldalaran.kalimdor.infra.controller.admin.logger;

import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.core.utils.PageResultUtils;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.accesslog.AccessLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.accesslog.AccessLogRespVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.AccessLogDO;
import io.github.portaldalaran.kalimdor.infra.service.logger.AccessLogService;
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
 * 管理后台-访问日志
 */
@RestController
@RequestMapping("/infra/access-log")
@Validated
public class AccessLogController {

    public static final String MODULE_NAME = "访问日志";
    @Resource
    private AccessLogService accessLogService;

    /**
     * 获得访问日志分页
     *
     * @param pageReqVO 分页查询
     * @return 访问日志分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('infra:access-log:query')")
    @AccessLog(operateType = MethodEnum.UPDATE, operateModule = MODULE_NAME)
    public CommonResult<PageResult<AccessLogRespVO>> getAccessLogPage(@Valid AccessLogPageReqVO pageReqVO) {
        PageResult<AccessLogDO> pageResult = accessLogService.getAccessLogPage(pageReqVO);
        return success(PageResultUtils.toBean(pageResult, AccessLogRespVO.class));
    }

    /**
     * 导出访问日志
     *
     * @param exportReqVO 导出查询
     * @param response    响应
     * @throws IOException
     */
    @GetMapping("/export-excel")
    @PreAuthorize("@ss.hasPermission('infra:access-log:export')")
    @AccessLog(operateType = MethodEnum.EXPORT_EXCEL, operateModule = MODULE_NAME)
    public void exportAccessLogExcel(@Valid AccessLogPageReqVO exportReqVO,
                                     HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AccessLogDO> list = accessLogService.getAccessLogPage(exportReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "访问日志.xls", "数据", AccessLogRespVO.class,
                BeanUtils.toBean(list, AccessLogRespVO.class));
    }

}
