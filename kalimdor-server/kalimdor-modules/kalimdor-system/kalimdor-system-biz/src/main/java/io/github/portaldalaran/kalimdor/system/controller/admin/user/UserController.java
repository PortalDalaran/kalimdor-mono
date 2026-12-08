package io.github.portaldalaran.kalimdor.system.controller.admin.user;

import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.*;
import io.github.portaldalaran.kalimdor.system.convert.user.UserConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.DeptDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.user.AdminUserDO;
import io.github.portaldalaran.kalimdor.system.enums.common.SexEnum;
import io.github.portaldalaran.kalimdor.system.service.dept.DeptService;
import io.github.portaldalaran.kalimdor.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-用户
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/user")
@Validated
public class UserController {

    @Resource
    private AdminUserService userService;
    @Resource
    private DeptService deptService;

    /**
     * 新增用户
     *
     * @param reqVO 创建信息
     * @return 用户编号
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:user:create')")
    public CommonResult<Long> createUser(@Valid @RequestBody UserSaveReqVO reqVO) {
        Long id = userService.createUser(reqVO);
        return success(id);
    }

    /**
     * 修改用户
     *
     * @param reqVO 更新信息
     * @return 是否成功
     */
    @PutMapping("update")
    @PreAuthorize("@ss.hasPermission('system:user:update')")
    public CommonResult<Boolean> updateUser(@Valid @RequestBody UserSaveReqVO reqVO) {
        userService.updateUser(reqVO);
        return success(true);
    }

    /**
     * 删除用户
     *
     * @param id 编号
     * @return 是否成功
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:user:delete')")
    public CommonResult<Boolean> deleteUser(@RequestParam("id") Long id) {
        userService.deleteUser(id);
        return success(true);
    }

    /**
     * 重置用户密码
     *
     * @param reqVO 更新信息
     * @return 是否成功
     */
    @PutMapping("/update-password")
    @PreAuthorize("@ss.hasPermission('system:user:update-password')")
    public CommonResult<Boolean> updateUserPassword(@Valid @RequestBody UserUpdatePasswordReqVO reqVO) {
        userService.updateUserPassword(reqVO.getId(), reqVO.getPassword());
        return success(true);
    }

    /**
     * 修改用户状态
     *
     * @param reqVO 更新信息
     * @return 是否成功
     */
    @PutMapping("/update-status")
    @PreAuthorize("@ss.hasPermission('system:user:update')")
    public CommonResult<Boolean> updateUserStatus(@Valid @RequestBody UserUpdateStatusReqVO reqVO) {
        userService.updateUserStatus(reqVO.getId(), reqVO.getStatus());
        return success(true);
    }

    /**
     * 获得用户分页列表
     *
     * @param pageReqVO 分页查询参数
     * @return 用户分页列表
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:user:query')")
    public CommonResult<PageResult<UserRespVO>> getUserPage(@Valid UserPageReqVO pageReqVO) {
        // 获得用户分页列表
        PageResult<AdminUserDO> pageResult = userService.getUserPage(pageReqVO);
        if (CollectionUtils.isEmpty(pageResult.getList())) {
            return success(new PageResult<>(pageResult.getTotal()));
        }
        // 拼接数据
        Map<Long, DeptDO> deptMap = deptService.getDeptMap(CollectionUtils.convertList(pageResult.getList(), AdminUserDO::getDeptId));
        return success(new PageResult<>(UserConvert.INSTANCE.convertList(pageResult.getList(), deptMap), pageResult.getTotal()));
    }

    /**
     * 获取用户精简信息列表
     *
     * @return 用户精简信息列表
     * @apiNote 只包含被开启的用户, 主要用于前端的下拉选项
     */
    @GetMapping({"/list-all-simple", "/simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('system:user:query','common:query')")
    public CommonResult<List<UserSimpleRespVO>> getSimpleUserList() {
        List<AdminUserDO> list = userService.getUserListByStatus(CommonStatusEnum.ENABLE.getCode());
        // 拼接数据
        Map<Long, DeptDO> deptMap = deptService.getDeptMap(CollectionUtils.convertList(list, AdminUserDO::getDeptId));
        return success(UserConvert.INSTANCE.convertSimpleList(list, deptMap));
    }

    /**
     * 获得用户详情
     *
     * @param id 编号
     * @return 用户详情
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasAnyPermissions('system:user:query','common:query')")
    public CommonResult<UserRespVO> getUser(@RequestParam("id") Long id) {
        AdminUserDO user = userService.getUser(id);
        if (user == null) {
            return success(null);
        }
        // 拼接数据
        DeptDO dept = deptService.getDept(user.getDeptId());
        return success(UserConvert.INSTANCE.convert(user, dept));
    }

    /**
     * 导出用户
     *
     * @param exportReqVO 查询条件
     * @param response    响应对象
     * @throws IOException IO异常
     */
    @GetMapping("/export")
    @PreAuthorize("@ss.hasPermission('system:user:export')")
    public void exportUserList(@Validated UserPageReqVO exportReqVO, HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AdminUserDO> list = userService.getUserPage(exportReqVO).getList();
        // 输出 Excel
        Map<Long, DeptDO> deptMap = deptService.getDeptMap(CollectionUtils.convertList(list, AdminUserDO::getDeptId));
        ExcelUtils.write(response, "用户数据.xls", "数据", UserRespVO.class, UserConvert.INSTANCE.convertList(list, deptMap));
    }

    /**
     * 获得导入用户模板
     *
     * @param response 响应对象
     * @throws IOException IO异常
     */
    @GetMapping("/get-import-template")
    public void importTemplate(HttpServletResponse response) throws IOException {
        // 手动创建导出 demo
        List<UserImportExcelVO> list = Arrays.asList(UserImportExcelVO.builder().username("yunai").deptId(1L).email("yunai@iocoder.cn").mobile("15601691300").nickname("芋道").status(CommonStatusEnum.ENABLE.getCode()).sex(SexEnum.MALE.getCode()).build(), UserImportExcelVO.builder().username("yuanma").deptId(2L).email("yuanma@iocoder.cn").mobile("15601701300").nickname("源码").status(CommonStatusEnum.DISABLE.getCode()).sex(SexEnum.FEMALE.getCode()).build());
        // 输出
        ExcelUtils.write(response, "用户导入模板.xls", "用户列表", UserImportExcelVO.class, list);
    }

    /**
     * 导入用户
     *
     * @param file          Excel文件
     * @param updateSupport 是否支持更新
     * @return 导入结果
     * @throws Exception 导入异常
     * @apiNote file必填, updateSupport默认为false
     */
    @PostMapping("/import")
    @PreAuthorize("@ss.hasPermission('system:user:import')")
    public CommonResult<UserImportRespVO> importExcel(@RequestParam("file") MultipartFile file, @RequestParam(value = "updateSupport", required = false, defaultValue = "false") Boolean updateSupport) throws Exception {
        List<UserImportExcelVO> list = ExcelUtils.read(file, UserImportExcelVO.class);
        return success(userService.importUserList(list, updateSupport));
    }
}
