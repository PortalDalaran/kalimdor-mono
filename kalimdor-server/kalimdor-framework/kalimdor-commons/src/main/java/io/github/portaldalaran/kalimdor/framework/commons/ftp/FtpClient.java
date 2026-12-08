package io.github.portaldalaran.kalimdor.framework.commons.ftp;

import io.github.portaldalaran.kalimdor.framework.commons.exception.CommonException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;

import java.io.*;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * FTP客户端工具类
 * <p>
 * 基于Apache Commons Net实现FTP操作，支持上传、下载、删除等功能
 * </p>
 *
 * @author aohee@163.com
 */
@Slf4j
public class FtpClient implements Closeable {
    private final FTPClient ftpClient;
    private final FtpConfig config;
    private boolean isConnected = false;

    /**
     * 构造函数
     *
     * @param config FTP配置
     */
    public FtpClient(FtpConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("FTP config cannot be null");
        }
        this.config = config;
        this.ftpClient = createFTPClient();
    }

    /**
     * 创建并初始化FTPClient
     *
     * @return FTPClient实例
     */
    private FTPClient createFTPClient() {
        FTPClient client = new FTPClient();
        // 设置连接超时
        client.setConnectTimeout(config.getTimeout());
        // 设置数据连接超时
        client.setDataTimeout(Duration.of(config.getDataTimeout(), ChronoUnit.MILLIS));
        // 设置字符编码
        client.setControlEncoding(config.getCharset());
        // 设置保持连接
        long keepAliveTimeout = config.isKeepAlive() ? 300 : 0;
        client.setControlKeepAliveTimeout(Duration.of(keepAliveTimeout, ChronoUnit.SECONDS));
        return client;
    }

    /**
     * 连接到FTP服务器
     *
     * @return 连接是否成功
     *
     */
    public boolean connect() {
        if (isConnected) {
            return true;
        }

        try {
            // 连接FTP服务器
            ftpClient.connect(config.getHost(), config.getPort());

            // 验证连接是否成功
            int replyCode = ftpClient.getReplyCode();
            if (!FTPReply.isPositiveCompletion(replyCode)) {
                ftpClient.disconnect();
                throw new CommonException("FTP server refused connection, reply code: " + replyCode);
            }

            // 登录FTP服务器
            if (!ftpClient.login(config.getUser(), config.getPassword())) {
                ftpClient.disconnect();
                throw new CommonException("FTP login failed");
            }

            // 设置文件类型为二进制
            ftpClient.setFileType(FTPClient.BINARY_FILE_TYPE);
            ftpClient.enterLocalActiveMode();
            // 设置传输模式 @see FTP.
            ftpClient.setFileTransferMode(config.getMode());

            // 设置初始路径
            if (config.getPath() != null && !config.getPath().isEmpty()) {
                if (!ftpClient.changeWorkingDirectory(config.getPath())) {
                    throw new CommonException("Failed to change directory to: " + config.getPath());
                }
            }

            isConnected = true;
            log.debug("Connected to FTP server: {}:{}", config.getHost(), config.getPort());
            return true;
        } catch (IOException e) {
            close();
            throw new CommonException("Failed to connect to FTP server: " + config.getHost() + ":" + config.getPort(), e);
        }
    }

    /**
     * 断开连接
     */
    @Override
    public void close() {
        if (ftpClient.isConnected()) {
            try {
                ftpClient.logout();
                ftpClient.disconnect();
                isConnected = false;
                log.debug("Disconnected from FTP server: {}:{}", config.getHost(), config.getPort());
            } catch (IOException e) {
                log.warn("Failed to disconnect from FTP server", e);
            }
        }
    }

    /**
     * 获取当前工作目录
     *
     * @return 当前工作目录
     *
     */
    public String pwd() {
        ensureConnected();
        try {
            return ftpClient.printWorkingDirectory();
        } catch (IOException e) {
            throw new CommonException("Failed to get current directory", e);
        }
    }

    /**
     * 切换目录
     *
     * @param path 目标路径
     * @return 是否切换成功
     */
    public boolean cd(String path) {
        ensureConnected();
        try {
            return ftpClient.changeWorkingDirectory(path);
        } catch (IOException e) {
            throw new CommonException("Failed to change directory to: " + path, e);
        }
    }

    /**
     * 创建目录
     *
     * @param dirPath 目录路径
     * @return 是否创建成功
     */
    public boolean mkdir(String dirPath) {
        ensureConnected();
        try {
            return ftpClient.makeDirectory(dirPath);
        } catch (IOException e) {
            throw new CommonException("Failed to create directory: " + dirPath, e);
        }
    }

    /**
     * 创建多级目录
     *
     * @param dirPath 多级目录路径
     * @return 是否创建成功
     */
    public boolean mkdirs(String dirPath) {
        ensureConnected();
        if (dirPath == null || dirPath.isEmpty()) {
            return false;
        }

        // 标准化路径分隔符
        dirPath = dirPath.replace('\\', '/');
        String[] dirs = dirPath.split("/");
        String currentDir = pwd();

        try {
            for (String dir : dirs) {
                if (dir.isEmpty()) {
                    continue;
                }
                if (!ftpClient.changeWorkingDirectory(dir)) {
                    if (!ftpClient.makeDirectory(dir)) {
                        throw new CommonException("Failed to create directory: " + dir);
                    }
                    if (!ftpClient.changeWorkingDirectory(dir)) {
                        throw new CommonException("Failed to enter directory: " + dir);
                    }
                }
            }
            // 切换回原目录
            ftpClient.changeWorkingDirectory(currentDir);
            return true;
        } catch (IOException e) {
            throw new CommonException("Failed to create directories: " + dirPath, e);
        }
    }

    /**
     * 删除目录
     *
     * @param dirPath 目录路径
     * @return 是否删除成功
     */
    public boolean rmdir(String dirPath) {
        ensureConnected();
        try {
            return ftpClient.removeDirectory(dirPath);
        } catch (IOException e) {
            throw new CommonException("Failed to remove directory: " + dirPath, e);
        }
    }

    /**
     * 上传文件
     *
     * @param localFile  本地文件
     * @param remotePath 远程路径
     * @return 是否上传成功
     */
    public boolean upload(File localFile, String remotePath) {
        if (localFile == null || !localFile.exists()) {
            throw new IllegalArgumentException("Local file does not exist: " + localFile);
        }

        ensureConnected();
        try (InputStream is = new FileInputStream(localFile)) {
            // 确保远程目录存在
            String remoteDir = getParentPath(remotePath);
            if (remoteDir != null && !remoteDir.isEmpty()) {
                mkdirs(remoteDir);
            }
            return ftpClient.storeFile(remotePath, is);
        } catch (IOException e) {
            throw new CommonException("Failed to upload file: " + localFile.getName() + " to " + remotePath, e);
        }
    }

    /**
     * 上传文件
     *
     * @param inputStream 本地文件
     * @param remotePath  远程路径
     * @return 是否上传成功
     */
    public boolean upload(InputStream inputStream, String remotePath) {
        ensureConnected();
        try {
            // 确保远程目录存在
            String remoteDir = getParentPath(remotePath);
            if (remoteDir != null && !remoteDir.isEmpty()) {
                mkdirs(remoteDir);
            }
            return ftpClient.storeFile(remotePath, inputStream);
        } catch (IOException e) {
            throw new CommonException("Failed to upload file  to " + remotePath, e);
        }
    }

    /**
     * 上传文件
     *
     * @param localFilePath 本地文件路径
     * @param remotePath    远程路径
     * @return 是否上传成功
     */
    public boolean upload(String localFilePath, String remotePath) {
        return upload(new File(localFilePath), remotePath);
    }

    /**
     * 下载文件
     *
     * @param remotePath 远程文件路径
     * @param localFile  本地文件
     * @return 是否下载成功
     */
    public boolean download(String remotePath, File localFile) {
        ensureConnected();

        // 确保本地目录存在
        File parentDir = localFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (OutputStream os = new FileOutputStream(localFile)) {
            return ftpClient.retrieveFile(remotePath, os);
        } catch (IOException e) {
            throw new CommonException("Failed to download file: " + remotePath + " to " + localFile.getPath(), e);
        }
    }

    /**
     * 下载文件
     *
     * @param remotePath 远程文件路径
     * @param fileOS     输出流
     * @return 是否下载成功
     */
    public boolean download(String remotePath, OutputStream fileOS) {
        ensureConnected();
        try {
            return ftpClient.retrieveFile(remotePath, fileOS);
        } catch (IOException e) {
            throw new CommonException("Failed to download file: " + remotePath, e);
        }
    }

    /**
     * 下载文件
     *
     * @param remotePath    远程文件路径
     * @param localFilePath 本地文件路径
     * @return 是否下载成功
     */
    public boolean download(String remotePath, String localFilePath) {
        return download(remotePath, new File(localFilePath));
    }

    /**
     * 删除文件
     *
     * @param remotePath 远程文件路径
     * @return 是否删除成功
     */
    public boolean delete(String remotePath) {
        ensureConnected();
        try {
            return ftpClient.deleteFile(remotePath);
        } catch (IOException e) {
            throw new CommonException("Failed to delete file: " + remotePath, e);
        }
    }

    /**
     * 重命名文件
     *
     * @param oldName 旧文件名
     * @param newName 新文件名
     * @return 是否重命名成功
     */
    public boolean rename(String oldName, String newName) {
        ensureConnected();
        try {
            return ftpClient.rename(oldName, newName);
        } catch (IOException e) {
            throw new CommonException("Failed to rename file: " + oldName + " to " + newName, e);
        }
    }

    /**
     * 列出目录下的文件和子目录
     *
     * @param path 目录路径，null表示当前目录
     * @return 文件和目录列表
     */
    public List<String> listNames(String path) {
        ensureConnected();
        try {
            String[] names = ftpClient.listNames(path);
            List<String> result = new ArrayList<>();
            if (names != null) {
                for (String name : names) {
                    result.add(name);
                }
            }
            return result;
        } catch (IOException e) {
            throw new CommonException("Failed to list files in directory: " + path, e);
        }
    }

    /**
     * 列出目录下的文件和子目录详情
     *
     * @param path 目录路径，null表示当前目录
     * @return FTPFile列表
     */
    public List<FTPFile> listFiles(String path) {
        ensureConnected();
        try {
            FTPFile[] files = ftpClient.listFiles(path);
            List<FTPFile> result = new ArrayList<>();
            if (files != null) {
                for (FTPFile file : files) {
                    result.add(file);
                }
            }
            return result;
        } catch (IOException e) {
            throw new CommonException("Failed to list file details in directory: " + path, e);
        }
    }

    /**
     * 检查文件或目录是否存在
     *
     * @param path 远程路径
     * @return 是否存在
     * @throws CommonException FTP操作异常
     */
    public boolean exists(String path) {
        ensureConnected();
        try {
            // 尝试切换到目录或获取文件信息
            FTPFile[] files = ftpClient.listFiles(path);
            return files != null && files.length > 0;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 获取文件大小
     *
     * @param filePath 文件路径
     * @return 文件大小（字节）
     */
    public long getFileSize(String filePath) {
        ensureConnected();
        try {
            FTPFile[] files = ftpClient.listFiles(filePath);
            if (files != null && files.length > 0) {
                return files[0].getSize();
            }
            throw new CommonException("File not found: " + filePath);
        } catch (IOException e) {
            throw new CommonException("Failed to get file size: " + filePath, e);
        }
    }

    /**
     * 确保已连接
     *
     */
    private void ensureConnected() {
        if (!isConnected) {
            connect();
        }
    }

    /**
     * 获取父路径
     *
     * @param path 文件路径
     * @return 父路径
     */
    private String getParentPath(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        int lastSepIndex = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        if (lastSepIndex == -1) {
            return null;
        }
        return path.substring(0, lastSepIndex);
    }

    /**
     * 判断是否已连接
     *
     * @return 是否已连接
     */
    public boolean isConnected() {
        return isConnected && ftpClient.isConnected();
    }

    /**
     * 获取原始FTPClient实例，用于高级操作
     *
     * @return FTPClient实例
     */
    public FTPClient getClient() {
        return ftpClient;
    }
}