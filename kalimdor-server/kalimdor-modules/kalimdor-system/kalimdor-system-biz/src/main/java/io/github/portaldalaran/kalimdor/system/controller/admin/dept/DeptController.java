package io.github.portaldalaran.kalimdor.system.controller.admin.dept;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptListReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.convert.dept.DeptConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.DeptDO;
import io.github.portaldalaran.kalimdor.system.service.dept.DeptService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-部门
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/dept")
@Validated
public class DeptController {

    @Resource
    private DeptService deptService;

    /**
     * 创建部门
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    @PostMapping("create")
    @PreAuthorize("@ss.hasPermission('system:dept:create')")
    public CommonResult<Long> createDept(@Valid @RequestBody DeptSaveReqVO createReqVO) {
        Long deptId = deptService.createDept(createReqVO);
        return success(deptId);
    }

    /**
     * 更新部门
     *
     * @param updateReqVO 更新信息
     * @return 是否成功
     */
    @PutMapping("update")
    @PreAuthorize("@ss.hasPermission('system:dept:update')")
    public CommonResult<Boolean> updateDept(@Valid @RequestBody DeptSaveReqVO updateReqVO) {
        deptService.updateDept(updateReqVO);
        return success(true);
    }

    /**
     * 删除部门
     *
     * @param id 编号
     * @return 是否成功
     * @apiNote 必填
     */
    @DeleteMapping("delete")
    @PreAuthorize("@ss.hasPermission('system:dept:delete')")
    public CommonResult<Boolean> deleteDept(@RequestParam("id") Long id) {
        deptService.deleteDept(id);
        return success(true);
    }

    /**
     * 获取部门列表
     *
     * @param reqVO 查询条件
     * @return 部门列表
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public CommonResult<List<DeptRespVO>> getDeptList(DeptListReqVO reqVO) {
        List<DeptDO> list = deptService.getDeptList(reqVO);
        List<DeptRespVO> result = DeptConvert.INSTANCE.convertListResp(list);
        return CommonResult.success(result);
    }

    /**
     * 获取部门精简信息列表
     * 只包含被开启的部门，主要用于前端的下拉选项
     *
     * @return 部门精简信息列表
     */
    @GetMapping(value = {"/list-all-simple", "/simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('system:dept:query','common:query')")
    public CommonResult<List<DeptSimpleRespVO>> getSimpleDeptList() {
        List<DeptDO> list = deptService.getDeptList(
                new DeptListReqVO().setStatus(CommonStatusEnum.ENABLE.getCode()));
        List<DeptSimpleRespVO> result = DeptConvert.INSTANCE.convertListSimpleResp(list);
        return CommonResult.success(result);
    }

    /**
     * 获得部门信息
     *
     * @param id 编号
     * @return 部门信息
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasAnyPermissions('system:dept:query','common:query')")
    public CommonResult<DeptRespVO> getDept(@RequestParam("id") Long id) {
        DeptDO dept = deptService.getDept(id);
        DeptRespVO respVO = DeptConvert.INSTANCE.convertResp(dept);
        return CommonResult.success(respVO);
    }
}
