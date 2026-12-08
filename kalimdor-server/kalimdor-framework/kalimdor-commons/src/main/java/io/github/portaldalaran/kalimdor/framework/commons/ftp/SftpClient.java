package io.github.portaldalaran.kalimdor.framework.commons.ftp;

import com.jcraft.jsch.*;
import io.github.portaldalaran.kalimdor.framework.commons.exception.CommonException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

/**
 * SFTP客户端工具类
 * <p>
 * 基于JSch实现SFTP操作，支持上传、下载、删除等功能
 * </p>
 *
 * @author aohee@163.com
 */
@Slf4j
public class SftpClient implements Closeable {
    private final Session session;
    private ChannelSftp channelSftp;
    private final SftpConfig config;
    private boolean isConnected = false;

    static {
        // 某些旧的 sftp 服务器仅支持 ssh-dss 协议，该协议并不安全，默认不支持该协议，按需添加
        JSch.setConfig("server_host_key", JSch.getConfig("server_host_key") + ",ssh-dss");
    }

    /**
     * 构造函数
     *
     * @param config SFTP配置
     */
    public SftpClient(SftpConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("SFTP config cannot be null");
        }
        this.config = config;
        this.session = createSession();
    }

    /**
     * 创建并初始化Session
     *
     * @return Session实例
     */
    private Session createSession() {
        try {
            JSch jsch = new JSch();

            // 如果配置了私钥路径，则使用私钥认证
            if (config.getPrivateKey() != null && !config.getPrivateKey().isEmpty()) {
                if (config.getPassphrase() != null && !config.getPassphrase().isEmpty()) {
                    jsch.addIdentity(config.getPrivateKey(), config.getPassphrase());
                } else {
                    jsch.addIdentity(config.getPrivateKey());
                }
            }

            Session session = jsch.getSession(config.getUser(), config.getHost(), config.getPort());

            // 如果配置了密码，则使用密码认证
            if (config.getPassword() != null && !config.getPassword().isEmpty()) {
                session.setPassword(config.getPassword());
            }

            // 设置连接超时
            session.setTimeout(config.getTimeout());

            // 设置第一次登录的时候提示，可选值：(ask | yes | no)
            session.setConfig("StrictHostKeyChecking", "no");
            // 设置登录认证方式，跳过Kerberos身份验证
//            session.setConfig("PreferredAuthentications","publickey,keyboard-interactive,password");


            return session;
        } catch (JSchException e) {
            throw new CommonException("Failed to create SFTP session", e);
        }
    }

    /**
     * 连接到SFTP服务器
     *
     * @return 连接是否成功
     */
    public boolean connect() {
        if (isConnected) {
            return true;
        }

        try {
            // 连接SFTP服务器
            session.connect();

            // 打开SFTP通道
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();

            // 设置初始路径
            if (config.getPath() != null && !config.getPath().isEmpty()) {
                channelSftp.cd(config.getPath());
            }

            isConnected = true;
            log.debug("Connected to SFTP server: {}:{}", config.getHost(), config.getPort());
            return true;
        } catch (JSchException | SftpException e) {
            close();
            throw new CommonException("Failed to connect to SFTP server: " + config.getHost() + ":" + config.getPort(), e);
        }
    }

    /**
     * 断开连接
     */
    @Override
    public void close() {
        if (channelSftp != null && channelSftp.isConnected()) {
            try {
                channelSftp.disconnect();
                log.debug("SFTP channel disconnected");
            } catch (Exception e) {
                log.warn("Failed to disconnect SFTP channel", e);
            }
        }

        if (session != null && session.isConnected()) {
            try {
                session.disconnect();
                isConnected = false;
                log.debug("SFTP session disconnected");
            } catch (Exception e) {
                log.warn("Failed to disconnect SFTP session", e);
            }
        }
    }

    /**
     * 获取当前工作目录
     *
     * @return 当前工作目录
     */
    public String pwd() {
        ensureConnected();
        try {
            return channelSftp.pwd();
        } catch (Exception e) {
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
            channelSftp.cd(path);
            return true;
        } catch (Exception e) {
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
            channelSftp.mkdir(dirPath);
            return true;
        } catch (Exception e) {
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

        try {
            String currentDir = pwd();
            for (String dir : dirs) {
                if (dir.isEmpty()) {
                    continue;
                }
                try {
                    channelSftp.cd(dir);
                } catch (Exception e) {
                    // 目录不存在，创建它
                    channelSftp.mkdir(dir);
                    channelSftp.cd(dir);
                }
            }
            // 切换回原目录
            channelSftp.cd(currentDir);
            return true;
        } catch (Exception e) {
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
            channelSftp.rmdir(dirPath);
            return true;
        } catch (Exception e) {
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
            channelSftp.put(is, remotePath);
            return true;
        } catch (Exception e) {
            throw new CommonException("Failed to upload file: " + localFile.getName() + " to " + remotePath, e);
        }
    }

    /**
     * 上传文件
     *
     * @param inputStream 本地文件输入流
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
            channelSftp.put(inputStream, remotePath);
            return true;
        } catch (Exception e) {
            throw new CommonException("Failed to upload file to " + remotePath, e);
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
            channelSftp.get(remotePath, os);
            return true;
        } catch (Exception e) {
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
            channelSftp.get(remotePath, fileOS);
            return true;
        } catch (Exception e) {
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
            channelSftp.rm(remotePath);
            return true;
        } catch (Exception e) {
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
            channelSftp.rename(oldName, newName);
            return true;
        } catch (Exception e) {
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
            Vector<ChannelSftp.LsEntry> entries = channelSftp.ls(path);
            List<String> result = new ArrayList<>();
            if (entries != null) {
                for (ChannelSftp.LsEntry entry : entries) {
                    result.add(entry.getFilename());
                }
            }
            return result;
        } catch (Exception e) {
            throw new CommonException("Failed to list files in directory: " + path, e);
        }
    }

    /**
     * 列出目录下的文件和子目录详情
     *
     * @param path 目录路径，null表示当前目录
     * @return LsEntry列表
     */
    public List<ChannelSftp.LsEntry> listFiles(String path) {
        ensureConnected();
        try {
            Vector<ChannelSftp.LsEntry> entries = channelSftp.ls(path);
            List<ChannelSftp.LsEntry> result = new ArrayList<>();
            if (entries != null) {
                result.addAll(entries);
            }
            return result;
        } catch (Exception e) {
            throw new CommonException("Failed to list file details in directory: " + path, e);
        }
    }

    /**
     * 检查文件或目录是否存在
     *
     * @param path 远程路径
     * @return 是否存在
     */
    public boolean exists(String path) {
        ensureConnected();
        try {
            channelSftp.lstat(path);
            return true;
        } catch (Exception e) {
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
            SftpATTRS attrs = channelSftp.lstat(filePath);
            return attrs.getSize();
        } catch (Exception e) {
            throw new CommonException("Failed to get file size: " + filePath, e);
        }
    }

    /**
     * 确保已连接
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
        if (path == null || StringUtils.isBlank(path)) {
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
        return isConnected && session.isConnected() && channelSftp.isConnected();
    }

    /**
     * 获取原始ChannelSftp实例，用于高级操作
     *
     * @return ChannelSftp实例
     */
    public ChannelSftp getClient() {
        return channelSftp;
    }
}