package io.github.portaldalaran.kalimdor.framework.oss.core.enums;


import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClient;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClientConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.ftp.FtpOSSClient;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.ftp.FtpOSSClientConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.local.LocalOSSClient;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.local.LocalOSSClientConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.s3.S3OSSClient;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.s3.S3OSSClientConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.sftp.SftpOSSClient;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.sftp.SftpOSSClientConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 文件存储器枚举
 *
 * @author aohee@163.com
 */
@AllArgsConstructor
@Getter
public enum OSSStorageEnum {

    LOCAL(10, LocalOSSClientConfig.class, LocalOSSClient.class),
    FTP(11, FtpOSSClientConfig.class, FtpOSSClient.class),
    SFTP(12, SftpOSSClientConfig.class, SftpOSSClient.class),
    S3(20, S3OSSClientConfig.class, S3OSSClient.class),
    ;

    /**
     * 存储器
     */
    private final Integer storage;

    /**
     * 配置类
     */
    private final Class<? extends OSSClientConfig> configClass;
    /**
     * 客户端类
     */
    private final Class<? extends OSSClient> clientClass;

    public static OSSStorageEnum getByStorage(Integer storage) {
        return Arrays.stream(values()).filter(o -> o.getStorage().equals(storage)).findFirst().orElse(null);
    }

}
