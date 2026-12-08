package io.github.portaldalaran.kalimdor.infra.controller.admin.config;

import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.framework.fio.excel.vo.ImportExcelRespVO;
import io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter.*;
import io.github.portaldalaran.kalimdor.infra.convert.config.ConfigParameterConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigParameterDO;
import io.github.portaldalaran.kalimdor.infra.service.config.ConfigParameterService;
import io.github.portaldalaran.taming.annotation.RequestQueryParam;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum.*;
import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;
import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;


/**
 *
 * 参数配置
 *
 * @author admin
 *
 */
@RestController
@RequestMapping("/infra/config-parameter")
@Validated
public class ConfigParameterController {

    private static final String MODULE_NAME = "参数配置";

    @Resource
    private ConfigParameterService<ConfigParameterDO> configParameterService;

    /**
     * 创建参数配置
     *
     * @param createReqVO ConfigParameterCreateReqVO
     * @return CommonResult<Long> 返回ID
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('infra:config-parameter:create')")
    @AccessLog(operateModule = MODULE_NAME, operateType = CREATE)
    public CommonResult<Long> create(@Valid @RequestBody ConfigParameterCreateReqVO createReqVO) {
        return success(configParameterService.create(createReqVO));
    }


    /**
     * 更新参数配置
     *
     * @param updateReqVO ConfigParameterUpdateReqVO
     * @return CommonResult<Boolean> 成功/失败
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('infra:config-parameter:update')")
    @AccessLog(operateModule = MODULE_NAME, operateType = UPDATE)
    public CommonResult<Boolean> update(@Valid @RequestBody ConfigParameterUpdateReqVO updateReqVO) {
        configParameterService.update(updateReqVO);
        return success(true);
    }


    /**
     * 删除参数配置
     * 根据ID逻辑删除对象
     *
     * @param id 编号 Long
     * @return CommonResult<Boolean> 成功/失败
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('infra:config-parameter:delete')")
    @AccessLog(operateModule = MODULE_NAME, operateType = DELETE)
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        configParameterService.delete(id);
        return success(true);
    }

    /**
     * 批量删除参数配置
     * 根据ID列表逻辑删除对象
     *
     * @param ids 编号列表 Long
     * @return CommonResult<Boolean> 成功/失败
     */
    @DeleteMapping("/deleteBatch")
    @PreAuthorize("@ss.hasPermission('infra:config-parameter:delete')")
    @AccessLog(operateModule = MODULE_NAME, operateType = DELETE_BATCH)
    public CommonResult<Boolean> deleteBatch(@RequestParam List<Long> ids) {
        return success(configParameterService.deleteBatch(ids));
    }

    /**
     * 获得参数配置详情
     *
     * @param id 编号 Long
     * @return CommonResult<ConfigParameterDetailRespVO> 详情响应VO
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-parameter:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = GET)
    public CommonResult<ConfigParameterDetailRespVO> get(@RequestParam("id") Long id) {
        ConfigParameterDO configParameter = configParameterService.get(id);
        return success(ConfigParameterConvert.INSTANCE.convertDetail(configParameter));
    }

    /**
     * 获得参数配置详情
     *
     * @param key 参数键
     * @return 参数值
     */
    @GetMapping("/get-config-by-key")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-parameter:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = GET)
    public CommonResult<String> getConfigByKey(@RequestParam("key") String key) {
        ConfigParameterDO config = configParameterService.getConfigByKey(key);
        if (config == null) {
            return success(null);
        }
        if (!config.getVisible()) {
            throw exception(ErrorCodeConstants.CONFIG_GET_VALUE_ERROR_IF_VISIBLE);
        }
        return success(config.getValue());
    }


    /**
     * 参数配置列表
     * 根据查询条件筛选列表值，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param queryReqVO 查询条件 ConfigParameterQueryReqVO
     * @return CommonResult<List<ConfigParameterRespVO>> 列表响应VO
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-parameter:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = LIST)
    public CommonResult<List<ConfigParameterRespVO>> getList(@RequestQueryParam ConfigParameterQueryReqVO queryReqVO) {
        List<ConfigParameterDO> list = configParameterService.getList(queryReqVO);
        return success(ConfigParameterConvert.INSTANCE.convertList(list));
    }


    /**
     * 参数配置列表
     * 根据查询条件筛选列表值，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param queryReqVO 查询条件 ConfigParameterQueryReqVO
     * @return CommonResult<List<ConfigParameterRespVO>> 列表响应VO
     */
    @GetMapping("/simple-list")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-parameter:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = LIST_SIMPLE)
    public CommonResult<List<ConfigParameterRespVO>> getSimpleList(@RequestQueryParam ConfigParameterQueryReqVO queryReqVO) {
        List<ConfigParameterDO> list = configParameterService.getList(queryReqVO);
        return success(ConfigParameterConvert.INSTANCE.convertList(list));
    }

    /**
     * 参数配置分页
     * 根据查询条件分布查询，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param pageVO 查询条件 ConfigParameterPageReqVO
     * @return CommonResult<PageResult<ConfigParameterRespVO>> 列表响应VO
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-parameter:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = PAGE)
    public CommonResult<PageResult<ConfigParameterRespVO>> page(@RequestQueryParam ConfigParameterPageReqVO pageVO) {
        PageResult<ConfigParameterDO> pageResult = configParameterService.page(pageVO);
        return success(ConfigParameterConvert.INSTANCE.convertPage(pageResult));
    }

    /**
     * 导出参数配置Excel
     * 根据查询条件分布导出指定列(可设置只导出或者排除哪些列)的excel，查询条件以RequestVO为基准，可以使用talons查询组装器扩展。完成后直接返回文件流。
     *
     * @param queryReqVO 查询条件 ConfigParameterExportReqVO
     * @download
     */
    @GetMapping("/export-excel")
    @PreAuthorize("@ss.hasPermission('infra:config-parameter:export')")
    @AccessLog(operateModule = MODULE_NAME, operateType = EXPORT_EXCEL)
    public void exportExcel(@RequestQueryParam ConfigParameterExportReqVO queryReqVO, HttpServletResponse response) throws IOException {
        List<ConfigParameterDO> list = configParameterService.getList(queryReqVO);
        // 导出 Excel
        List<ConfigParameterExcelVO> datas = ConfigParameterConvert.INSTANCE.convertExportExcel(list);
        ExcelUtils.write(response, ExcelUtils.getFileName(queryReqVO.getExportFileName(), "参数配置", "xlsx"), queryReqVO.getExportSheetName(),
                ConfigParameterExcelVO.class, datas,
                queryReqVO.getExportExcludeColumns(), queryReqVO.getExportIncludeColumns());
    }


    /**
     * 导入参数配置模版下载
     *
     * @download
     */
    @GetMapping("/import-excel-template")
    @PreAuthorize("@ss.hasPermission('infra:config-parameter:import')")
    @AccessLog(operateModule = MODULE_NAME, operateType = EXCEL_IMPORT)
    public void importExcelTemplate(HttpServletResponse response) throws IOException {
        // 导出 Excel
        ExcelUtils.write(response, "参数配置-导入模版.xls", "sheet1", ConfigParameterExcelVO.class, new ArrayList<>());
    }

    /**
     * 导入参数配置Excel
     * 执行完导入后，返回创建成功/更新成功/导入失败的列表
     *
     * @param file 导入的excel文件 MultipartFile
     * @param mode 数据处理模式
     * @return CommonResult<ImportExcelRespVO> 导入响应VO
     */
    @PostMapping("/import-excel")
    @PreAuthorize("@ss.hasPermission('infra:config-parameter:import')")
    @AccessLog(operateModule = MODULE_NAME, operateType = EXCEL_IMPORT)
    public CommonResult<ImportExcelRespVO> importExcel(@RequestParam("file") MultipartFile file, @RequestParam(value = "mode", defaultValue = "auto") String mode) {
        List<ConfigParameterExcelVO> list = ExcelUtils.read(file, ConfigParameterExcelVO.class);
        return success(configParameterService.importExcel(list, mode));
    }
}