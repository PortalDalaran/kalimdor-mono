package io.github.portaldalaran.kalimdor.system.controller.miniapp.dict;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.system.controller.miniapp.dict.vo.MiniappDictDataRespVO;
import io.github.portaldalaran.kalimdor.system.convert.dict.DictDataConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictDataDO;
import io.github.portaldalaran.kalimdor.system.service.dict.DictDataService;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 小程序-字典数据
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/dict-data")
@Validated
public class MiniappDictDataController {

    @Resource
    private DictDataService dictDataService;

    /**
     * 根据字典类型查询字典数据信息
     *
     * @param type 字典类型
     * @return 字典数据列表
     * @apiNote 必填
     */
    @GetMapping("/type")
    @PermitAll
    public CommonResult<List<MiniappDictDataRespVO>> getDictDataListByType(@RequestParam("type") String type) {
        List<DictDataDO> list = dictDataService.getDictDataList(
                CommonStatusEnum.ENABLE.getCode(), type);
        List<MiniappDictDataRespVO> result = DictDataConvert.INSTANCE.convertMiniappListResp(list);
        return success(result);
    }
}
