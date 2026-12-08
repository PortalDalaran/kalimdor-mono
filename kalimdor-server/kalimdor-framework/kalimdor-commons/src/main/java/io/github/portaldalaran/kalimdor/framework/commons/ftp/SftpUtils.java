package io.github.portaldalaran.kalimdor.framework.commons.ftp;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * SFTP工具类
 * <p>
 * 提供静态方法简化SFTP操作
 * </p>
 *
 * @author aohee@163.com
 */
public class SftpUtils {

    /**
     * SFTP默认端口
     */
    public static final int SFTP_DEFAULT_PORT = 22;

    /**
     * 创建SFTP客户端
     *
     * @param host     主机地址
     * @param port     端口号
     * @param username 用户名
     * @param password 密码
     * @return SftpClient实例
     */
    public static SftpClient newClient(String host, int port, String username, String password) {
        SftpConfig config = new SftpConfig();
        config.setHost(host);
        config.setPort(port);
        config.setUser(username);
        config.setPassword(password);
        return new SftpClient(config);
    }

    /**
     * 创建SFTP客户端（使用默认端口22）
     *
     * @param host     主机地址
     * @param username 用户名
     * @param password 密码
     * @return SftpClient实例
     */
    public static SftpClient newClient(String host, String username, String password) {
        return newClient(host, SFTP_DEFAULT_PORT, username, password);
    }

    /**
     * 创建SFTP客户端（使用私钥认证）
     *
     * @param host       主机地址
     * @param port       端口号
     * @param username   用户名
     * @param privateKey 私钥路径
     * @param passphrase 私钥密码（可选）
     * @return SftpClient实例
     */
    public static SftpClient newClientWithPrivateKey(String host, int port, String username, String privateKey, String passphrase) {
        SftpConfig config = new SftpConfig();
        config.setHost(host);
        config.setPort(port);
        config.setUser(username);
        config.setPrivateKey(privateKey);
        config.setPassphrase(passphrase);
        return new SftpClient(config);
    }

    /**
     * 创建SFTP客户端（使用私钥认证，默认端口22）
     *
     * @param host       主机地址
     * @param username   用户名
     * @param privateKey 私钥路径
     * @param passphrase 私钥密码（可选）
     * @return SftpClient实例
     */
    public static SftpClient newClientWithPrivateKey(String host, String username, String privateKey, String passphrase) {
        return newClientWithPrivateKey(host, SFTP_DEFAULT_PORT, username, privateKey, passphrase);
    }

    /**
     * 上传文件
     *
     * @param host       主机地址
     * @param port       端口号
     * @param username   用户名
     * @param password   密码
     * @param localFile  本地文件
     * @param remotePath 远程路径
     * @return 是否上传成功
     */
    public static boolean upload(String host, int port, String username, String password, File localFile, String remotePath) {
        try (SftpClient client = newClient(host, port, username, password)) {
            return client.upload(localFile, remotePath);
        }
    }

    /**
     * 上传文件（使用默认端口22）
     *
     * @param host       主机地址
     * @param username   用户名
     * @param password   密码
     * @param localFile  本地文件
     * @param remotePath 远程路径
     * @return 是否上传成功
     */
    public static boolean upload(String host, String username, String password, File localFile, String remotePath) {
        return upload(host, SFTP_DEFAULT_PORT, username, password, localFile, remotePath);
    }

    /**
     * 上传文件
     *
     * @param host          主机地址
     * @param port          端口号
     * @param username      用户名
     * @param password      密码
     * @param localFilePath 本地文件路径
     * @param remotePath    远程路径
     * @return 是否上传成功
     */
    public static boolean upload(String host, int port, String username, String password, String localFilePath, String remotePath) {
        try (SftpClient client = newClient(host, port, username, password)) {
            return client.upload(localFilePath, remotePath);
        }
    }

    /**
     * 上传文件（使用默认端口22）
     *
     * @param host          主机地址
     * @param username      用户名
     * @param password      密码
     * @param localFilePath 本地文件路径
     * @param remotePath    远程路径
     * @return 是否上传成功
     */
    public static boolean upload(String host, String username, String password, String localFilePath, String remotePath) {
        return upload(host, SFTP_DEFAULT_PORT, username, password, localFilePath, remotePath);
    }

    /**
     * 上传文件
     *
     * @param host        主机地址
     * @param port        端口号
     * @param username    用户名
     * @param password    密码
     * @param inputStream 本地文件输入流
     * @param remotePath  远程路径
     * @return 是否上传成功
     */
    public static boolean upload(String host, int port, String username, String password, InputStream inputStream, String remotePath) {
        try (SftpClient client = newClient(host, port, username, password)) {
            return client.upload(inputStream, remotePath);
        }
    }

    /**
     * 上传文件（使用默认端口22）
     *
     * @param host        主机地址
     * @param username    用户名
     * @param password    密码
     * @param inputStream 本地文件输入流
     * @param remotePath  远程路径
     * @return 是否上传成功
     */
    public static boolean upload(String host, String username, String password, InputStream inputStream, String remotePath) {
        return upload(host, SFTP_DEFAULT_PORT, username, password, inputStream, remotePath);
    }

    /**
     * 下载文件
     *
     * @param host       主机地址
     * @param port       端口号
     * @param username   用户名
     * @param password   密码
     * @param remotePath 远程文件路径
     * @param localFile  本地文件
     * @return 是否下载成功
     */
    public static boolean download(String host, int port, String username, String password, String remotePath, File localFile) {
        try (SftpClient client = newClient(host, port, username, password)) {
            return client.download(remotePath, localFile);
        }
    }

    /**
     * 下载文件（使用默认端口22）
     *
     * @param host       主机地址
     * @param username   用户名
     * @param password   密码
     * @param remotePath 远程文件路径
     * @param localFile  本地文件
     * @return 是否下载成功
     */
    public static boolean download(String host, String username, String password, String remotePath, File localFile) {
        return download(host, SFTP_DEFAULT_PORT, username, password, remotePath, localFile);
    }

    /**
     * 下载文件
     *
     * @param host          主机地址
     * @param port          端口号
     * @param username      用户名
     * @param password      密码
     * @param remotePath    远程文件路径
     * @param localFilePath 本地文件路径
     * @return 是否下载成功
     */
    public static boolean download(String host, int port, String username, String password, String remotePath, String localFilePath) {
        try (SftpClient client = newClient(host, port, username, password)) {
            return client.download(remotePath, localFilePath);
        }
    }

    /**
     * 下载文件（使用默认端口22）
     *
     * @param host          主机地址
     * @param username      用户名
     * @param password      密码
     * @param remotePath    远程文件路径
     * @param localFilePath 本地文件路径
     * @return 是否下载成功
     */
    public static boolean download(String host, String username, String password, String remotePath, String localFilePath) {
        return download(host, SFTP_DEFAULT_PORT, username, password, remotePath, localFilePath);
    }

    /**
     * 下载文件
     *
     * @param host       主机地址
     * @param port       端口号
     * @param username   用户名
     * @param password   密码
     * @param remotePath 远程文件路径
     * @param fileOS     输出流
     * @return 是否下载成功
     */
    public static boolean download(String host, int port, String username, String password, String remotePath, OutputStream fileOS) {
        try (SftpClient client = newClient(host, port, username, password)) {
            return client.download(remotePath, fileOS);
        }
    }

    /**
     * 下载文件（使用默认端口22）
     *
     * @param host       主机地址
     * @param username   用户名
     * @param password   密码
     * @param remotePath 远程文件路径
     * @param fileOS     输出流
     * @return 是否下载成功
     */
    public static boolean download(String host, String username, String password, String remotePath, OutputStream fileOS) {
        return download(host, SFTP_DEFAULT_PORT, username, password, remotePath, fileOS);
    }

    /**
     * 删除文件
     *
     * @param host       主机地址
     * @param port       端口号
     * @param username   用户名
     * @param password   密码
     * @param remotePath 远程文件路径
     * @return 是否删除成功
     */
    public static boolean delete(String host, int port, String username, String password, String remotePath) {
        try (SftpClient client = newClient(host, port, username, password)) {
            return client.delete(remotePath);
        }
    }

    /**
     * 删除文件（使用默认端口22）
     *
     * @param host       主机地址
     * @param username   用户名
     * @param password   密码
     * @param remotePath 远程文件路径
     * @return 是否删除成功
     */
    public static boolean delete(String host, String username, String password, String remotePath) {
        return delete(host, SFTP_DEFAULT_PORT, username, password, remotePath);
    }

    /**
     * 列出目录下的文件和子目录
     *
     * @param host 主机地址
     * @param port 端口号
     * @param user 用户名
     * @param pwd  密码
     * @param path 目录路径
     * @return 文件和目录名称列表
     */
    public static List<String> listNames(String host, int port, String user, String pwd, String path) {
        try (SftpClient client = newClient(host, port, user, pwd)) {
            return client.listNames(path);
        }
    }

    /**
     * 列出目录下的文件和子目录（使用默认端口22）
     *
     * @param host 主机地址
     * @param user 用户名
     * @param pwd  密码
     * @param path 目录路径
     * @return 文件和目录名称列表
     */
    public static List<String> listNames(String host, String user, String pwd, String path) {
        return listNames(host, SFTP_DEFAULT_PORT, user, pwd, path);
    }

    /**
     * 检查文件或目录是否存在
     *
     * @param host       主机地址
     * @param port       端口号
     * @param username   用户名
     * @param password   密码
     * @param remotePath 远程路径
     * @return 是否存在
     */
    public static boolean exists(String host, int port, String username, String password, String remotePath) {
        try (SftpClient client = newClient(host, port, username, password)) {
            return client.exists(remotePath);
        }
    }

    /**
     * 检查文件或目录是否存在（使用默认端口22）
     *
     * @param host       主机地址
     * @param username   用户名
     * @param password   密码
     * @param remotePath 远程路径
     * @return 是否存在
     */
    public static boolean exists(String host, String username, String password, String remotePath) {
        return exists(host, SFTP_DEFAULT_PORT, username, password, remotePath);
    }

    /**
     * 创建目录
     *
     * @param host     主机地址
     * @param port     端口号
     * @param username 用户名
     * @param password 密码
     * @param dirPath  目录路径
     * @return 是否创建成功
     */
    public static boolean mkdir(String host, int port, String username, String password, String dirPath) {
        try (SftpClient client = newClient(host, port, username, password)) {
            return client.mkdirs(dirPath);
        }
    }

    /**
     * 创建目录（使用默认端口22）
     *
     * @param host     主机地址
     * @param username 用户名
     * @param password 密码
     * @param dirPath  目录路径
     * @return 是否创建成功
     */
    public static boolean mkdir(String host, String username, String password, String dirPath) {
        return mkdir(host, SFTP_DEFAULT_PORT, username, password, dirPath);
    }
}