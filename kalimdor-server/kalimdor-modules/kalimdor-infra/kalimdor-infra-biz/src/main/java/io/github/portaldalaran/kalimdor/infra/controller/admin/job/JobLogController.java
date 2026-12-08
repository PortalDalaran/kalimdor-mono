package io.github.portaldalaran.kalimdor.infra.controller.admin.job;


import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.core.utils.PageResultUtils;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.infra.controller.admin.job.vo.log.JobLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.job.vo.log.JobLogRespVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.job.JobLogDO;
import io.github.portaldalaran.kalimdor.infra.service.job.JobLogService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;


/**
 * 管理后台-定时任务日志
 */
@RestController
@RequestMapping("/infra/job-log")
@Validated
public class JobLogController {

    public static final String MODULE_NAME = "定时任务日志";
    @Resource
    private JobLogService jobLogService;

    /**
     * 获得定时任务日志
     *
     * @param id 编号
     * @return 定时任务日志
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('infra:job:query')")
    @AccessLog(operateType = MethodEnum.GET, operateModule = MODULE_NAME)
    public CommonResult<JobLogRespVO> getJobLog(@RequestParam("id") Long id) {
        JobLogDO jobLog = jobLogService.getJobLog(id);
        return success(BeanUtils.toBean(jobLog, JobLogRespVO.class));
    }

    /**
     * 获得定时任务日志分页
     *
     * @param pageVO 分页查询参数
     * @return 定时任务日志分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('infra:job:query')")
    @AccessLog(operateType = MethodEnum.PAGE, operateModule = MODULE_NAME)
    public CommonResult<PageResult<JobLogRespVO>> getJobLogPage(@Valid JobLogPageReqVO pageVO) {
        PageResult<JobLogDO> pageResult = jobLogService.getJobLogPage(pageVO);
        return success(PageResultUtils.toBean(pageResult, JobLogRespVO.class));
    }

    /**
     * 导出定时任务日志 Excel
     *
     * @param exportReqVO 分页查询参数
     * @param response
     * @throws IOException
     */
    @GetMapping("/export-excel")
    @PreAuthorize("@ss.hasPermission('infra:job:export')")
    @AccessLog(operateType = MethodEnum.EXPORT_EXCEL, operateModule = MODULE_NAME)
    public void exportJobLogExcel(@Valid JobLogPageReqVO exportReqVO,
                                  HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<JobLogDO> list = jobLogService.getJobLogPage(exportReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "任务日志.xls", "数据", JobLogRespVO.class,
                BeanUtils.toBean(list, JobLogRespVO.class));
    }

}