package io.github.portaldalaran.kalimdor.framework.commons.ftp;

import lombok.Data;
import org.apache.commons.net.ftp.FTP;

/**
 * FTP配置类
 * <p>
 * 用于存储FTP连接的配置信息
 * </p>
 *
 * @author aohee@163.com
 */
@Data
public class FtpConfig {

    /**
     * FTP服务器主机地址
     */
    private String host;

    /**
     * FTP服务器端口，默认21
     */
    private int port = 21;

    /**
     * 用户名
     */
    private String user;

    /**
     * 密码
     */
    private String password;

    /**
     * 连接超时时间（毫秒），默认30000
     */
    private int timeout = 30000;

    /**
     * 数据连接超时（毫秒），默认30000
     */
    private int dataTimeout = 30000;

    /**
     * 编码，默认UTF-8
     */
    private String charset = "UTF-8";

    /**
     * FTP模式
     * STREAM_TRANSFER_MODE 流模式（Stream Mode）。数据以连续的字节流形式通过数据连接进行传输。
     * BLOCK_TRANSFER_MODE 块模式（Block Mode）。数据以固定大小的块进行传输，每个块的大小由FTP服务器指定。
     * COMPRESSED_TRANSFER_MODE 压缩模式（Compressed Transfer Mode）。数据在传输前会被压缩，以减少网络流量。
     */
    private int mode = FTP.STREAM_TRANSFER_MODE;

    /**
     * 是否保持连接，默认true
     */
    private boolean keepAlive = true;

    /**
     * 是否启用SSL，默认false
     */
    private boolean ssl = false;

    /**
     * 初始化路径
     */
    private String path;
}