package io.github.portaldalaran.kalimdor.infra.controller.admin.area;

import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.*;
import io.github.portaldalaran.kalimdor.infra.convert.area.AreaStreetConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaStreetDO;
import io.github.portaldalaran.kalimdor.infra.service.area.AreaStreetService;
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
 * 街道社区
 *
 * @author aohee@163.com
 *
 */
@RestController
@RequestMapping("/infra/area-street")
@Validated
public class AreaStreetController {

    private static final String MODULE_NAME = "街道社区";

    @Resource
    private AreaStreetService<AreaStreetDO> areaStreetService;

    /**
     * 创建街道社区
     *
     * @param createReqVO AreaStreetCreateReqVO
     * @return CommonResult<Long> 返回ID
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('infra:area-street:create')")
    @AccessLog(operateModule = MODULE_NAME, operateType = CREATE)
    public CommonResult<Long> create(@Valid @RequestBody AreaStreetCreateReqVO createReqVO) {
        return success(areaStreetService.create(createReqVO));
    }


    /**
     * 更新街道社区
     *
     * @param updateReqVO AreaStreetUpdateReqVO
     * @return CommonResult<Boolean> 成功/失败
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('infra:area-street:update')")
    @AccessLog(operateModule = MODULE_NAME, operateType = UPDATE)
    public CommonResult<Boolean> update(@Valid @RequestBody AreaStreetUpdateReqVO updateReqVO) {
        areaStreetService.update(updateReqVO);
        return success(true);
    }


    /**
     * 删除街道社区
     * 根据ID逻辑删除对象
     *
     * @param id 编号 Long
     * @return CommonResult<Boolean> 成功/失败
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('infra:area-street:delete')")
    @AccessLog(operateModule = MODULE_NAME, operateType = DELETE)
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        areaStreetService.delete(id);
        return success(true);
    }

    /**
     * 批量删除街道社区
     * 根据ID列表逻辑删除对象
     *
     * @param ids 编号列表 Long
     * @return CommonResult<Boolean> 成功/失败
     */
    @DeleteMapping("/deleteBatch")
    @PreAuthorize("@ss.hasPermission('infra:area-street:delete')")
    @AccessLog(operateModule = MODULE_NAME, operateType = DELETE_BATCH)
    public CommonResult<Boolean> deleteBatch(@RequestParam List<Long> ids) {
        return success(areaStreetService.deleteBatch(ids));
    }

    /**
     * 获得街道社区详情
     *
     * @param id 编号 Long
     * @return CommonResult<AreaStreetDetailRespVO> 详情响应VO
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasAnyPermissions('infra:area-street:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = GET)
    public CommonResult<AreaStreetDetailRespVO> get(@RequestParam("id") Long id) {
        AreaStreetDO areaStreet = areaStreetService.get(id);
        return success(AreaStreetConvert.INSTANCE.convertDetail(areaStreet));
    }

    /**
     * 街道社区列表
     * 根据查询条件筛选列表值，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param queryReqVO 查询条件 AreaStreetQueryReqVO
     * @return CommonResult<List<AreaStreetListRespVO>> 列表响应VO
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasAnyPermissions('infra:area-street:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = LIST)
    public CommonResult<List<AreaStreetListRespVO>> getList(@RequestQueryParam AreaStreetQueryReqVO queryReqVO) {
        List<AreaStreetDO> list = areaStreetService.getList(queryReqVO);
        return success(AreaStreetConvert.INSTANCE.convertList(list));
    }


    /**
     * 街道社区列表
     * 根据查询条件筛选列表值，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param queryReqVO 查询条件 AreaStreetQueryReqVO
     * @return CommonResult<List<AreaStreetSimpleRespVO>> 列表响应VO
     */
    @GetMapping("/simple-list")
    @PreAuthorize("@ss.hasAnyPermissions('infra:area-street:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = LIST_SIMPLE)
    public CommonResult<List<AreaStreetSimpleRespVO>> getSimpleList(@RequestQueryParam AreaStreetQueryReqVO queryReqVO) {
        List<AreaStreetDO> list = areaStreetService.getList(queryReqVO);
        return success(AreaStreetConvert.INSTANCE.convertSimpleList(list));
    }

    /**
     * 街道社区分页
     * 根据查询条件分布查询，查询条件以RequestVO为基准，可以使用talons查询组装器扩展
     *
     * @param pageVO 查询条件 AreaStreetPageReqVO
     * @return CommonResult<PageResult<AreaStreetListRespVO>> 列表响应VO
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasAnyPermissions('infra:area-street:query', 'common:query')")
    @AccessLog(operateModule = MODULE_NAME, operateType = PAGE)
    public CommonResult<PageResult<AreaStreetListRespVO>> page(@RequestQueryParam AreaStreetPageReqVO pageVO) {
        PageResult<AreaStreetDO> pageResult = areaStreetService.page(pageVO);
        return success(AreaStreetConvert.INSTANCE.convertPage(pageResult));
    }


}