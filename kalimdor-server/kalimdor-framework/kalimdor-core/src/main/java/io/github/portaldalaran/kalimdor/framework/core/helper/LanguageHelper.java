package io.github.portaldalaran.kalimdor.framework.core.helper;


import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;

/**
 * 语言帮助类
 *
 * @author aohee@163.com
 */
public class LanguageHelper {


    /**
     * 根据当前登陆用户获取语言信息
     *
     * @return String
     */
    public static String language() {
        return LocaleContextHolder.getLocale().getLanguage();
    }

    /**
     * 根据当前登陆用户获取 Locale
     *
     * @return Locale
     */
    public static Locale locale() {
        return LocaleContextHolder.getLocale();
    }
}
