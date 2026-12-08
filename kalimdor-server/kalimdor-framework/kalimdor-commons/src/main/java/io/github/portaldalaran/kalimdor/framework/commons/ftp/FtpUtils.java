package io.github.portaldalaran.kalimdor.framework.commons.ftp;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.List;

/**
 * FTP工具类，提供静态方法简化FTP操作
 * <p>
 * 封装了常用的FTP操作，支持文件上传、下载、删除等功能
 * </p>
 *
 * @author portal
 */
@Slf4j
public class FtpUtils {

    /**
     * 创建FTP客户端
     *
     * @param host     主机地址
     * @param port     端口
     * @param user     用户名
     * @param password 密码
     * @return FtpClient实例
     */
    public static FtpClient newClient(String host, int port, String user, String password) {
        FtpConfig config = new FtpConfig();
        config.setHost(host);
        config.setPort(port);
        config.setUser(user);
        config.setPassword(password);
        return new FtpClient(config);
    }

    /**
     * 创建FTP客户端（默认端口21）
     *
     * @param host     主机地址
     * @param user     用户名
     * @param password 密码
     * @return FtpClient实例
     */
    public static FtpClient newClient(String host, String user, String password) {
        return newClient(host, 21, user, password);
    }

    /**
     * 创建FTP客户端
     *
     * @param config FTP配置
     * @return FtpClient实例
     */
    public static FtpClient newClient(FtpConfig config) {
        return new FtpClient(config);
    }

    /**
     * 上传文件
     *
     * @param host       主机地址
     * @param port       端口
     * @param user       用户名
     * @param password   密码
     * @param localFile  本地文件
     * @param remotePath 远程路径
     * @return 是否上传成功
     *
     */
    public static boolean upload(String host, int port, String user, String password, File localFile, String remotePath) {
        try (FtpClient client = newClient(host, port, user, password)) {
            client.connect();
            return client.upload(localFile, remotePath);
        }
    }

    /**
     * 上传文件（默认端口21）
     *
     * @param host       主机地址
     * @param user       用户名
     * @param password   密码
     * @param localFile  本地文件
     * @param remotePath 远程路径
     * @return 是否上传成功
     *
     */
    public static boolean upload(String host, String user, String password, File localFile, String remotePath) {
        return upload(host, 21, user, password, localFile, remotePath);
    }

    /**
     * 上传文件
     *
     * @param host          主机地址
     * @param port          端口
     * @param user          用户名
     * @param password      密码
     * @param localFilePath 本地文件路径
     * @param remotePath    远程路径
     * @return 是否上传成功
     *
     */
    public static boolean upload(String host, int port, String user, String password, String localFilePath, String remotePath) {
        return upload(host, port, user, password, new File(localFilePath), remotePath);
    }

    /**
     * 上传文件（默认端口21）
     *
     * @param host          主机地址
     * @param user          用户名
     * @param password      密码
     * @param localFilePath 本地文件路径
     * @param remotePath    远程路径
     * @return 是否上传成功
     *
     */
    public static boolean upload(String host, String user, String password, String localFilePath, String remotePath) {
        return upload(host, 21, user, password, localFilePath, remotePath);
    }

    /**
     * 下载文件
     *
     * @param host       主机地址
     * @param port       端口
     * @param user       用户名
     * @param password   密码
     * @param remotePath 远程文件路径
     * @param localFile  本地文件
     * @return 是否下载成功
     *
     */
    public static boolean download(String host, int port, String user, String password, String remotePath, File localFile) {
        try (FtpClient client = newClient(host, port, user, password)) {
            client.connect();
            return client.download(remotePath, localFile);
        }
    }

    /**
     * 下载文件（默认端口21）
     *
     * @param host       主机地址
     * @param user       用户名
     * @param password   密码
     * @param remotePath 远程文件路径
     * @param localFile  本地文件
     * @return 是否下载成功
     *
     */
    public static boolean download(String host, String user, String password, String remotePath, File localFile) {
        return download(host, 21, user, password, remotePath, localFile);
    }

    /**
     * 下载文件
     *
     * @param host          主机地址
     * @param port          端口
     * @param user          用户名
     * @param password      密码
     * @param remotePath    远程文件路径
     * @param localFilePath 本地文件路径
     * @return 是否下载成功
     *
     */
    public static boolean download(String host, int port, String user, String password, String remotePath, String localFilePath) {
        return download(host, port, user, password, remotePath, new File(localFilePath));
    }

    /**
     * 下载文件（默认端口21）
     *
     * @param host          主机地址
     * @param user          用户名
     * @param password      密码
     * @param remotePath    远程文件路径
     * @param localFilePath 本地文件路径
     * @return 是否下载成功
     *
     */
    public static boolean download(String host, String user, String password, String remotePath, String localFilePath) {
        return download(host, 21, user, password, remotePath, localFilePath);
    }

    /**
     * 删除文件
     *
     * @param host       主机地址
     * @param port       端口
     * @param user       用户名
     * @param password   密码
     * @param remotePath 远程文件路径
     * @return 是否删除成功
     *
     */
    public static boolean delete(String host, int port, String user, String password, String remotePath) {
        try (FtpClient client = newClient(host, port, user, password)) {
            client.connect();
            return client.delete(remotePath);
        }
    }

    /**
     * 删除文件（默认端口21）
     *
     * @param host       主机地址
     * @param user       用户名
     * @param password   密码
     * @param remotePath 远程文件路径
     * @return 是否删除成功
     *
     */
    public static boolean delete(String host, String user, String password, String remotePath) {
        return delete(host, 21, user, password, remotePath);
    }

    /**
     * 列出目录下的文件和子目录
     *
     * @param host     主机地址
     * @param port     端口
     * @param user     用户名
     * @param password 密码
     * @param path     目录路径
     * @return 文件和目录列表
     *
     */
    public static List<String> listNames(String host, int port, String user, String password, String path) {
        try (FtpClient client = newClient(host, port, user, password)) {
            client.connect();
            return client.listNames(path);
        }
    }

    /**
     * 列出目录下的文件和子目录（默认端口21）
     *
     * @param host     主机地址
     * @param user     用户名
     * @param password 密码
     * @param path     目录路径
     * @return 文件和目录列表
     *
     */
    public static List<String> listNames(String host, String user, String password, String path) {
        return listNames(host, 21, user, password, path);
    }

    /**
     * 检查文件或目录是否存在
     *
     * @param host     主机地址
     * @param port     端口
     * @param user     用户名
     * @param password 密码
     * @param path     远程路径
     * @return 是否存在
     *
     */
    public static boolean exists(String host, int port, String user, String password, String path) {
        try (FtpClient client = newClient(host, port, user, password)) {
            client.connect();
            return client.exists(path);
        }
    }

    /**
     * 检查文件或目录是否存在（默认端口21）
     *
     * @param host     主机地址
     * @param user     用户名
     * @param password 密码
     * @param path     远程路径
     * @return 是否存在
     *
     */
    public static boolean exists(String host, String user, String password, String path) {
        return exists(host, 21, user, password, path);
    }

    /**
     * 创建目录
     *
     * @param host     主机地址
     * @param port     端口
     * @param user     用户名
     * @param password 密码
     * @param dirPath  目录路径
     * @return 是否创建成功
     *
     */
    public static boolean mkdir(String host, int port, String user, String password, String dirPath) {
        try (FtpClient client = newClient(host, port, user, password)) {
            client.connect();
            return client.mkdir(dirPath);
        }
    }

    /**
     * 创建目录（默认端口21）
     *
     * @param host     主机地址
     * @param user     用户名
     * @param password 密码
     * @param dirPath  目录路径
     * @return 是否创建成功
     *
     */
    public static boolean mkdir(String host, String user, String password, String dirPath) {
        return mkdir(host, 21, user, password, dirPath);
    }

    /**
     * 创建多级目录
     *
     * @param host     主机地址
     * @param port     端口
     * @param user     用户名
     * @param password 密码
     * @param dirPath  多级目录路径
     * @return 是否创建成功
     *
     */
    public static boolean mkdirs(String host, int port, String user, String password, String dirPath) {
        try (FtpClient client = newClient(host, port, user, password)) {
            client.connect();
            return client.mkdirs(dirPath);
        }
    }

    /**
     * 创建多级目录（默认端口21）
     *
     * @param host     主机地址
     * @param user     用户名
     * @param password 密码
     * @param dirPath  多级目录路径
     * @return 是否创建成功
     *
     */
    public static boolean mkdirs(String host, String user, String password, String dirPath) {
        return mkdirs(host, 21, user, password, dirPath);
    }
}