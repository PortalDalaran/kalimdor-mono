package io.github.portaldalaran.kalimdor.framework.core.mapstruct;

import com.fasterxml.jackson.core.type.TypeReference;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.KeyValue;
import org.mapstruct.Named;

import java.util.List;
import java.util.Objects;

/**
 * 公共的属性转换
 *
 * @author aohee@163.com
 */
public class TypeConversion {

    @Named("toJsonString")
    public String toJsonString(Object list) {
        if (Objects.isNull(list)) {
            return null;
        }
        return JsonUtils.toJsonString(list);
    }

    @Named("parseStringList")
    public List<String> parseStringList(String str) {
        if (Objects.isNull(str)) {
            return null;
        }
        return JsonUtils.parseArray(str, String.class);
    }

    @Named("parseKeyValueList")
    public List<KeyValue<String, Object>> parseKeyValueList(String str) {
        if (Objects.isNull(str)) {
            return null;
        }

        return JsonUtils.parseObject(str, new TypeReference<List<KeyValue<String, Object>>>() {
        });
    }
}