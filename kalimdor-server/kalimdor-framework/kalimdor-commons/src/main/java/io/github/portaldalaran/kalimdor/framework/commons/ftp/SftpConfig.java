package io.github.portaldalaran.kalimdor.framework.commons.ftp;

import lombok.Data;

/**
 * SFTP配置类
 * <p>
 * 用于存储SFTP连接的配置信息
 * </p>
 *
 * @author aohee@163.com
 */
@Data
public class SftpConfig {

    /**
     * SFTP服务器主机地址
     */
    private String host;

    /**
     * SFTP服务器端口，默认22
     */
    private int port = 22;

    /**
     * 用户名
     */
    private String user;

    /**
     * 密码
     */
    private String password;

    /**
     * 私钥路径
     */
    private String privateKey;

    /**
     * 私钥密码
     */
    private String passphrase;

    /**
     * 连接超时时间（毫秒），默认30000
     */
    private int timeout = 30000;

    /**
     * 编码，默认UTF-8
     */
    private String charset = "UTF-8";

    /**
     * 是否保持连接，默认true
     */
    private boolean keepAlive = true;

    /**
     * 初始化路径
     */
    private String path;
}