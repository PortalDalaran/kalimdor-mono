package io.github.portaldalaran.kalimdor.framework.core.helper;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import io.github.portaldalaran.kalimdor.framework.commons.cache.CacheUtils;
import io.github.portaldalaran.kalimdor.framework.core.api.dict.DictDataCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.api.dict.dto.DictDataRespDTO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.KeyValue;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

import static io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils.convertList;

/**
 * 字典工具类
 *
 * @author aohee@163.com
 */
@Slf4j
public class DictHelper {

    private static DictDataCommonApi dictDataCommonApi;

    /**
     * 针对 dictType 的字段数据缓存
     */
    private static final LoadingCache<String, List<DictDataRespDTO>> GET_DICT_DATA_CACHE = CacheUtils.buildAsyncReloadingCache(
            Duration.ofMinutes(1L),
            new CacheLoader<>() {
                @Override
                public List<DictDataRespDTO> load(String dictType) {
                    return dictDataCommonApi.getDictDataList(dictType);
                }

            });

    public static void init(DictDataCommonApi dictDataCommonApi) {
        DictHelper.dictDataCommonApi = dictDataCommonApi;
        log.info("[init][初始化 DictHelper 成功]");
    }

    public static void clearCache() {
        GET_DICT_DATA_CACHE.invalidateAll();
    }

    @SneakyThrows
    public static String parseDictDataLabel(String dictType, Integer value) {
        if (value == null) {
            return null;
        }
        return parseDictDataLabel(dictType, String.valueOf(value));
    }

    @SneakyThrows
    public static String parseDictDataLabel(String dictType, String value) {
        List<DictDataRespDTO> dictDataList = GET_DICT_DATA_CACHE.get(dictType);
        DictDataRespDTO dictData = dictDataList.stream().filter(d -> Objects.equals(d.getValue(), value)).findFirst().orElse(null);
        return dictData != null ? dictData.getLabel() : null;
    }

    @SneakyThrows
    public static List<String> getDictDataLabelList(String dictType) {
        List<DictDataRespDTO> dictDataList = GET_DICT_DATA_CACHE.get(dictType);
        return convertList(dictDataList, DictDataRespDTO::getLabel);
    }

    @SneakyThrows
    public static String parseDictDataValue(String dictType, String label) {
        List<DictDataRespDTO> dictDataList = GET_DICT_DATA_CACHE.get(dictType);
        DictDataRespDTO dictData = dictDataList.stream().filter(d -> Objects.equals(d.getLabel(), label)).findFirst().orElse(null);
        return dictData != null ? dictData.getValue() : null;
    }

    @SneakyThrows
    public static List<String> getDictDataValueList(String dictType) {
        List<DictDataRespDTO> dictDataList = GET_DICT_DATA_CACHE.get(dictType);
        return convertList(dictDataList, DictDataRespDTO::getValue);
    }
}
