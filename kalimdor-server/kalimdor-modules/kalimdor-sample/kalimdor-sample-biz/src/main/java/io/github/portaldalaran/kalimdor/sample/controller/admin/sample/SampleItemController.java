package io.github.portaldalaran.kalimdor.sample.controller.admin.sample;

import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemPageReqVO;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemRespVO;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemSaveReqVO;
import io.github.portaldalaran.kalimdor.sample.convert.sample.SampleItemConvert;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample.SampleItemDO;
import io.github.portaldalaran.kalimdor.sample.service.sample.SampleItemService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - 示例内容（金样例 CRUD，新功能请照此抄）
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/sample/item")
@Validated
public class SampleItemController {

    @Resource
    private SampleItemService sampleItemService;

    /**
     * 创建示例内容
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('sample:item:create')")
    public CommonResult<Long> createSampleItem(@Valid @RequestBody SampleItemSaveReqVO createReqVO) {
        return success(sampleItemService.createSampleItem(createReqVO));
    }

    /**
     * 更新示例内容
     *
     * @param updateReqVO 更新信息
     * @return 是否成功
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('sample:item:update')")
    public CommonResult<Boolean> updateSampleItem(@Valid @RequestBody SampleItemSaveReqVO updateReqVO) {
        sampleItemService.updateSampleItem(updateReqVO);
        return success(true);
    }

    /**
     * 删除示例内容
     *
     * @param id 编号
     * @return 是否成功
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('sample:item:delete')")
    public CommonResult<Boolean> deleteSampleItem(@RequestParam("id") Long id) {
        sampleItemService.deleteSampleItem(id);
        return success(true);
    }

    /**
     * 获得示例内容
     *
     * @param id 编号
     * @return 详情
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('sample:item:query')")
    public CommonResult<SampleItemRespVO> getSampleItem(@RequestParam("id") Long id) {
        SampleItemDO item = sampleItemService.getSampleItem(id);
        return success(SampleItemConvert.INSTANCE.convertResp(item));
    }

    /**
     * 获得示例内容分页
     *
     * @param pageReqVO 分页查询
     * @return 分页结果
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('sample:item:query')")
    public CommonResult<PageResult<SampleItemRespVO>> getSampleItemPage(@Valid SampleItemPageReqVO pageReqVO) {
        PageResult<SampleItemDO> pageResult = sampleItemService.getSampleItemPage(pageReqVO);
        return success(SampleItemConvert.INSTANCE.convertPage(pageResult));
    }
}
