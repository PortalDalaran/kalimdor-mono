package io.github.portaldalaran.kalimdor.infra.controller.admin.config;

import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging.*;
import io.github.portaldalaran.kalimdor.infra.convert.config.ConfigPagingConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigPagingDO;
import io.github.portaldalaran.kalimdor.infra.enums.config.ConfigTypeEnum;
import io.github.portaldalaran.kalimdor.infra.service.config.ConfigPagingService;
import io.github.portaldalaran.taming.annotation.RequestQueryParam;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum.*;
import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;


/**
 *
 * 分页查询配置
 *
 * @author aohee@163.com
 *
 */
@RestController
@RequestMapping("/infra/config-paging")
@Validated
public class ConfigPagingController {

    private static final String MODULE_NAME = "分页查询配置";

    @Resource
    private ConfigPagingService<ConfigPagingDO> configPagingService;

    /**
     * 创建分页查询配置
     *
     * @param createReqVO ConfigPagingCreateReqVO
     * @return CommonResult<Long> 返回ID
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-paging:create', 'infra:config-paging:config')")
    @AccessLog(operateModule = MODULE_NAME, operateType = CREATE)
    public CommonResult<Long> create(@Valid @RequestBody ConfigPagingCreateReqVO createReqVO) {
        return success(configPagingService.create(createReqVO));
    }


    /**
     * 更新分页查询配置
     *
     * @param updateReqVO ConfigPagingUpdateReqVO
     * @return CommonResult<Boolean> 成功/失败
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-paging:update', 'infra:config-paging:config')")
    @AccessLog(operateModule = MODULE_NAME, operateType = UPDATE)
    public CommonResult<Boolean> update(@Valid @RequestBody ConfigPagingUpdateReqVO updateReqVO) {
        configPagingService.update(updateReqVO);
        return success(true);
    }

    /**
     * 更新分页查询配置
     *
     * @param saveReqVO ConfigPagingSaveReqVO
     * @return CommonResult<Boolean> 成功/失败
     */
    @PutMapping("/save-custom")
    @PreAuthorize("@ss.hasAnyPermissions('common:config')")
    @AccessLog(operateModule = MODULE_NAME, operateType = UPDATE)
    public CommonResult<Boolean> saveCustom(@Valid @RequestBody ConfigPagingSaveReqVO saveReqVO) {
        saveReqVO.setType(ConfigTypeEnum.CUSTOM.code());
        configPagingService.saveCustom(saveReqVO);
        return success(true);
    }

    /**
     * 删除分页查询配置
     * 根据ID逻辑删除对象
     *
     * @param id 编号 Long
     * @return CommonResult<Boolean> 成功/失败
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('infra:config-paging:delete')")
    @AccessLog(operateModule = MODULE_NAME, operateType = DELETE)
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        configPagingService.delete(id);
        return success(true);
    }

    /**
     * 批量删除分页查询配置
     * 根据ID列表逻辑删除对象
     *
     * @param ids 编号列表 Long
     * @return CommonResult<Boolean> 成功/失败
     */
    @DeleteMapping("/deleteBatch")
    @PreAuthorize("@ss.hasPermission('infra:config-paging:delete')")
    @AccessLog(operateModule = MODULE_NAME, operateType = DELETE_BATCH)
    public CommonResult<Boolean> deleteBatch(@RequestParam List<Long> ids) {
        return success(configPagingService.deleteBatch(ids));
    }

    /**
     * 获得分页查询配置详情
     *
     * @param id 编号 Long
     * @return CommonResult<ConfigPagingDetailRespVO> 详情响应VO
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-paging:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = GET)
    public CommonResult<ConfigPagingDetailRespVO> get(@RequestParam("id") Long id) {
        ConfigPagingDO configPaging = configPagingService.get(id);
        return success(ConfigPagingConvert.INSTANCE.convertDetail(configPaging));
    }

    /**
     * 分页查询配置列表
     * 根据查询条件筛选列表值，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param queryReqVO 查询条件 ConfigPagingQueryReqVO
     * @return CommonResult<List<ConfigPagingRespVO>> 列表响应VO
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-paging:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = LIST)
    public CommonResult<List<ConfigPagingRespVO>> getList(@RequestQueryParam ConfigPagingQueryReqVO queryReqVO) {
        List<ConfigPagingDO> list = configPagingService.getList(queryReqVO);
        return success(ConfigPagingConvert.INSTANCE.convertList(list));
    }


    /**
     * 分页查询配置列表
     * 根据查询条件筛选列表值，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param queryReqVO 查询条件 ConfigPagingQueryReqVO
     * @return CommonResult<List<ConfigPagingRespVO>> 列表响应VO
     */
    @GetMapping("/simple-list")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-paging:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = LIST_SIMPLE)
    public CommonResult<List<ConfigPagingRespVO>> getSimpleList(@RequestQueryParam ConfigPagingQueryReqVO queryReqVO) {
        List<ConfigPagingDO> list = configPagingService.getList(queryReqVO);
        return success(ConfigPagingConvert.INSTANCE.convertList(list));
    }

    /**
     * 分页查询配置分页
     * 根据查询条件分布查询，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param pageVO 查询条件 ConfigPagingPageReqVO
     * @return CommonResult<PageResult<ConfigPagingRespVO>> 列表响应VO
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasAnyPermissions('infra:config-paging:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = PAGE)
    public CommonResult<PageResult<ConfigPagingRespVO>> page(@RequestQueryParam ConfigPagingPageReqVO pageVO) {
        PageResult<ConfigPagingDO> pageResult = configPagingService.page(pageVO);
        return success(ConfigPagingConvert.INSTANCE.convertPage(pageResult));
    }
}