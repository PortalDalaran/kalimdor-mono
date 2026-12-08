package io.github.portaldalaran.kalimdor.infra.controller.admin.area;

import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.*;
import io.github.portaldalaran.kalimdor.infra.convert.area.AreaDistrictConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaDistrictDO;
import io.github.portaldalaran.kalimdor.infra.service.area.AreaDistrictService;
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
 * 行政区划
 *
 * @author aohee@163.com
 *
 */
@RestController
@RequestMapping("/infra/area-district")
@Validated
public class AreaDistrictController {

    private static final String MODULE_NAME = "行政区划";

    @Resource
    private AreaDistrictService<AreaDistrictDO> areaDistrictService;

    /**
     * 创建行政区划
     *
     * @param createReqVO AreaDistrictCreateReqVO
     * @return CommonResult<Long> 返回ID
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('infra:area-district:create')")
    @AccessLog(operateModule = MODULE_NAME, operateType = CREATE)
    public CommonResult<Long> create(@Valid @RequestBody AreaDistrictCreateReqVO createReqVO) {
        return success(areaDistrictService.create(createReqVO));
    }


    /**
     * 更新行政区划
     *
     * @param updateReqVO AreaDistrictUpdateReqVO
     * @return CommonResult<Boolean> 成功/失败
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('infra:area-district:update')")
    @AccessLog(operateModule = MODULE_NAME, operateType = UPDATE)
    public CommonResult<Boolean> update(@Valid @RequestBody AreaDistrictUpdateReqVO updateReqVO) {
        areaDistrictService.update(updateReqVO);
        return success(true);
    }


    /**
     * 删除行政区划
     * 根据ID逻辑删除对象
     *
     * @param id 编号 Long
     * @return CommonResult<Boolean> 成功/失败
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('infra:area-district:delete')")
    @AccessLog(operateModule = MODULE_NAME, operateType = DELETE)
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        areaDistrictService.delete(id);
        return success(true);
    }

    /**
     * 批量删除行政区划
     * 根据ID列表逻辑删除对象
     *
     * @param ids 编号列表 Long
     * @return CommonResult<Boolean> 成功/失败
     */
    @DeleteMapping("/deleteBatch")
    @PreAuthorize("@ss.hasPermission('infra:area-district:delete')")
    @AccessLog(operateModule = MODULE_NAME, operateType = DELETE_BATCH)
    public CommonResult<Boolean> deleteBatch(@RequestParam List<Long> ids) {
        return success(areaDistrictService.deleteBatch(ids));
    }

    /**
     * 获得行政区划详情
     *
     * @param id 编号 Long
     * @return CommonResult<AreaDistrictDetailRespVO> 详情响应VO
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasAnyPermissions('infra:area-district:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = GET)
    public CommonResult<AreaDistrictDetailRespVO> get(@RequestParam("id") Long id) {
        AreaDistrictDO areaDistrict = areaDistrictService.get(id);
        return success(AreaDistrictConvert.INSTANCE.convertDetail(areaDistrict));
    }

    /**
     * 行政区划列表
     * 根据查询条件筛选列表值，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param queryReqVO 查询条件 AreaDistrictQueryReqVO
     * @return CommonResult<List<AreaDistrictListRespVO>> 列表响应VO
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasAnyPermissions('infra:area-district:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = LIST)
    public CommonResult<List<AreaDistrictListRespVO>> getList(@RequestQueryParam AreaDistrictQueryReqVO queryReqVO) {
        List<AreaDistrictDO> list = areaDistrictService.getList(queryReqVO);
        return success(AreaDistrictConvert.INSTANCE.convertList(list));
    }


    /**
     * 行政区划列表
     * 根据查询条件筛选列表值，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param queryReqVO 查询条件 AreaDistrictQueryReqVO
     * @return CommonResult<List<AreaDistrictSimpleRespVO>> 列表响应VO
     */
    @GetMapping("/simple-list")
    @PreAuthorize("@ss.hasAnyPermissions('infra:area-district:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = LIST_SIMPLE)
    public CommonResult<List<AreaDistrictSimpleRespVO>> getSimpleList(@RequestQueryParam AreaDistrictQueryReqVO queryReqVO) {
        List<AreaDistrictDO> list = areaDistrictService.getList(queryReqVO);
        return success(AreaDistrictConvert.INSTANCE.convertSimpleList(list));
    }

    /**
     * 行政区划分页
     * 根据查询条件分布查询，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param pageVO 查询条件 AreaDistrictPageReqVO
     * @return CommonResult<PageResult<AreaDistrictListRespVO>> 列表响应VO
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasAnyPermissions('infra:area-district:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = PAGE)
    public CommonResult<PageResult<AreaDistrictListRespVO>> page(@RequestQueryParam AreaDistrictPageReqVO pageVO) {
        PageResult<AreaDistrictDO> pageResult = areaDistrictService.page(pageVO);
        return success(AreaDistrictConvert.INSTANCE.convertPage(pageResult));
    }


}