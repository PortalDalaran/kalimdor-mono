package io.github.portaldalaran.kalimdor.framework.oss.core.client.local;


import io.github.portaldalaran.kalimdor.framework.commons.exception.CommonException;
import io.github.portaldalaran.kalimdor.framework.commons.file.FileUtils;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.AbstractOSSClient;

import java.io.File;

/**
 * 本地文件客户端
 *
 * @author 芋道源码
 */
public class LocalOSSClient extends AbstractOSSClient<LocalOSSClientConfig> {

    public LocalOSSClient(Long id, LocalOSSClientConfig config) {
        super(id, config);
    }

    @Override
    protected void doInit() {
    }

    @Override
    public String upload(byte[] content, String path, String type) {
        // 执行写入
        String filePath = getFilePath(path);
        FileUtils.writeBytes(content, filePath);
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
        FileUtils.delete(FileUtils.getAbsolutePath(filePath));
    }

    @Override
    public byte[] getContent(String path) {
        String filePath = getFilePath(path);
        try {
            return FileUtils.readBytes(filePath);
        } catch (CommonException ex) {
            if (ex.getMessage().startsWith("File not exist:")) {
                return null;
            }
            throw ex;
        }
    }

    private String getFilePath(String path) {
        return config.getBasePath() + File.separator + path;
    }

}
