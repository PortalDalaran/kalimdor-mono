package io.github.portaldalaran.kalimdor.system.controller.admin.dict;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data.DictDataPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data.DictDataRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data.DictDataSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data.DictDataSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.convert.dict.DictDataConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictDataDO;
import io.github.portaldalaran.kalimdor.system.service.dict.DictDataService;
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
 * 管理后台-字典数据
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/dict-data")
@Validated
public class DictDataController {

    @Resource
    private DictDataService dictDataService;

    /**
     * 新增字典数据
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:dict:create')")
    public CommonResult<Long> createDictData(@Valid @RequestBody DictDataSaveReqVO createReqVO) {
        Long dictDataId = dictDataService.createDictData(createReqVO);
        return success(dictDataId);
    }

    /**
     * 修改字典数据
     *
     * @param updateReqVO 更新信息
     * @return 是否成功
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:dict:update')")
    public CommonResult<Boolean> updateDictData(@Valid @RequestBody DictDataSaveReqVO updateReqVO) {
        dictDataService.updateDictData(updateReqVO);
        return success(true);
    }

    /**
     * 删除字典数据
     *
     * @param id 编号
     * @return 是否成功
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:dict:delete')")
    public CommonResult<Boolean> deleteDictData(Long id) {
        dictDataService.deleteDictData(id);
        return success(true);
    }

    /**
     * 获得全部字典数据列表
     * 一般用于管理后台缓存字典数据在本地
     *
     * @return 字典数据列表
     */
    @GetMapping(value = {"/list-all-simple", "simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('system:dict:query','common:query')")
    public CommonResult<List<DictDataSimpleRespVO>> getSimpleDictDataList() {
        List<DictDataDO> list = dictDataService.getDictDataList(
                CommonStatusEnum.ENABLE.getCode(), null);
        List<DictDataSimpleRespVO> result = DictDataConvert.INSTANCE.convertListSimpleResp(list);
        return success(result);
    }

    /**
     * 获得字典类型的分页列表
     *
     * @param pageReqVO 分页查询
     * @return 字典类型分页列表
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:dict:query')")
    public CommonResult<PageResult<DictDataRespVO>> getDictTypePage(@Valid DictDataPageReqVO pageReqVO) {
        PageResult<DictDataDO> pageResult = dictDataService.getDictDataPage(pageReqVO);
        PageResult<DictDataRespVO> result = DictDataConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 查询字典数据详细
     *
     * @param id 编号
     * @return 字典数据详细信息
     * @apiNote 必填
     */
    @GetMapping(value = "/get")
    @PreAuthorize("@ss.hasAnyPermissions('system:dict:query','common:query')")
    public CommonResult<DictDataRespVO> getDictData(@RequestParam("id") Long id) {
        DictDataDO dictData = dictDataService.getDictData(id);
        DictDataRespVO respVO = DictDataConvert.INSTANCE.convertResp(dictData);
        return success(respVO);
    }

    /**
     * 导出字典数据
     *
     * @param response    响应对象
     * @param exportReqVO 导出查询条件
     * @throws IOException IO异常
     */
    @GetMapping("/export")
    @PreAuthorize("@ss.hasPermission('system:dict:export')")
    public void export(HttpServletResponse response, @Valid DictDataPageReqVO exportReqVO) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DictDataDO> list = dictDataService.getDictDataPage(exportReqVO).getList();
        List<DictDataRespVO> result = DictDataConvert.INSTANCE.convertListResp(list);
        // 输出
        ExcelUtils.write(response, "字典数据.xls", "数据", DictDataRespVO.class,
                result);
    }
}
