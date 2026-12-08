package io.github.portaldalaran.kalimdor.system.framework.operatelog.core;

import com.mzt.logapi.service.IParseFunction;
import io.github.portaldalaran.kalimdor.framework.core.helper.DictHelper;
import io.github.portaldalaran.kalimdor.system.enums.DictTypeConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * 行业的 {@link IParseFunction} 实现类
 *
 * @author HUIHUI
 */
@Component
@Slf4j
public class SexParseFunction implements IParseFunction {

    public static final String NAME = "getSex";

    @Override
    public boolean executeBefore() {
        return true;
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
        return DictHelper.parseDictDataLabel(DictTypeConstants.USER_SEX, value.toString());
    }

}
