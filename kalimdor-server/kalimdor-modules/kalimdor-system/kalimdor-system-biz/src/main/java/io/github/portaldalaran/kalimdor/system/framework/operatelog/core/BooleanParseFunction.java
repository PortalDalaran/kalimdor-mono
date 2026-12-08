package io.github.portaldalaran.kalimdor.system.framework.operatelog.core;

import com.mzt.logapi.service.IParseFunction;
import io.github.portaldalaran.kalimdor.framework.core.helper.DictHelper;
import io.github.portaldalaran.kalimdor.system.constant.DictTypeConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * 是否类型的 {@link IParseFunction} 实现类
 *
 * @author HUIHUI
 */
@Component
@Slf4j
public class BooleanParseFunction implements IParseFunction {

    public static final String NAME = "getBoolean";

    @Override
    public boolean executeBefore() {
        return true; // 先转换值后对比
    }

    @Override
    public String functionName() {
        return NAME;
    }

    @Override
    public String apply(Object value) {
        if (StringUtils.isBlank(value.toString())) {
            return "";
        }
        return DictHelper.parseDictDataLabel(DictTypeConstants.BOOLEAN_STRING, value.toString());
    }

}
