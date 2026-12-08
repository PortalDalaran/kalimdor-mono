package io.github.portaldalaran.kalimdor.framework.commons.utils;

import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.zip.Zip64Mode;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 压缩工具类
 *
 * @author aohee@163.com
 */
public class ZipUtils {
    private static final int BUFFER_SIZE = 1024;

    public static void zip(String dir, String zippath) {
        List<String> paths = getFiles(dir);
        compressFilesZip(paths.toArray(new String[0]), zippath, dir);
    }

    public static List<String> getFiles(String dir) {
        List<String> lstFiles = new ArrayList<>();
        File file = new File(dir);
        File[] files = file.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) {
                    lstFiles.add(f.getAbsolutePath());
                    lstFiles.addAll(getFiles(f.getAbsolutePath()));
                } else {
                    lstFiles.add(f.getAbsolutePath());
                }
            }
        }
        return lstFiles;
    }

    public static String getFilePathName(String dir, String path) {
        String p = path.replace(dir + File.separator, "");
        return p.replace("\\", "/");
    }

    public static void compressFilesZip(String[] files, String zipFilePath, String dir) {
        if (files == null || files.length <= 0) {
            return;
        }

        File zipFile = new File(zipFilePath);
        try (ZipArchiveOutputStream zaos = new ZipArchiveOutputStream(zipFile)) {
            zaos.setUseZip64(Zip64Mode.AsNeeded);
            zaos.setEncoding(StandardCharsets.UTF_8.name());

            for (String strfile : files) {
                File file = new File(strfile);
                if (!file.exists()) {
                    continue;
                }
                String name = getFilePathName(dir, strfile);
                ZipArchiveEntry zipArchiveEntry = new ZipArchiveEntry(file, name);
                zaos.putArchiveEntry(zipArchiveEntry);

                if (!file.isDirectory()) {
                    try (InputStream is = new BufferedInputStream(new FileInputStream(file))) {
                        byte[] buffer = new byte[BUFFER_SIZE];
                        int len;
                        while ((len = is.read(buffer)) != -1) {
                            zaos.write(buffer, 0, len);
                        }
                    }
                }
                zaos.closeArchiveEntry();
            }
        } catch (IOException e) {
            throw new RuntimeException("压缩文件失败", e);
        }
    }

    public static void unzip(String zipFilePath, String saveFileDir) {
        File file = new File(zipFilePath);
        if (!file.exists()) {
            throw new RuntimeException("ZIP文件不存在: " + zipFilePath);
        }

        saveFileDir = saveFileDir.endsWith(File.separator) ? saveFileDir : saveFileDir + File.separator;
        File dir = new File(saveFileDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new RuntimeException("创建解压目录失败: " + saveFileDir);
        }

        try (FileInputStream fis = new FileInputStream(file);
             ZipArchiveInputStream zais = new ZipArchiveInputStream(fis, StandardCharsets.UTF_8.name())) {

            ArchiveEntry archiveEntry;
            while ((archiveEntry = zais.getNextEntry()) != null) {
                String entryFileName = archiveEntry.getName();
                File entryFile = new File(saveFileDir + entryFileName);

                if (entryFileName.endsWith("/")) {
                    if (!entryFile.exists() && !entryFile.mkdirs()) {
                        throw new RuntimeException("创建目录失败: " + entryFile.getPath());
                    }
                } else {
                    File parentFile = entryFile.getParentFile();
                    if (!parentFile.exists() && !parentFile.mkdirs()) {
                        throw new RuntimeException("创建目录失败: " + parentFile.getPath());
                    }
                    try (OutputStream os = new BufferedOutputStream(new FileOutputStream(entryFile))) {
                        byte[] buffer = new byte[BUFFER_SIZE];
                        int len;
                        while ((len = zais.read(buffer)) != -1) {
                            os.write(buffer, 0, len);
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("解压文件失败", e);
        }
    }
    /**
     * 将文件流压缩到目标流中
     *
     * @param out   目标流，压缩完成自动关闭
     * @param paths 流数据在压缩文件中的路径或文件名
     * @param ins   要压缩的源，添加完成后自动关闭流
     * @since 5.5.2
     */
    public static void zip(OutputStream out, String[] paths, InputStream[] ins) {
        zip(getZipOutputStream(out, StandardCharsets.UTF_8), paths, ins);
    }
    /**
     * 将文件流压缩到目标流中
     *
     * @param zipOutputStream 目标流，压缩完成自动关闭
     * @param paths           流数据在压缩文件中的路径或文件名
     * @param ins             要压缩的源，添加完成后自动关闭流
     * @since 5.5.2
     */
    public static void zip(ZipOutputStream zipOutputStream, String[] paths, InputStream[] ins) {
        if (zipOutputStream == null) {
            throw new IllegalArgumentException("zipOutputStream 不能为空");
        }
        if (paths == null || ins == null) {
            throw new IllegalArgumentException("paths 和 ins 不能为空");
        }
        if (paths.length != ins.length) {
            throw new IllegalArgumentException("paths 和 ins 的长度必须一致");
        }
        try (ZipOutputStream zos = zipOutputStream) {
            byte[] buffer = new byte[BUFFER_SIZE];
            for (int i = 0; i < paths.length; i++) {
                InputStream inputStream = ins[i];
                if (inputStream == null) {
                    continue;
                }
                String path = paths[i];
                String normalizedPath = path == null ? String.valueOf(i) : path.replace("\\", "/");
                ZipEntry zipEntry = new ZipEntry(normalizedPath);
                zos.putNextEntry(zipEntry);
                try (InputStream is = inputStream) {
                    int len;
                    while ((len = is.read(buffer)) != -1) {
                        zos.write(buffer, 0, len);
                    }
                } finally {
                    zos.closeEntry();
                }
            }
            zos.finish();
        } catch (IOException e) {
            throw new RuntimeException("压缩文件失败", e);
        }
    }
    /**
     * 获得 {@link ZipOutputStream}
     *
     * @param out     压缩文件流
     * @param charset 编码
     * @return {@link ZipOutputStream}
     * @since 5.8.0
     */
    public static ZipOutputStream getZipOutputStream(OutputStream out, Charset charset) {
        if (out instanceof ZipOutputStream) {
            return (ZipOutputStream) out;
        }
        return new ZipOutputStream(out, charset);
    }
}
