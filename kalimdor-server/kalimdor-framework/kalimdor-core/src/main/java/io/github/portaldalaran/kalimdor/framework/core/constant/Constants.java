package io.github.portaldalaran.kalimdor.framework.core.constant;

import io.github.portaldalaran.kalimdor.framework.core.enums.TerminalEnum;
import lombok.Data;

/**
 * 系统级常量类
 *
 * @author aohee@163.com
 */
@Data
public class Constants {

    public interface Authentication {
        /**
         * 添加
         */
        String CAPTCHA_REDIS_KEY_PREFIX = "shang-AMS";
        String FIELD_CACHE_CAPTCHA = "cacheCaptcha";
        //当用无状态登录是用globalId，若用session时，则为sessionid
        String HEADER_GLOBAL_ID = "globalId";
        String HEADER_AUTHORIZATION = "Authorization";
        String HEADER_REFRESH_TOKEN = "RefreshToken";
        String HEADER_TOKEN_BEARER = "Bearer ";
        String TOKEN_AUTHORITIES = "Authorities";
        String AUTH_PASSWORD_ERROR_NUM = "AUTH_PASSWORD_ERROR_NUM";
    }

    /**
     * 逻辑删除,注解里头要用，必须是string
     */
    public interface Deleted {
        /**
         * 删除
         */
        String DELETED = "1";
        /**
         * 正常
         */
        String NONE = "0";
    }

    public interface ExcelImportErrorCode {
        /**
         * 第{}行，第{}列解析异常，数据为:{}
         */
        String EXCEL_CONVERT_FAILED = "error.excel.convert_failed";

        /**
         * "导入excel数据，保存失败"
         */
        String EXCEL_SAVE_FAILED = "error.excel.save_failed";

    }

    public interface WebHeaderKey {
        String REQUEST_ATTRIBUTE_LOGIN_USER_ID = "login_user_id";
        String REQUEST_ATTRIBUTE_LOGIN_USER_TYPE = "login_user_type";

        String REQUEST_ATTRIBUTE_COMMON_RESULT = "common_result";

        String HEADER_TENANT_ID = "tenant-id";

        /**
         * 终端的 Header
         *
         * @see TerminalEnum
         */
        public static final String HEADER_TERMINAL = "terminal";
    }

    public interface Module {
        String BASIC = "basic";
        String AUTH = "auth";

    }

    /**
     * 菜单编号 - 根节点
     */
    public static final Long MENU_ID_ROOT = 0L;
}
