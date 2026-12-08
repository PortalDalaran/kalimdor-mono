package io.github.portaldalaran.kalimdor.infra.controller.admin.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.log.SmsLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.log.SmsLogRespVO;
import io.github.portaldalaran.kalimdor.infra.convert.sms.SmsLogConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsLogDO;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsLogService;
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
 * 管理后台 - 短信日志
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/infra/sms-log")
@Validated
public class SmsLogController {

    @Resource
    private SmsLogService smsLogService;

    /**
     * 获得短信日志分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('infra:sms-log:query')")
    public CommonResult<PageResult<SmsLogRespVO>> getSmsLogPage(@Valid SmsLogPageReqVO pageReqVO) {
        PageResult<SmsLogDO> pageResult = smsLogService.getSmsLogPage(pageReqVO);
        PageResult<SmsLogRespVO> result = SmsLogConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 导出短信日志Excel
     */
    @GetMapping("/export-excel")
    @PreAuthorize("@ss.hasPermission('infra:sms-log:export')")
    public void exportSmsLogExcel(@Valid SmsLogPageReqVO exportReqVO,
                                  HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SmsLogDO> list = smsLogService.getSmsLogPage(exportReqVO).getList();
        List<SmsLogRespVO> result = SmsLogConvert.INSTANCE.convertListRespVO(list);
        // 导出 Excel
        ExcelUtils.write(response, "短信日志.xls", "数据", SmsLogRespVO.class, result);
    }
}
