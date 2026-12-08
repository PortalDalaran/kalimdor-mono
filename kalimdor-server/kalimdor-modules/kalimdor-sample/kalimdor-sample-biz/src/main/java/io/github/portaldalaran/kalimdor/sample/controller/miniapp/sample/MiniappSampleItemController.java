package io.github.portaldalaran.kalimdor.sample.controller.miniapp.sample;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.sample.controller.miniapp.sample.vo.SampleItemMiniappRespVO;
import io.github.portaldalaran.kalimdor.sample.convert.sample.SampleItemConvert;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample.SampleItemDO;
import io.github.portaldalaran.kalimdor.sample.service.sample.SampleItemService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;
import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.sample.constants.ErrorCodeConstants.SAMPLE_ITEM_NOT_EXISTS;

/**
 * 小程序 - 示例内容（已发布列表/详情）
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/sample/item")
@Validated
public class MiniappSampleItemController {

    @Resource
    private SampleItemService sampleItemService;

    /**
     * 已发布示例列表
     *
     * @param limit 条数上限，默认 20
     * @return 列表
     */
    @GetMapping("/list")
    public CommonResult<List<SampleItemMiniappRespVO>> getPublishedList(
            @RequestParam(value = "limit", required = false) Integer limit) {
        List<SampleItemDO> list = sampleItemService.getPublishedList(limit);
        return success(SampleItemConvert.INSTANCE.convertMiniappList(list));
    }

    /**
     * 已发布示例详情
     *
     * @param id 编号
     * @return 详情
     */
    @GetMapping("/get")
    public CommonResult<SampleItemMiniappRespVO> getPublished(@RequestParam("id") Long id) {
        SampleItemDO item = sampleItemService.getSampleItem(id);
        if (item == null || !CommonStatusEnum.ENABLE.getCode().equals(item.getStatus())) {
            throw exception(SAMPLE_ITEM_NOT_EXISTS);
        }
        return success(SampleItemConvert.INSTANCE.convertMiniapp(item));
    }
}
