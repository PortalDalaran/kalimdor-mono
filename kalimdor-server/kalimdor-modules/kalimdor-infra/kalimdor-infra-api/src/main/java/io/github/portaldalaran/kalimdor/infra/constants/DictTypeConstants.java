package io.github.portaldalaran.kalimdor.infra.constants;

/**
 * Infra字典类型的静态常量类
 *
 * @author aohee@163.com
 */
public interface DictTypeConstants {
    /**
     * 用户类型
     */
    String USER_TYPE = "user_type";

    /**
     * 系统状态
     */
    String COMMON_STATUS = "common_status";

    /**
     * 定时任务状态的枚举
     */
    String JOB_STATUS = "infra_job_status";
    /**
     * 定时任务日志状态的枚举
     */
    String JOB_LOG_STATUS = "infra_job_log_status";

    /**
     * API 错误日志的处理状态的枚举
     */
    String ERROR_LOG_PROCESS_STATUS = "infra_api_error_log_process_status";

    /**
     * 参数配置类型
     */
    String CONFIG_TYPE = "infra_config_type";

    /**
     * Boolean 是否类型
     */
    String BOOLEAN_STRING = "infra_boolean_string";

    /**
     * 操作类型
     */
    String OPERATE_TYPE = "infra_operate_type";

    // ========== 短信相关 ==========
    String SMS_CHANNEL_CODE = "infra_sms_channel_code";
    String SMS_TEMPLATE_TYPE = "infra_sms_template_type";
    String SMS_SEND_STATUS = "infra_sms_send_status";
    String SMS_RECEIVE_STATUS = "infra_sms_receive_status";

}
