package io.github.portaldalaran.kalimdor.system.controller.admin.permission;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RolePageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RoleRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RoleSaveReqVO;
import io.github.portaldalaran.kalimdor.system.convert.permission.RoleConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.RoleDO;
import io.github.portaldalaran.kalimdor.system.service.permission.RoleService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;
import static java.util.Collections.singleton;

/**
 * 管理后台-角色
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/role")
@Validated
public class RoleController {

    @Resource
    private RoleService roleService;

    /**
     * 创建角色
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:role:create')")
    public CommonResult<Long> createRole(@Valid @RequestBody RoleSaveReqVO createReqVO) {
        return success(roleService.createRole(createReqVO, null));
    }

    /**
     * 修改角色
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:role:update')")
    public CommonResult<Boolean> updateRole(@Valid @RequestBody RoleSaveReqVO updateReqVO) {
        roleService.updateRole(updateReqVO);
        return success(true);
    }

    /**
     * 删除角色
     *
     * @param id 角色编号(必填)
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:role:delete')")
    public CommonResult<Boolean> deleteRole(@RequestParam("id") Long id) {
        roleService.deleteRole(id);
        return success(true);
    }

    /**
     * 批量删除角色
     *
     * @param ids 编号列表(必填)
     */
    @DeleteMapping("/delete-list")
    @PreAuthorize("@ss.hasPermission('system:role:delete')")
    public CommonResult<Boolean> deleteRoleList(@RequestParam("ids") List<Long> ids) {
        roleService.deleteRoleList(ids);
        return success(true);
    }

    /**
     * 获得角色信息
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('system:role:query')")
    public CommonResult<RoleRespVO> getRole(@RequestParam("id") Long id) {
        RoleDO role = roleService.getRole(id);
        RoleRespVO respVO = RoleConvert.INSTANCE.convertResp(role);
        return success(respVO);
    }

    /**
     * 获得角色分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:role:query')")
    public CommonResult<PageResult<RoleRespVO>> getRolePage(RolePageReqVO pageReqVO) {
        PageResult<RoleDO> pageResult = roleService.getRolePage(pageReqVO);
        PageResult<RoleRespVO> result = RoleConvert.INSTANCE.convertPage(pageResult.getList());
        return success(result);
    }

    /**
     * 获取角色精简信息列表
     *
     * @apiNote 只包含被开启的角色，主要用于前端的下拉选项
     */
    @GetMapping({"/list-all-simple", "/simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('system:role:query','common:query')")
    public CommonResult<List<RoleRespVO>> getSimpleRoleList() {
        List<RoleDO> list = roleService.getRoleListByStatus(singleton(CommonStatusEnum.ENABLE.getCode()));
        list.sort(Comparator.comparing(RoleDO::getSort));
        List<RoleRespVO> result = RoleConvert.INSTANCE.convertListResp(list);
        return success(result);
    }

    /**
     * 导出角色Excel
     */
    @GetMapping("/export-excel")
    @PreAuthorize("@ss.hasPermission('system:role:export')")
    public void export(HttpServletResponse response, @Validated RolePageReqVO exportReqVO) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<RoleDO> list = roleService.getRolePage(exportReqVO).getList();

        List<RoleRespVO> result = RoleConvert.INSTANCE.convertListResp(list);
        // 输出
        ExcelUtils.write(response, "角色数据.xls", "数据", RoleRespVO.class, result);
    }
}
