package io.github.portaldalaran.kalimdor.infra.controller.admin.job;


import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.core.utils.PageResultUtils;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.framework.job.core.util.CronUtils;
import io.github.portaldalaran.kalimdor.infra.controller.admin.job.vo.job.JobPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.job.vo.job.JobRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.job.vo.job.JobSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.job.JobDO;
import io.github.portaldalaran.kalimdor.infra.service.job.JobService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.quartz.SchedulerException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-定时任务
 */
@RestController
@RequestMapping("/infra/job")
@Validated
public class JobController {

    public static final String MODULE_NAME = "定时任务";
    @Resource
    private JobService jobService;

    /**
     * 创建定时任务
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @throws SchedulerException
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('infra:job:create')")
    @AccessLog(operateType = MethodEnum.CREATE, operateModule = MODULE_NAME)
    public CommonResult<Long> createJob(@Valid @RequestBody JobSaveReqVO createReqVO)
            throws SchedulerException {
        return success(jobService.createJob(createReqVO));
    }

    /**
     * 更新定时任务
     *
     * @param updateReqVO 更新信息
     * @return 是否成功
     * @throws SchedulerException
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('infra:job:update')")
    @AccessLog(operateType = MethodEnum.UPDATE, operateModule = MODULE_NAME)
    public CommonResult<Boolean> updateJob(@Valid @RequestBody JobSaveReqVO updateReqVO)
            throws SchedulerException {
        jobService.updateJob(updateReqVO);
        return success(true);
    }

    /**
     * 更新定时任务的状态
     *
     * @param id     任务编号
     * @param status 状态
     * @return 是否成功
     * @throws SchedulerException
     */
    @PutMapping("/update-status")
    @PreAuthorize("@ss.hasPermission('infra:job:update')")
    @AccessLog(operateType = MethodEnum.UPDATE, operateModule = MODULE_NAME)
    public CommonResult<Boolean> updateJobStatus(@RequestParam(value = "id") Long id, @RequestParam("status") Integer status)
            throws SchedulerException {
        jobService.updateJobStatus(id, status);
        return success(true);
    }

    /**
     * 删除定时任务
     *
     * @param id 任务编号
     * @return 是否成功
     * @throws SchedulerException
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('infra:job:delete')")
    @AccessLog(operateType = MethodEnum.DELETE, operateModule = MODULE_NAME)
    public CommonResult<Boolean> deleteJob(@RequestParam("id") Long id)
            throws SchedulerException {
        jobService.deleteJob(id);
        return success(true);
    }

    /**
     * 批量删除定时任务
     *
     * @param ids 编号列表
     * @return 是否成功
     * @throws SchedulerException
     */
    @DeleteMapping("/delete-list")
    @PreAuthorize("@ss.hasPermission('infra:job:delete')")
    @AccessLog(operateType = MethodEnum.DELETE_BATCH, operateModule = MODULE_NAME)
    public CommonResult<Boolean> deleteJobList(@RequestParam("ids") List<Long> ids)
            throws SchedulerException {
        jobService.deleteJobList(ids);
        return success(true);
    }

    /**
     * 触发定时任务
     *
     * @param id 任务编号
     * @return 是否成功
     * @throws SchedulerException
     */
    @PutMapping("/trigger")
    @PreAuthorize("@ss.hasPermission('infra:job:trigger')")
    @AccessLog(operateType = MethodEnum.TRIGGER, operateModule = MODULE_NAME)
    public CommonResult<Boolean> triggerJob(@RequestParam("id") Long id) throws SchedulerException {
        jobService.triggerJob(id);
        return success(true);
    }

    /**
     * 同步定时任务
     *
     * @return 是否成功
     * @throws SchedulerException
     */
    @PostMapping("/sync")
    @PreAuthorize("@ss.hasPermission('infra:job:create')")
    @AccessLog(operateType = MethodEnum.SYNC, operateModule = MODULE_NAME)
    public CommonResult<Boolean> syncJob() throws SchedulerException {
        jobService.syncJob();
        return success(true);
    }

    /**
     * 获得定时任务
     *
     * @param id 编号
     * @return 定时任务
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('infra:job:query')")
    @AccessLog(operateType = MethodEnum.GET, operateModule = MODULE_NAME)
    public CommonResult<JobRespVO> getJob(@RequestParam("id") Long id) {
        JobDO job = jobService.getJob(id);
        return success(BeanUtils.toBean(job, JobRespVO.class));
    }

    /**
     * 获得定时任务分页
     *
     * @param pageVO 分页查询
     * @return 定时任务分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('infra:job:query')")
    @AccessLog(operateType = MethodEnum.PAGE, operateModule = MODULE_NAME)
    public CommonResult<PageResult<JobRespVO>> getJobPage(@Valid JobPageReqVO pageVO) {
        PageResult<JobDO> pageResult = jobService.getJobPage(pageVO);
        return success(PageResultUtils.toBean(pageResult, JobRespVO.class));
    }

    /**
     * 导出定时任务 Excel
     *
     * @param exportReqVO 导出查询
     * @param response    HTTP 响应
     * @throws IOException
     */
    @GetMapping("/export-excel")
    @AccessLog(operateType = MethodEnum.EXPORT_EXCEL, operateModule = MODULE_NAME)
    public void exportJobExcel(@Valid JobPageReqVO exportReqVO,
                               HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<JobDO> list = jobService.getJobPage(exportReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "定时任务.xls", "数据", JobRespVO.class,
                BeanUtils.toBean(list, JobRespVO.class));
    }

    /**
     * 获得定时任务的下 n 次执行时间
     *
     * @param id    编号
     * @param count 数量
     * @return 定时任务的下 n 次执行时间
     */
    @GetMapping("/get_next_times")
    @PreAuthorize("@ss.hasPermission('infra:job:query')")
    @AccessLog(operateType = MethodEnum.LIST, operateModule = MODULE_NAME)
    public CommonResult<List<LocalDateTime>> getJobNextTimes(
            @RequestParam("id") Long id,
            @RequestParam(value = "count", required = false, defaultValue = "5") Integer count) {
        JobDO job = jobService.getJob(id);
        if (job == null) {
            return success(Collections.emptyList());
        }
        return success(CronUtils.getNextTimes(job.getCronExpression(), count));
    }

}
