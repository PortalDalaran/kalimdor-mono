package io.github.portaldalaran.kalimdor.framework.commons.file;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import io.github.portaldalaran.kalimdor.framework.commons.clazz.ClassLoaderUtils;
import io.github.portaldalaran.kalimdor.framework.commons.clazz.ResourceUtils;
import io.github.portaldalaran.kalimdor.framework.commons.exception.CommonException;
import io.github.portaldalaran.kalimdor.framework.commons.http.HttpContextUtils;
import io.github.portaldalaran.kalimdor.framework.commons.text.CharSequenceUtils;
import io.github.portaldalaran.kalimdor.framework.commons.text.StringConstants;
import io.github.portaldalaran.kalimdor.framework.commons.utils.RegexUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.apache.tika.Tika;

import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

/**
 * 文件工具类
 *
 * @author aohee@163.com
 */
@Slf4j
public class FileUtils {

    private static final int BUFFER_SIZE = 16 * 1024;
    private static final String[] SPECIAL_SUFFIX = new String[]{"tar.bz2", "tar.Z", "tar.gz", "tar.xz"};

    /**
     * 绝对路径判断正则
     */
    private static final Pattern PATTERN_PATH_ABSOLUTE = Pattern.compile("^[a-zA-Z]:([/\\\\].*)?", Pattern.DOTALL);


    /**
     * windows的共享文件夹开头
     */
    private static final String SMB_PATH_PREFIX = "\\\\";


    public static void copyFile(File src, File dest) throws Exception {
        InputStream in = null;
        OutputStream out = null;
        try {
            in = new BufferedInputStream(new FileInputStream(src), BUFFER_SIZE);
            out = new BufferedOutputStream(new FileOutputStream(dest), BUFFER_SIZE);
            byte[] buffer = new byte[BUFFER_SIZE];
            while (in.read(buffer) > 0) {
                out.write(buffer);
            }
        } catch (Exception e) {
            throw new CommonException("复制文件失败", e);
        } finally {
            assert out != null;
            out.close();
            in.close();
        }
    }

    /**
     * 根据文件后缀 生成 yyyyMMddHHmmss + random(100, 999)位随机数
     *
     * @param suffix file suffix 可以为空
     */
    public static String generateCurrentTimeFileName(String suffix) {

        String fileName = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + RandomUtils.insecure().randomInt(100, 999);
        if (StringUtils.isNotEmpty(suffix)) {
            fileName += "." + suffix;
        }
        // 文件名
        return fileName;
    }

    public static boolean renameFile(File s, File o) {
        return s.renameTo(o);

    }

    public static boolean renameFile(File s, File o, boolean isOverride) {
        return s.renameTo(o);
    }

    /**
     * 判断文件上传类型是否
     * byte数组转换成16进制字符串
     *
     */
    public static String bytesToHexString(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder();
        if (src == null || src.length == 0) {
            return null;
        }
        for (byte b : src) {
            int v = b & 0xFF;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }

    /**
     * 根据文件流读取图片文件真实类型
     *
     * @return
     */
    public static String getTypeByStream(FileInputStream is) {
        byte[] b = new byte[4];
        try {
            is.read(b, 0, b.length);
        } catch (IOException e) {
            throw new CommonException("读取文件失败", e);
        }
        String type = bytesToHexString(b).toUpperCase();
        if (type.contains("FFD8FF")) {
            return "jpg";
        } else if (type.contains("89504E47")) {
            return "png";
        } else if (type.contains("47494638")) {
            return "gif";
        } else if (type.contains("49492A00")) {
            return "tif";
        } else if (type.contains("424D")) {
            return "bmp";
        } else if (type.contains("504B0304")) {
            return "zip";
        }
        return type;
    }

    public static void writeFile(String content, String path) throws Exception {
        try {
            OutputStreamWriter out = new OutputStreamWriter(
                    new FileOutputStream(path), StandardCharsets.UTF_8);
            out.write(content);
            out.flush();
            out.close();
        } catch (EOFException e) {
            throw new CommonException("写入文件失败", e);
        }
    }

    public static void writeBytes(byte[] content, String filePath) {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            fos.write(content);
        } catch (IOException e) {
            throw new CommonException("写入文件失败", e);
        }
    }

    /**
     * 以行为单位读取文件，常用于读面向行的格式化文件
     */
    public static String readFileByLines(String fileName) {
        File file = new File(fileName);
        StringBuilder content = new StringBuilder();
        BufferedReader reader = null;
        try {
            InputStreamReader isr = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
            reader = new BufferedReader(isr);
            String tempString;
            // 一次读入一行，直到读入null为文件结束
            while ((tempString = reader.readLine()) != null) {
                // 显示行号
                content.append(tempString);
            }
            reader.close();
        } catch (IOException e) {
            throw new CommonException("读取文件失败", e);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                }
            }
        }
        return content.toString();
    }

    public static List<String> readFileLines(String fileName) {
        File file = new File(fileName);
        List<String> content = new ArrayList<>();
        BufferedReader reader = null;
        try {
            InputStreamReader isr = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
            reader = new BufferedReader(isr);
            String tempString = null;
            // 一次读入一行，直到读入null为文件结束
            while ((tempString = reader.readLine()) != null) {
                // 显示行号
                content.add(tempString);
            }
            reader.close();
        } catch (IOException e) {
            throw new CommonException("读取文件失败", e);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                }
            }
        }
        return content;
    }

    /**
     * 文件夹拷贝，将源文件夹下的所有文件及其子文件夹（文件）拷贝到目标文件夹（文件）下
     *
     * @param sourceFile 源文件
     * @param desFile    目标文件
     * @return 成功返回 true，失败返回 false
     */
    public static boolean copyDirectiory(String sourceFile, String desFile)
            throws IOException {
        File source = new File(sourceFile);
        if (!source.exists()) {
            //========源文件不存在！=======
            return false;
        }
        File des = new File(desFile);
        if (!des.exists()) {
            // 不存在目标文件就创建
            boolean success = des.mkdirs();
            if (!success) {
                throw new CommonException("创建目标文件夹失败");
            }
        }

        File[] files = source.listFiles();
        FileInputStream input = null;
        FileOutputStream output = null;
        try {
            assert files != null;
            for (File value : files) {
                if (value.isFile()) {
                    // 如果是文件 则读源文件 写入目标文件
                    input = new FileInputStream(value);
                    output = new FileOutputStream(new File(desFile + "/"
                            + value.getName()));
                    byte[] b = new byte[1024 * 5];
                    int len;
                    while ((len = input.read(b)) != -1) {
                        // 读文件
                        // 向目标文件写文件
                        output.write(b, 0, len);
                    }
                    input.close();
                    output.flush();
                    output.close();
                } else if (value.isDirectory()) {
                    // 如果是文件夹 递归读取子文件或文件夹
                    copyDirectiory(sourceFile + "/" + value.getName(),
                            desFile + "/" + value.getName());
                }
            }
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return false;
        } finally {
            if (input != null) {
                input.close();
            }
            if (output != null) {
                output.close();
            }
        }
    }

    /**
     * 判断文件的后缀名是否匹配指定的regx
     *
     * @param fileName xxx.jsp
     * @param regx     (img|IMG|jpg|JPG|jepg|JPEG|bmp|BMP|gif|GIF)
     * @return
     */
    public static boolean endWithMatches(String fileName, String regx) {
        String tempName = fileName;
        tempName = tempName.substring(tempName.lastIndexOf(".") + 1);
        return (tempName.toLowerCase().matches(regx));
    }

    /**
     * 删除文件，可以是单个文件或文件夹
     *
     * @param fileName 待删除的文件名
     * @return 文件删除成功返回true, 否则返回false
     */
    public static boolean delete(String fileName) {
        File file = new File(fileName);
        return delete(file);
    }

    public static boolean delete(File file) {
        if (!file.exists()) {
            // 删除文件失败：文件不存在
            return false;
        } else {
            if (file.isFile()) {
                return deleteFile(file);
            } else {
                return deleteDirectory(file);
            }
        }
    }

    /**
     * 删除单个文件
     *
     * @param file 被删除文件的文件名
     * @return 单个文件删除成功返回true, 否则返回false
     */
    private static boolean deleteFile(File file) {
        if (file.isFile() && file.exists()) {
            return file.delete();
        } else {
            // 删除单个文件失败！
            return false;
        }
    }

    /**
     * 删除单个文件
     *
     * @param fileName 被删除文件的文件名
     * @return 单个文件删除成功返回true, 否则返回false
     */
    private static boolean deleteFile(String fileName) {
        File file = new File(fileName);
        if (file.isFile() && file.exists()) {
            // 删除单个文件成功！
            return file.delete();
        } else {
            // 删除单个文件失败！
            return false;
        }
    }

    /**
     * 删除目录（文件夹）以及目录下的文件
     *
     * @param dirFile 被删除目录的文件路径
     * @return 目录删除成功返回true, 否则返回false
     */
    private static boolean deleteDirectory(File dirFile) {

        // 如果dir对应的文件不存在，或者不是一个目录，则退出
        if (!dirFile.exists() || !dirFile.isDirectory()) {
            // 删除目录失败目录不存在！
            return false;
        }
        boolean flag = true;
        // 删除文件夹下的所有文件(包括子目录)
        File[] files = dirFile.listFiles();
        assert files != null;
        for (File file : files) {
            // 删除子文件
            if (file.isFile()) {
                flag = deleteFile(file.getAbsolutePath());
                if (!flag) {
                    break;
                }
            }
            // 删除子目录
            else {
                flag = deleteDirectory(file.getAbsolutePath());
                if (!flag) {
                    break;
                }
            }
        }

        if (!flag) {
            //删除目录失败
            return false;
        }

        // 删除当前目录
        if (dirFile.delete()) {
            // 删除目录成功！
            return true;
        } else {
            // 删除目录失败！
            return false;
        }
    }

    /**
     * 删除目录（文件夹）以及目录下的文件
     *
     * @param dir 被删除目录的文件路径
     * @return 目录删除成功返回true, 否则返回false
     */
    private static boolean deleteDirectory(String dir) {
        // 如果dir不以文件分隔符结尾，自动添加文件分隔符
        if (!dir.endsWith(File.separator)) {
            dir = dir + File.separator;
        }
        File dirFile = new File(dir);
        return deleteDirectory(dirFile);
    }

    /**
     * 创建临时文件
     * 该文件会在 JVM 退出时，进行删除
     *
     * @param data 文件内容
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile(byte[] data) {
        File file = createTempFile();
        // 写入内容
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(data);
        }
        return file;
    }

    /**
     * 创建临时文件，无内容
     * 该文件会在 JVM 退出时，进行删除
     *
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile() {
        // 创建文件，通过 UUID 保证唯一
        File file = File.createTempFile(UUID.randomUUID().toString(), null);
        // 标记 JVM 退出时，自动删除
        file.deleteOnExit();
        return file;
    }


    /**
     * 生成文件路径
     *
     * @param content      文件内容
     * @param originalName 原始文件名
     * @return path，唯一不可重复
     */
    public static String generatePath(byte[] content, String originalName) {

        String sha256Hex = DigestUtils.sha256Hex(content);
        // 情况一：如果存在 name，则优先使用 name 的后缀
        if (StringUtils.isNotBlank(originalName)) {
            String extName = extName(originalName);
            return StringUtils.isBlank(extName) ? sha256Hex : sha256Hex + "." + extName;
        }
        Tika tika = new Tika();
        String fileType = tika.detect(content);
        return sha256Hex + '.' + fileType;
    }

    /**
     * 返回主文件名
     *
     * @param fileName 完整文件名
     * @return 主文件名
     */
    public static String mainName(String fileName) {
        if (null == fileName) {
            return null;
        }
        int len = fileName.length();
        if (0 == len) {
            return fileName;
        }

        //issue#2642，多级扩展名的主文件名
        for (final CharSequence specialSuffix : SPECIAL_SUFFIX) {
            if (Strings.CS.endsWith(fileName, "." + specialSuffix)) {
                return fileName.substring(0, len - specialSuffix.length() - 1);
            }
        }

        if (CharSequenceUtils.isFileSeparator(fileName.charAt(len - 1))) {
            len--;
        }

        int begin = 0;
        int end = len;
        char c;
        for (int i = len - 1; i >= 0; i--) {
            c = fileName.charAt(i);
            if (len == end && StringConstants.C_DOT == c) {
                // 查找最后一个文件名和扩展名的分隔符：.
                end = i;
            }
            // 查找最后一个路径分隔符（/或者\），如果这个分隔符在.之后，则继续查找，否则结束
            if (CharSequenceUtils.isFileSeparator(c)) {
                begin = i + 1;
                break;
            }
        }

        return fileName.substring(begin, end);
    }

    /**
     * 获得文件的扩展名（后缀名），扩展名不带“.”
     *
     * @param fileName 文件名
     * @return 扩展名
     */
    public static String extName(String fileName) {
        if (fileName == null) {
            return null;
        } else {
            int index = fileName.lastIndexOf(".");
            if (index == -1) {
                return "";
            } else {
                int secondToLastIndex = fileName.substring(0, index).lastIndexOf(".");
                String substr = fileName.substring(secondToLastIndex == -1 ? index : secondToLastIndex + 1);
                List<String> suffixList = Arrays.asList(SPECIAL_SUFFIX);
                if (suffixList.contains(substr)) {
                    return substr;
                } else {
                    String ext = fileName.substring(index + 1);
                    return StringUtils.containsAny(ext, new char[]{'/', '\\'}) ? "" : ext;
                }
            }
        }
    }

    /**
     * 读取文件所有数据<br>
     * 文件的长度不能超过Integer.MAX_VALUE
     *
     * @param filePath 文件路径
     * @return 字节码
     * @since 3.2.0
     */
    public static byte[] readBytes(String filePath) {
        return readBytes(file(filePath));
    }

    /**
     * 读取文件所有数据<br>
     * 文件的长度不能超过Integer.MAX_VALUE
     *
     * @param file 文件
     * @return 字节码
     */
    public static byte[] readBytes(File file) {
        long len = file.length();
        if (len >= Integer.MAX_VALUE) {
            throw new CommonException("File is larger then max array size");
        }

        byte[] bytes = new byte[(int) len];
        FileInputStream in = null;
        int readLength;
        try {
            in = new FileInputStream(file);
            readLength = in.read(bytes);
            if (readLength < len) {
                throw new IOException(MessageFormat.format("File length is [{0}] but read [{1}]!", len, readLength));
            }
        } catch (Exception e) {
            throw new CommonException(e);
        } finally {
            if (null != in) {
                try {
                    in.close();
                } catch (Exception e) {
                    // 静默关闭
                }
            }
        }

        return bytes;
    }

    /**
     * 读取文件所有数据<br>
     * 文件的长度不能超过Integer.MAX_VALUE
     *
     * @param inputStream 文件
     * @return 字节码
     */
    public static byte[] readBytes(InputStream inputStream) {
        byte[] bytes = null;
        try {
            bytes = inputStream.readAllBytes();
        } catch (Exception e) {
            throw new CommonException(e);
        } finally {
            if (null != inputStream) {
                try {
                    inputStream.close();
                } catch (Exception e) {
                    // 静默关闭
                }
            }
        }

        return bytes;
    }

    public static File touch(String path) {
        if (path == null) {
            return null;
        }
        return touch(file(path));
    }

    /**
     * 创建文件及其父目录，如果这个文件存在，直接返回这个文件<br>
     * 此方法不对File对象类型做判断，如果File不存在，无法判断其类型
     *
     * @param file 文件对象
     * @return 文件，若路径为null，返回null
     */
    public static File touch(File file) throws CommonException {
        if (null == file) {
            return null;
        }
        if (!file.exists()) {
            mkParentDirs(file);
            try {
                //noinspection ResultOfMethodCallIgnored
                file.createNewFile();
            } catch (Exception e) {
                throw new CommonException(e);
            }
        }
        return file;
    }

    /**
     * 创建所给文件或目录的父目录
     *
     * @param file 文件或目录
     * @return 父目录
     */
    public static File mkParentDirs(File file) {
        if (null == file) {
            return null;
        }
        return mkdir(getParent(file, 1));
    }

    /**
     * 创建文件夹，会递归自动创建其不存在的父文件夹，如果存在直接返回此文件夹<br>
     * 此方法不对File对象类型做判断，如果File不存在，无法判断其类型<br>
     *
     * @param dir 目录
     * @return 创建的目录
     */
    public static File mkdir(File dir) {
        if (dir == null) {
            return null;
        }
        if (!dir.exists()) {
            mkdirsSafely(dir, 5, 1);
        }
        return dir;
    }

    /**
     * 安全地级联创建目录 (确保并发环境下能创建成功)
     *
     * <pre>
     *     并发环境下，假设 test 目录不存在，如果线程A mkdirs "test/A" 目录，线程B mkdirs "test/B"目录，
     *     其中一个线程可能会失败，进而导致以下代码抛出 FileNotFoundException 异常
     *
     *     file.getParentFile().mkdirs(); // 父目录正在被另一个线程创建中，返回 false
     *     file.createNewFile(); // 抛出 IO 异常，因为该线程无法感知到父目录已被创建
     * </pre>
     *
     * @param dir         待创建的目录
     * @param tryCount    最大尝试次数
     * @param sleepMillis 线程等待的毫秒数
     * @return true表示创建成功，false表示创建失败
     * @author z8g
     * @since 5.7.21
     */
    public static boolean mkdirsSafely(File dir, int tryCount, long sleepMillis) {
        if (dir == null) {
            return false;
        }
        if (dir.isDirectory()) {
            return true;
        }
        for (int i = 1; i <= tryCount; i++) { // 高并发场景下，可以看到 i 处于 1 ~ 3 之间
            // 如果文件已存在，也会返回 false，所以该值不能作为是否能创建的依据，因此不对其进行处理
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            if (dir.exists()) {
                return true;
            }
            try {
                Thread.sleep(sleepMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return dir.exists();
    }

    /**
     * 获取指定层级的父路径
     *
     * <pre>
     * getParent(file("d:/aaa/bbb/cc/ddd", 0)) -》 "d:/aaa/bbb/cc/ddd"
     * getParent(file("d:/aaa/bbb/cc/ddd", 2)) -》 "d:/aaa/bbb"
     * getParent(file("d:/aaa/bbb/cc/ddd", 4)) -》 "d:/"
     * getParent(file("d:/aaa/bbb/cc/ddd", 5)) -》 null
     * </pre>
     *
     * @param file  目录或文件
     * @param level 层级
     * @return 路径File，如果不存在返回null
     * @since 4.1.2
     */
    public static File getParent(File file, int level) {
        if (level < 1 || null == file) {
            return file;
        }

        File parentFile;
        try {
            parentFile = file.getCanonicalFile().getParentFile();
        } catch (IOException e) {
            throw new CommonException(e);
        }
        if (1 == level) {
            return parentFile;
        }
        return getParent(parentFile, level - 1);
    }

    /**
     * 创建File对象，自动识别相对或绝对路径，相对路径将自动从ClassPath下寻找
     *
     * @param path 相对ClassPath的目录或者绝对路径目录
     * @return File
     */
    public static File file(String path) {
        if (null == path) {
            return null;
        }
        return new File(getAbsolutePath(path));
    }

    /**
     * 获取绝对路径，相对于ClassPath的目录<br>
     * 如果给定就是绝对路径，则返回原路径，原路径把所有\替换为/<br>
     * 兼容Spring风格的路径表示，例如：classpath:config/example.setting也会被识别后转换
     *
     * @param path 相对路径
     * @return 绝对路径
     */
    public static String getAbsolutePath(String path) {
        return getAbsolutePath(path, null);
    }

    /**
     * 获取绝对路径<br>
     * 此方法不会判定给定路径是否有效（文件或目录存在）
     *
     * @param path      相对路径
     * @param baseClass 相对路径所相对的类
     * @return 绝对路径
     */
    public static String getAbsolutePath(String path, Class<?> baseClass) {
        String normalPath;
        if (path == null) {
            normalPath = "";
        } else {
            normalPath = normalize(path);
            if (isAbsolutePath(normalPath)) {
                // 给定的路径已经是绝对路径了
                return normalPath;
            }
        }

        // 相对于 ClassPath。baseClass 为空时用当前 ClassLoader，不能对 null 调 getResource
        final URL url = ResourceUtils.getResource(normalPath, baseClass);
        if (null != url) {
            // 对于jar中文件包含file:前缀，需要去掉此类前缀，在此做标准化，since 3.0.8 解决中文或空格路径被编码的问题
            URI uri;
            try {
                uri = new URI(CharSequenceUtils.trimEnd(url.toString()));
            } catch (URISyntaxException e) {
                throw new CommonException(e);
            }
            return normalize(uri.getPath());
        }

        // 如果资源不存在，则返回一个拼接的资源绝对路径
        final String classPath = Objects.requireNonNull(ClassLoaderUtils.getClassLoader().getResource("")).getPath();
        if (null == classPath) {
            // throw new NullPointerException("ClassPath is null !");
            // 在jar运行模式中，ClassPath有可能获取不到，此时返回原始相对路径（此时获取的文件为相对工作目录）
            return normalPath;
        }

        // 资源不存在的情况下使用标准化路径有问题，使用原始路径拼接后标准化路径
        return normalize(classPath.concat(Objects.requireNonNull(normalPath)));
    }

    /**
     * 给定路径已经是绝对路径<br>
     * 此方法并没有针对路径做标准化，建议先执行{@link #normalize(String)}方法标准化路径后判断<br>
     * 绝对路径判断条件是：
     * <ul>
     *     <li>以/开头的路径</li>
     *     <li>满足类似于 c:/xxxxx，其中祖母随意，不区分大小写</li>
     *     <li>满足类似于 d:\xxxxx，其中祖母随意，不区分大小写</li>
     *     <li>满足windows SMB协议格式，如: \\192.168.254.1\Share</li>
     * </ul>
     *
     * @param path 需要检查的Path
     * @return 是否已经是绝对路径
     */
    public static boolean isAbsolutePath(String path) {
        if (StringUtils.isEmpty(path)) {
            return false;
        }

        // 给定的路径已经是绝对路径了
        return StringConstants.C_SLASH == path.charAt(0) || path.startsWith(SMB_PATH_PREFIX) || RegexUtils.is(path, PATTERN_PATH_ABSOLUTE);
    }

    /**
     * 修复路径<br>
     * 如果原路径尾部有分隔符，则保留为标准分隔符（/），否则不保留
     * <ol>
     * <li>1. 统一用 /</li>
     * <li>2. 多个 / 转换为一个 /</li>
     * <li>3. 去除左边空格</li>
     * <li>4. .. 和 . 转换为绝对路径，当..多于已有路径时，直接返回根路径</li>
     * </ol>
     * <p>
     * 栗子：
     *
     * <pre>
     * "/foo//" =》 "/foo/"
     * "/foo/./" =》 "/foo/"
     * "/foo/../bar" =》 "/bar"
     * "/foo/../bar/" =》 "/bar/"
     * "/foo/../bar/../baz" =》 "/baz"
     * "/../" =》 "/"
     * "foo/bar/.." =》 "foo"
     * "foo/../bar" =》 "bar"
     * "foo/../../bar" =》 "bar"
     * "//server/foo/../bar" =》 "/server/bar"
     * "//server/../bar" =》 "/bar"
     * "C:\\foo\\..\\bar" =》 "C:/bar"
     * "C:\\..\\bar" =》 "C:/bar"
     * "~/foo/../bar/" =》 "~/bar/"
     * "~/../bar" =》 普通用户运行是'bar的home目录'，ROOT用户运行是'/bar'
     * </pre>
     *
     * @param path 原路径
     * @return 修复后的路径
     */
    public static String normalize(String path) {
        if (path == null) {
            return null;
        }

        //兼容Windows下的共享目录路径（原始路径如果以\\开头，则保留这种路径）
        if (path.startsWith(SMB_PATH_PREFIX)) {
            return path;
        }

        // 兼容Spring风格的ClassPath路径，去除前缀，不区分大小写
        String pathToUse = CharSequenceUtils.removePrefixIgnoreCase(path, HttpContextUtils.CLASSPATH_URL_PREFIX);
        // 去除file:前缀
        pathToUse = CharSequenceUtils.removePrefixIgnoreCase(pathToUse, HttpContextUtils.FILE_URL_PREFIX);

        // 识别home目录形式，并转换为绝对路径
        if (Strings.CI.startsWith(pathToUse, "~")) {
            pathToUse = getUserHomePath() + pathToUse.substring(1);
        }

        // 统一使用斜杠
        pathToUse = pathToUse.replaceAll("[/\\\\]+", StringConstants.SLASH);
        // 去除开头空白符，末尾空白符合法，不去除
        pathToUse = CharSequenceUtils.trimStart(pathToUse);
        // issue#IAB65V 去除尾部的换行符
        pathToUse = CharSequenceUtils.trim(pathToUse, 1, (c) -> c == '\n' || c == '\r');

        String prefix = "";
        int prefixIndex = pathToUse.indexOf(StringConstants.COLON);
        if (prefixIndex > -1) {
            // 可能Windows风格路径
            prefix = pathToUse.substring(0, prefixIndex + 1);
            if (Strings.CI.startsWith(prefix, StringConstants.SLASH)) {
                // 去除类似于/C:这类路径开头的斜杠
                prefix = prefix.substring(1);
            }
            if (!prefix.contains(StringConstants.SLASH)) {
                pathToUse = pathToUse.substring(prefixIndex + 1);
            } else {
                // 如果前缀中包含/,说明非Windows风格path
                prefix = "";
            }
        }
        if (pathToUse.startsWith(StringConstants.SLASH)) {
            prefix += StringConstants.SLASH;
            pathToUse = pathToUse.substring(1);
        }

        List<String> pathList = Splitter.on(StringConstants.SLASH).splitToList(pathToUse);

        List<String> pathElements = new LinkedList<>();
        int tops = 0;
        String element;
        for (int i = pathList.size() - 1; i >= 0; i--) {
            element = pathList.get(i);
            // 只处理非.的目录，即只处理非当前目录
            if (!StringConstants.DOT.equals(element)) {
                if (StringConstants.DOUBLE_DOT.equals(element)) {
                    tops++;
                } else {
                    if (tops > 0) {
                        // 有上级目录标记时按照个数依次跳过
                        tops--;
                    } else {
                        // Normal path element found.
                        pathElements.add(0, element);
                    }
                }
            }
        }

        // issue#1703@Github
        if (tops > 0 && StringUtils.isBlank(prefix)) {
            // 只有相对路径补充开头的..，绝对路径直接忽略之
            while (tops-- > 0) {
                //遍历完节点发现还有上级标注（即开头有一个或多个..），补充之
                // Normal path element found.
                pathElements.add(0, StringConstants.DOUBLE_DOT);
            }
        }

        return prefix + Joiner.on(StringConstants.SLASH).join(pathElements);
    }

    /**
     * 获取用户路径（绝对路径）
     *
     * @return 用户路径
     * @since 4.0.6
     */
    public static String getUserHomePath() {
        return System.getProperty("user.home");
    }
}
