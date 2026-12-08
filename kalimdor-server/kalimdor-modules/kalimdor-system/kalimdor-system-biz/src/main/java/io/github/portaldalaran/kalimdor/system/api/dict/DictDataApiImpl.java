package io.github.portaldalaran.kalimdor.system.api.dict;

import io.github.portaldalaran.kalimdor.framework.core.api.dict.dto.DictDataRespDTO;
import io.github.portaldalaran.kalimdor.system.convert.dict.DictDataConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictDataDO;
import io.github.portaldalaran.kalimdor.system.service.dict.DictDataService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 字典数据 API 实现类
 *
 * @author 芋道源码
 */
@Service
public class DictDataApiImpl implements DictDataApi {

    @Resource
    private DictDataService dictDataService;

    @Override
    public void validateDictDataList(String dictType, Collection<String> values) {
        dictDataService.validateDictDataList(dictType, values);
    }

    @Override
    public DictDataRespDTO getDictData(String dictType, String value) {
        DictDataDO dictData = dictDataService.getDictData(dictType, value);
        return DictDataConvert.INSTANCE.convertRespDTO(dictData);
    }

    @Override
    public DictDataRespDTO parseDictData(String dictType, String label) {
        DictDataDO dictData = dictDataService.parseDictData(dictType, label);
        return DictDataConvert.INSTANCE.convertRespDTO(dictData);
    }

    @Override
    public List<DictDataRespDTO> getDictDataList(String dictType) {
        List<DictDataDO> list = dictDataService.getDictDataListByDictType(dictType);
        return DictDataConvert.INSTANCE.convertListRespDTO(list);
    }

}
