package io.github.portaldalaran.kalimdor.system.controller.admin.logger;

import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.system.controller.admin.logger.vo.OperateLogPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.logger.vo.OperateLogRespVO;
import io.github.portaldalaran.kalimdor.system.convert.logger.OperateLogConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.logger.OperateLogDO;
import io.github.portaldalaran.kalimdor.system.service.logger.OperateLogService;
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
 * 管理后台-操作日志
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/operate-log")
@Validated
public class OperateLogController {

    @Resource
    private OperateLogService operateLogService;

    /**
     * 查看操作日志分页列表
     *
     * @param pageReqVO 分页查询参数
     * @return 操作日志分页列表
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:operate-log:query')")
    public CommonResult<PageResult<OperateLogRespVO>> pageOperateLog(@Valid OperateLogPageReqVO pageReqVO) {
        PageResult<OperateLogDO> pageResult = operateLogService.getOperateLogPage(pageReqVO);
        PageResult<OperateLogRespVO> result = OperateLogConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 导出操作日志
     *
     * @param response    响应对象
     * @param exportReqVO 导出查询条件
     * @throws IOException IO异常
     */
    @GetMapping("/export")
    @PreAuthorize("@ss.hasPermission('system:operate-log:export')")
    public void exportOperateLog(HttpServletResponse response, @Valid OperateLogPageReqVO exportReqVO) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<OperateLogDO> list = operateLogService.getOperateLogPage(exportReqVO).getList();
        List<OperateLogRespVO> result = OperateLogConvert.INSTANCE.convertListResp(list);
        ExcelUtils.write(response, "操作日志.xls", "数据列表", OperateLogRespVO.class,
                result);
    }
}
