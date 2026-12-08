package io.github.portaldalaran.kalimdor.system.controller.admin.tenant;

import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.tenant.TenantPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.tenant.TenantRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.tenant.TenantSaveReqVO;
import io.github.portaldalaran.kalimdor.system.convert.tenant.TenantConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.tenant.TenantDO;
import io.github.portaldalaran.kalimdor.system.service.tenant.TenantService;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-租户
 */
@RestController
@RequestMapping("/system/tenant")
public class TenantController {

    @Resource
    private TenantService tenantService;

    /**
     * 使用租户名获得租户编号
     *
     * @param name 租户名
     * @apiNote 必填, 登录界面根据用户的租户名获得租户编号
     */
    @GetMapping("/get-id-by-name")
    @PermitAll
    public CommonResult<Long> getTenantIdByName(@RequestParam("name") String name) {
        TenantDO tenant = tenantService.getTenantByName(name);
        return success(tenant != null ? tenant.getId() : null);
    }

    /**
     * 获取租户精简信息列表
     *
     * @apiNote 只包含被开启的租户, 用于【首页】功能的选择租户选项
     */
    @GetMapping({"simple-list"})
    @PermitAll
    public CommonResult<List<TenantRespVO>> getTenantSimpleList() {
        List<TenantDO> list = tenantService.getTenantListByStatus(CommonStatusEnum.ENABLE.getCode());
        return success(CollectionUtils.convertList(list, tenantDO ->
                new TenantRespVO().setId(tenantDO.getId()).setName(tenantDO.getName())));
    }

    /**
     * 使用域名获得租户信息
     *
     * @param website 域名
     * @apiNote 必填, 登录界面根据用户的域名获得租户信息
     */
    @GetMapping("/get-by-website")
    @PermitAll
    public CommonResult<TenantRespVO> getTenantByWebsite(@RequestParam("website") String website) {
        TenantDO tenant = tenantService.getTenantByWebsite(website);
        if (tenant == null || CommonStatusEnum.isDisable(tenant.getStatus())) {
            return success(null);
        }
        return success(new TenantRespVO().setId(tenant.getId()).setName(tenant.getName()));
    }

    /**
     * 创建租户
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:tenant:create')")
    public CommonResult<Long> createTenant(@Valid @RequestBody TenantSaveReqVO createReqVO) {
        return success(tenantService.createTenant(createReqVO));
    }

    /**
     * 更新租户
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:tenant:update')")
    public CommonResult<Boolean> updateTenant(@Valid @RequestBody TenantSaveReqVO updateReqVO) {
        tenantService.updateTenant(updateReqVO);
        return success(true);
    }

    /**
     * 删除租户
     *
     * @param id 编号
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:tenant:delete')")
    public CommonResult<Boolean> deleteTenant(@RequestParam("id") Long id) {
        tenantService.deleteTenant(id);
        return success(true);
    }

    /**
     * 获得租户
     *
     * @param id 编号
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('system:tenant:query')")
    public CommonResult<TenantRespVO> getTenant(@RequestParam("id") Long id) {
        TenantDO tenant = tenantService.getTenant(id);
        TenantRespVO respVO = TenantConvert.INSTANCE.convertResp(tenant);
        return success(respVO);
    }

    /**
     * 获得租户分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:tenant:query')")
    public CommonResult<PageResult<TenantRespVO>> getTenantPage(@Valid TenantPageReqVO pageVO) {
        PageResult<TenantDO> pageResult = tenantService.getTenantPage(pageVO);
        PageResult<TenantRespVO> result = TenantConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 导出租户Excel
     */
    @GetMapping("/export-excel")
    @PreAuthorize("@ss.hasPermission('system:tenant:export')")
    public void exportTenantExcel(@Valid TenantPageReqVO exportReqVO, HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<TenantDO> list = tenantService.getTenantPage(exportReqVO).getList();
        List<TenantRespVO> result = TenantConvert.INSTANCE.convertListRespVO(list);
        // 导出 Excel
        ExcelUtils.write(response, "租户.xls", "数据", TenantRespVO.class, result);
    }
}
