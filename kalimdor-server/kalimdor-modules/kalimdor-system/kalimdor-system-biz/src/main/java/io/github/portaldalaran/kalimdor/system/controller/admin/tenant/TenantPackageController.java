package io.github.portaldalaran.kalimdor.system.controller.admin.tenant;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages.TenantPackagePageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages.TenantPackageRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages.TenantPackageSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.packages.TenantPackageSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.convert.tenant.TenantPackageConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.tenant.TenantPackageDO;
import io.github.portaldalaran.kalimdor.system.service.tenant.TenantPackageService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-租户套餐
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/tenant-package")
@Validated
public class TenantPackageController {

    @Resource
    private TenantPackageService tenantPackageService;

    /**
     * 创建租户套餐
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:create')")
    public CommonResult<Long> createTenantPackage(@Valid @RequestBody TenantPackageSaveReqVO createReqVO) {
        return success(tenantPackageService.createTenantPackage(createReqVO));
    }

    /**
     * 更新租户套餐
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:update')")
    public CommonResult<Boolean> updateTenantPackage(@Valid @RequestBody TenantPackageSaveReqVO updateReqVO) {
        tenantPackageService.updateTenantPackage(updateReqVO);
        return success(true);
    }

    /**
     * 删除租户套餐
     *
     * @param id 编号
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:delete')")
    public CommonResult<Boolean> deleteTenantPackage(@RequestParam("id") Long id) {
        tenantPackageService.deleteTenantPackage(id);
        return success(true);
    }

    /**
     * 批量删除租户套餐
     *
     * @param ids 编号列表
     * @apiNote 必填
     */
    @DeleteMapping("/delete-list")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:delete')")
    public CommonResult<Boolean> deleteTenantPackageList(@RequestParam("ids") List<Long> ids) {
        tenantPackageService.deleteTenantPackageList(ids);
        return success(true);
    }

    /**
     * 获得租户套餐
     *
     * @param id 编号
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:query')")
    public CommonResult<TenantPackageRespVO> getTenantPackage(@RequestParam("id") Long id) {
        TenantPackageDO tenantPackage = tenantPackageService.getTenantPackage(id);
        TenantPackageRespVO respVO = TenantPackageConvert.INSTANCE.convertResp(tenantPackage);
        return success(respVO);
    }

    /**
     * 获得租户套餐分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:query')")
    public CommonResult<PageResult<TenantPackageRespVO>> getTenantPackagePage(@Valid TenantPackagePageReqVO pageVO) {
        PageResult<TenantPackageDO> pageResult = tenantPackageService.getTenantPackagePage(pageVO);
        PageResult<TenantPackageRespVO> result = TenantPackageConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 获取租户套餐精简信息列表
     *
     * @apiNote 只包含被开启的租户套餐, 主要用于前端的下拉选项
     */
    @GetMapping({"/get-simple-list", "simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('system:tenant-package:query','common:query')")
    public CommonResult<List<TenantPackageSimpleRespVO>> getTenantPackageList() {
        List<TenantPackageDO> list = tenantPackageService.getTenantPackageListByStatus(CommonStatusEnum.ENABLE.getCode());
        List<TenantPackageSimpleRespVO> result = TenantPackageConvert.INSTANCE.convertListSimpleRespVO(list);
        return success(result);
    }
}
