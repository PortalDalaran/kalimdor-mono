package io.github.portaldalaran.kalimdor.infra.dal.redis;

/**
 * Infra Redis Key 枚举类
 *
 * @author aohee@163.com
 */
public interface RedisKeyConstants {

    /**
     * 短信模版的缓存
     * <p>
     * KEY 格式：sms_template:{id}
     * VALUE 数据格式：String 模版信息
     */
    String SMS_TEMPLATE = "sms_template";

    /**
     * 短信验证码：同一 IP 整点小时发送计数
     * <p>
     * KEY 格式：sms_code:ip:hour:{ip}:{yyyyMMddHH}
     * VALUE：发送次数
     */
    String SMS_CODE_IP_HOUR = "sms_code:ip:hour:%s:%s";

    /**
     * 短信验证码：同一 IP 自然日发送计数
     * <p>
     * KEY 格式：sms_code:ip:day:{ip}:{yyyyMMdd}
     * VALUE：发送次数
     */
    String SMS_CODE_IP_DAY = "sms_code:ip:day:%s:%s";

}
