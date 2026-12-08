package io.github.portaldalaran.kalimdor.framework.core.helper;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.google.common.base.Joiner;
import io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeGlobalConstants;
import io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;

import java.util.Locale;

/**
 * Result生成工具类
 *
 * @author aohee@163.com
 */
public class ResultHelper {
    /**
     * 拼装成功信息
     *
     * @param tags       swagger API setting tags
     * @param methodEnum controller method name
     */
    public static CommonResult<String> buildSuccessResult(String[] tags, MethodEnum methodEnum) {
        String msg = ErrorCodeGlobalConstants.SUCCESS.getMsg();

        if (Locale.CHINA.equals(LanguageHelper.locale()) || Locale.CHINESE.equals(LanguageHelper.locale())) {
            msg = Joiner.on("").join(methodEnum.desc(), tags[1], msg);
        } else {
            msg = Joiner.on(" ").join(methodEnum.desc(), tags[0], msg);
        }

        return CommonResult.success(msg);

    }

    /**
     * 拼装失败信息
     *
     * @param e          Exception
     * @param tags       swagger API setting tags
     * @param methodEnum controller method name
     */
    public static String buildExceptionMessage(Exception e, String[] tags, MethodEnum methodEnum) {
        String msg = "";
        if (LanguageHelper.locale() == Locale.CHINA || LanguageHelper.locale() == Locale.CHINESE) {
            msg = Joiner.on("").join(methodEnum.desc(), tags[1], "失败");
        } else {
            msg = Joiner.on(" ").join(methodEnum.desc(), tags[0], "error");
        }

        if (e.getClass().getPackage().getName().contains("io.github.portaldalaran")) {
            if (ObjectUtils.isNotEmpty(e.getMessage())) {
                msg = Joiner.on(",").join(msg, e.getMessage());
            }
        }
        return msg;
    }
}
