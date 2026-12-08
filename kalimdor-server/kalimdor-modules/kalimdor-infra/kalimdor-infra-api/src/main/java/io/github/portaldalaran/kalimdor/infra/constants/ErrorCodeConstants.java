package io.github.portaldalaran.kalimdor.infra.constants;


import io.github.portaldalaran.kalimdor.framework.core.exception.ErrorCode;

/**
 * Infra错误码枚举类
 *
 * @author aohee@163.com
 */
public interface ErrorCodeConstants {

    // ========== 参数配置 1-001-000-000 ==========
    ErrorCode CONFIG_NOT_EXISTS = new ErrorCode(1_001_000_001, "参数配置不存在");
    ErrorCode CONFIG_KEY_DUPLICATE = new ErrorCode(1_001_000_002, "参数配置 key 重复");
    ErrorCode CONFIG_CAN_NOT_DELETE_SYSTEM_TYPE = new ErrorCode(1_001_000_006, "不能删除类型为系统内置的参数配置");
    ErrorCode CONFIG_GET_VALUE_ERROR_IF_VISIBLE = new ErrorCode(1_001_000_007, "获取参数配置失败，原因：不允许获取不可见配置");

    // ========== 参数配置 使用 1-001-000-000 号段 ==========
    ErrorCode CONFIG_PARAMETER_NOT_EXISTS = new ErrorCode(1_001_000_001, "参数配置不存在");
    ErrorCode CONFIG_PARAMETER_SAVE_BATCH_ERROR = new ErrorCode(1_001_000_002, "参数配置批量添加出错");
    ErrorCode CONFIG_PARAMETER_UPDATE_BATCH_ERROR = new ErrorCode(1_001_000_003, "参数配置批量修改出错");
    ErrorCode CONFIG_PARAMETER_DELETE_BATCH_ERROR = new ErrorCode(1_001_000_004, "参数配置批量删除出错");
    ErrorCode CONFIG_PARAMETER_IMPORT_LIST_IS_EMPTY = new ErrorCode(1_001_000_005, "导入参数配置数据不能为空");

    // ========== 定时任务 1-001-001-000 ==========
    ErrorCode JOB_NOT_EXISTS = new ErrorCode(1_001_001_000, "定时任务不存在");
    ErrorCode JOB_HANDLER_EXISTS = new ErrorCode(1_001_001_001, "定时任务的处理器已经存在");
    ErrorCode JOB_CHANGE_STATUS_INVALID = new ErrorCode(1_001_001_002, "只允许修改为开启或者关闭状态");
    ErrorCode JOB_CHANGE_STATUS_EQUALS = new ErrorCode(1_001_001_003, "定时任务已经处于该状态，无需修改");
    ErrorCode JOB_UPDATE_ONLY_NORMAL_STATUS = new ErrorCode(1_001_001_004, "只有开启状态的任务，才可以修改");
    ErrorCode JOB_CRON_EXPRESSION_VALID = new ErrorCode(1_001_001_005, "CRON 表达式不正确");
    ErrorCode JOB_HANDLER_BEAN_NOT_EXISTS = new ErrorCode(1_001_001_006, "定时任务的处理器 Bean 不存在，注意 Bean 默认首字母小写");
    ErrorCode JOB_HANDLER_BEAN_TYPE_ERROR = new ErrorCode(1_001_001_007, "定时任务的处理器 Bean 类型不正确，未实现 JobHandler 接口");

    // ========== API 错误日志 1-001-002-000 ==========
    ErrorCode API_ERROR_LOG_NOT_FOUND = new ErrorCode(1_001_002_000, "API 错误日志不存在");
    ErrorCode API_ERROR_LOG_PROCESSED = new ErrorCode(1_001_002_001, "API 错误日志已处理");

    // ========= 文件相关 1-001-003-000 =================
    ErrorCode FILE_PATH_EXISTS = new ErrorCode(1_001_003_000, "文件路径已存在");
    ErrorCode FILE_NOT_EXISTS = new ErrorCode(1_001_003_001, "文件不存在");
    ErrorCode FILE_IS_EMPTY = new ErrorCode(1_001_003_002, "文件为空");
    ErrorCode FILE_ANONYMOUS_GET_DENIED = new ErrorCode(1_001_003_003, "该存储不支持匿名读取");

    // ========== 文件配置 1-001-006-000 ==========
    ErrorCode FILE_CONFIG_NOT_EXISTS = new ErrorCode(1_001_006_000, "文件配置不存在");
    ErrorCode FILE_CONFIG_DELETE_FAIL_MASTER = new ErrorCode(1_001_006_001, "该文件配置不允许删除，原因：它是主配置，删除会导致无法上传文件");

    // ========== 分页查询配置 使用 1_001_011-000 号段 ==========
    ErrorCode CONFIG_PAGING_NOT_EXISTS = new ErrorCode(1_001_011001, "分页查询配置不存在");
    ErrorCode CONFIG_PAGING_SAVE_BATCH_ERROR = new ErrorCode(1_001_011002, "分页查询配置批量添加出错");
    ErrorCode CONFIG_PAGING_UPDATE_BATCH_ERROR = new ErrorCode(1_001_011003, "分页查询配置批量修改出错");
    ErrorCode CONFIG_PAGING_DELETE_BATCH_ERROR = new ErrorCode(1_001_011004, "分页查询配置批量删除出错");
    ErrorCode CONFIG_PAGING_IMPORT_LIST_IS_EMPTY = new ErrorCode(1_001_011005, "导入分页查询配置数据不能为空");
    ErrorCode CONFIG_PAGING_USER_ID_IS_EMPTY = new ErrorCode(1_001_011006, "用户ID不能为空");

    // ========== 行政区划 使用 1_001_012-000 号段 ==========
    ErrorCode AREA_DISTRICT_NOT_EXISTS = new ErrorCode(1_001_012001, "行政区划不存在");
    ErrorCode AREA_DISTRICT_SAVE_BATCH_ERROR = new ErrorCode(1_001_012002, "行政区划批量添加出错");
    ErrorCode AREA_DISTRICT_UPDATE_BATCH_ERROR = new ErrorCode(1_001_012003, "行政区划批量修改出错");
    ErrorCode AREA_DISTRICT_DELETE_BATCH_ERROR = new ErrorCode(1_001_012004, "行政区划批量删除出错");
    ErrorCode AREA_DISTRICT_IMPORT_LIST_IS_EMPTY = new ErrorCode(1_001_012005, "导入行政区划数据不能为空");

    // ========== 街道社区 使用 1_001_013-000 号段 ==========
    ErrorCode AREA_STREET_NOT_EXISTS = new ErrorCode(1_001_013001, "街道社区不存在");
    ErrorCode AREA_STREET_SAVE_BATCH_ERROR = new ErrorCode(1_001_013002, "街道社区批量添加出错");
    ErrorCode AREA_STREET_UPDATE_BATCH_ERROR = new ErrorCode(1_001_013003, "街道社区批量修改出错");
    ErrorCode AREA_STREET_DELETE_BATCH_ERROR = new ErrorCode(1_001_013004, "街道社区批量删除出错");
    ErrorCode AREA_STREET_IMPORT_LIST_IS_EMPTY = new ErrorCode(1_001_013005, "导入街道社区数据不能为空");

    // ========== 短信渠道 1-001-014-000 ==========
    ErrorCode SMS_CHANNEL_NOT_EXISTS = new ErrorCode(1_001_014_000, "短信渠道不存在");
    ErrorCode SMS_CHANNEL_DISABLE = new ErrorCode(1_001_014_001, "短信渠道不处于开启状态，不允许选择");
    ErrorCode SMS_CHANNEL_HAS_CHILDREN = new ErrorCode(1_001_014_002, "无法删除，该短信渠道还有短信模板");

    // ========== 短信模板 1-001-015-000 ==========
    ErrorCode SMS_TEMPLATE_NOT_EXISTS = new ErrorCode(1_001_015_000, "短信模板不存在");
    ErrorCode SMS_TEMPLATE_CODE_DUPLICATE = new ErrorCode(1_001_015_001, "已经存在编码为【{}】的短信模板");
    ErrorCode SMS_TEMPLATE_API_ERROR = new ErrorCode(1_001_015_002, "短信 API 模板调用失败，原因是：{}");
    ErrorCode SMS_TEMPLATE_API_AUDIT_CHECKING = new ErrorCode(1_001_015_003, "短信 API 模版无法使用，原因：审批中");
    ErrorCode SMS_TEMPLATE_API_AUDIT_FAIL = new ErrorCode(1_001_015_004, "短信 API 模版无法使用，原因：审批不通过，{}");
    ErrorCode SMS_TEMPLATE_API_NOT_FOUND = new ErrorCode(1_001_015_005, "短信 API 模版无法使用，原因：模版不存在");

    // ========== 短信发送 1-001-016-000 ==========
    ErrorCode SMS_SEND_MOBILE_NOT_EXISTS = new ErrorCode(1_001_016_000, "手机号不存在");
    ErrorCode SMS_SEND_MOBILE_TEMPLATE_PARAM_MISS = new ErrorCode(1_001_016_001, "模板参数({})缺失");
    ErrorCode SMS_SEND_TEMPLATE_NOT_EXISTS = new ErrorCode(1_001_016_002, "短信模板不存在");

    // ========== 短信验证码 1-001-017-000 ==========
    ErrorCode SMS_CODE_NOT_FOUND = new ErrorCode(1_001_017_000, "验证码不存在");
    ErrorCode SMS_CODE_EXPIRED = new ErrorCode(1_001_017_001, "验证码已过期");
    ErrorCode SMS_CODE_USED = new ErrorCode(1_001_017_002, "验证码已使用");
    ErrorCode SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_DAY = new ErrorCode(1_001_017_004, "超过每日短信发送数量");
    ErrorCode SMS_CODE_SEND_TOO_FAST = new ErrorCode(1_001_017_005, "短信发送过于频繁");
    /** 对外不暴露按 IP，避免给刷子提示绕过方式 */
    ErrorCode SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_HOUR_PER_IP = new ErrorCode(1_001_017_006, "发送过于频繁，请稍后再试");
    ErrorCode SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_DAY_PER_IP = new ErrorCode(1_001_017_007, "超过每日短信发送数量");
}
