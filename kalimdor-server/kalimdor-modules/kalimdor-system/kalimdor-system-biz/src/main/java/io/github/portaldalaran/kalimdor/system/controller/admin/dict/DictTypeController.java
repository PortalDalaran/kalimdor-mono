package io.github.portaldalaran.kalimdor.system.controller.admin.dict;

import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type.DictTypeRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type.DictTypeSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type.DictTypeSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.convert.dict.DictTypeConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictTypeDO;
import io.github.portaldalaran.kalimdor.system.service.dict.DictTypeService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-字典类型
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/dict-type")
@Validated
public class DictTypeController {

    @Resource
    private DictTypeService dictTypeService;

    /**
     * 创建字典类型
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:dict:create')")
    public CommonResult<Long> createDictType(@Valid @RequestBody DictTypeSaveReqVO createReqVO) {
        Long dictTypeId = dictTypeService.createDictType(createReqVO);
        return success(dictTypeId);
    }

    /**
     * 修改字典类型
     *
     * @param updateReqVO 更新信息
     * @return 是否成功
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:dict:update')")
    public CommonResult<Boolean> updateDictType(@Valid @RequestBody DictTypeSaveReqVO updateReqVO) {
        dictTypeService.updateDictType(updateReqVO);
        return success(true);
    }

    /**
     * 删除字典类型
     *
     * @param id 编号
     * @return 是否成功
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:dict:delete')")
    public CommonResult<Boolean> deleteDictType(Long id) {
        dictTypeService.deleteDictType(id);
        return success(true);
    }

    /**
     * 获得字典类型的分页列表
     *
     * @param pageReqVO 分页查询
     * @return 字典类型分页列表
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:dict:query')")
    public CommonResult<PageResult<DictTypeRespVO>> pageDictTypes(@Valid DictTypePageReqVO pageReqVO) {
        PageResult<DictTypeDO> pageResult = dictTypeService.getDictTypePage(pageReqVO);
        PageResult<DictTypeRespVO> result = DictTypeConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 查询字典类型详细
     *
     * @param id 编号
     * @return 字典类型详细信息
     * @apiNote 必填
     */
    @GetMapping(value = "/get")
    @PreAuthorize("@ss.hasAnyPermissions('system:dict:query','common:query')")
    public CommonResult<DictTypeRespVO> getDictType(@RequestParam("id") Long id) {
        DictTypeDO dictType = dictTypeService.getDictType(id);
        DictTypeRespVO respVO = DictTypeConvert.INSTANCE.convertResp(dictType);
        return success(respVO);
    }

    /**
     * 获得全部字典类型列表
     * 包括开启和禁用的字典类型，主要用于前端的下拉选项
     *
     * @return 字典类型列表
     */
    @GetMapping(value = {"/list-all-simple", "simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('system:dict:query','common:query')")
    public CommonResult<List<DictTypeSimpleRespVO>> getSimpleDictTypeList() {
        List<DictTypeDO> list = dictTypeService.getDictTypeList();
        List<DictTypeSimpleRespVO> result = DictTypeConvert.INSTANCE.convertListSimpleResp(list);
        return success(result);
    }

    /**
     * 导出数据类型
     *
     * @param response    响应对象
     * @param exportReqVO 导出查询条件
     * @throws IOException IO异常
     */
    @GetMapping("/export")
    @PreAuthorize("@ss.hasPermission('system:dict:query')")
    public void export(HttpServletResponse response, @Valid DictTypePageReqVO exportReqVO) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DictTypeDO> list = dictTypeService.getDictTypePage(exportReqVO).getList();
        List<DictTypeRespVO> result = DictTypeConvert.INSTANCE.convertListResp(list);
        // 导出
        ExcelUtils.write(response, "字典类型.xls", "数据", DictTypeRespVO.class,
                result);
    }
}
