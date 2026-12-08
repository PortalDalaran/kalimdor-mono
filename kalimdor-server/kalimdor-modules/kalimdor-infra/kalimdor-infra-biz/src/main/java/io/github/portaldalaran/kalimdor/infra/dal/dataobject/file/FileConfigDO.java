package io.github.portaldalaran.kalimdor.infra.dal.dataobject.file;


import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
import com.fasterxml.jackson.core.type.TypeReference;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.commons.text.CharSequenceUtils;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.dataobject.BaseDO;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClientConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.ftp.FtpOSSClientConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.local.LocalOSSClientConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.s3.S3OSSClientConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.sftp.SftpOSSClientConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.enums.OSSStorageEnum;
import io.github.portaldalaran.kalimdor.framework.tenant.core.aop.TenantIgnore;
import lombok.*;

import java.lang.reflect.Field;

/**
 * 文件配置表
 *
 * @author aohee@163.com
 */
@TableName(value = "infra_file_config", autoResultMap = true)
@KeySequence("infra_file_config_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TenantIgnore
public class FileConfigDO extends BaseDO {

    /**
     * 配置编号，数据库自增
     */
    private Long id;
    /**
     * 配置名
     */
    private String name;
    /**
     * 存储器
     * 枚举 {@link OSSStorageEnum}
     */
    private Integer storage;
    /**
     * 备注
     */
    private String remark;
    /**
     * 是否为主配置
     * 由于我们可以配置多个文件配置，默认情况下，使用主配置进行文件的上传
     */
    private Boolean master;

    /**
     * OSS客户端配置
     */
    @TableField(typeHandler = OSSClientConfigTypeHandler.class)
    private OSSClientConfig config;

    public static class OSSClientConfigTypeHandler extends AbstractJsonTypeHandler<Object> {

        public OSSClientConfigTypeHandler(Class<?> type) {
            super(type);
        }

        public OSSClientConfigTypeHandler(Class<?> type, Field field) {
            super(type, field);
        }

        @Override
        public Object parse(String json) {
            OSSClientConfig config = JsonUtils.parseObjectQuietly(json, new TypeReference<>() {
            });
            if (config != null) {
                return config;
            }

            // 兼容老版本的包路径
            String className = JsonUtils.parseObject(json, "@class", String.class);
            className = CharSequenceUtils.subAfter(className, ".", true);
            assert className != null;
            return switch (className) {
                case "FtpOSSClientConfig" -> JsonUtils.parseObject(json, FtpOSSClientConfig.class);
                case "LocalOSSClientConfig" -> JsonUtils.parseObject(json, LocalOSSClientConfig.class);
                case "SftpOSSClientConfig" -> JsonUtils.parseObject(json, SftpOSSClientConfig.class);
                case "S3OSSClientConfig" -> JsonUtils.parseObject(json, S3OSSClientConfig.class);
                default -> throw new IllegalArgumentException("未知的 FileClientConfig 类型：" + json);
            };
        }

        @Override
        public String toJson(Object obj) {
            return JsonUtils.toJsonString(obj);
        }

    }

}
