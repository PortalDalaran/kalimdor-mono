package io.github.portaldalaran.kalimdor.framework.oss.core.client.ftp;


import io.github.portaldalaran.kalimdor.framework.commons.exception.CommonException;
import io.github.portaldalaran.kalimdor.framework.commons.ftp.FtpClient;
import io.github.portaldalaran.kalimdor.framework.commons.ftp.FtpConfig;
import io.github.portaldalaran.kalimdor.framework.commons.text.StringConstants;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.AbstractOSSClient;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.text.MessageFormat;

/**
 * Ftp 文件客户端
 *
 * @author 芋道源码
 */
public class FtpOSSClient extends AbstractOSSClient<FtpOSSClientConfig> {

    /**
     * 连接超时时间，单位：毫秒
     */
    private static final int CONNECTION_TIMEOUT = 3000;
    /**
     * 读写超时时间，单位：毫秒
     */
    private static final int SO_TIMEOUT = 10000;

    private FtpClient ftp;

    public FtpOSSClient(Long id, FtpOSSClientConfig config) {
        super(id, config);
    }

    @Override
    protected void doInit() {
        FtpConfig ftpConfig = new FtpConfig();
        ftpConfig.setHost(config.getHost());
        ftpConfig.setPort(config.getPort());
        ftpConfig.setUser(config.getUsername());
        ftpConfig.setPassword(config.getPassword());
        ftpConfig.setTimeout(CONNECTION_TIMEOUT);
        ftpConfig.setDataTimeout(SO_TIMEOUT);
        ftp = new FtpClient(ftpConfig);
    }

    @Override
    public String upload(byte[] content, String path, String type) {
        // 执行写入
        String filePath = getFilePath(path);
        boolean success = ftp.upload(new ByteArrayInputStream(content), filePath);
        if (!success) {
            throw new CommonException(MessageFormat.format("上传文件到目标目录 ({0}) 失败", filePath));
        }
        // 拼接返回路径
        return getStableUrl(path);
    }

    @Override
    public String getStableUrl(String path) {
        return super.formatFileUrl(config.getDomain(), path);
    }

    @Override
    public void delete(String path) {
        String filePath = getFilePath(path);
        ftp.delete(filePath);
    }

    @Override
    public byte[] getContent(String path) {
        String filePath = getFilePath(path);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        ftp.download(filePath, out);
        return out.toByteArray();
    }

    private String getFilePath(String path) {
        return config.getBasePath() + StringConstants.SLASH + path;
    }


}
