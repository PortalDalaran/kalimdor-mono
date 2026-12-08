package io.github.portaldalaran.kalimdor.framework.oss.core.client.sftp;


import io.github.portaldalaran.kalimdor.framework.commons.exception.CommonException;
import io.github.portaldalaran.kalimdor.framework.commons.file.FileUtils;
import io.github.portaldalaran.kalimdor.framework.commons.ftp.SftpClient;
import io.github.portaldalaran.kalimdor.framework.commons.ftp.SftpConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.AbstractOSSClient;

import java.io.File;
import java.text.MessageFormat;

/**
 * Sftp 文件客户端
 *
 * @author 芋道源码
 */
public class SftpOSSClient extends AbstractOSSClient<SftpOSSClientConfig> {

    /**
     * 连接超时时间，单位：毫秒
     */
    private static final int CONNECTION_TIMEOUT = 3000;
    /**
     * 读写超时时间，单位：毫秒
     */
    private static final int SO_TIMEOUT = 10000;

    private SftpClient sftp;

    public SftpOSSClient(Long id, SftpOSSClientConfig config) {
        super(id, config);
    }

    @Override
    protected void doInit() {
        // 初始化 Sftp 对象
        SftpConfig sftpConfig = new SftpConfig();
        sftpConfig.setHost(config.getHost());
        sftpConfig.setPort(config.getPort());
        sftpConfig.setUser(config.getUsername());
        sftpConfig.setPassword(config.getPassword());
        sftpConfig.setTimeout(CONNECTION_TIMEOUT);
        this.sftp = new SftpClient(sftpConfig);
    }

    @Override
    public String upload(byte[] content, String path, String type) {
        // 执行写入
        String filePath = getFilePath(path);

        File file = FileUtils.createTempFile(content);
        boolean success = sftp.upload(file, filePath);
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
        sftp.delete(filePath);
    }

    @Override
    public byte[] getContent(String path) {
        String filePath = getFilePath(path);
        File destFile = FileUtils.createTempFile();
        sftp.download(filePath, destFile);
        return FileUtils.readBytes(destFile);
    }

    private String getFilePath(String path) {
        return config.getBasePath() + File.separator + path;
    }


}
