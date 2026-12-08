package io.github.portaldalaran.kalimdor.framework.oss.core.client.s3;


import io.github.portaldalaran.kalimdor.framework.commons.http.HttpContextUtils;
import io.github.portaldalaran.kalimdor.framework.commons.text.CharSequenceUtils;
import io.github.portaldalaran.kalimdor.framework.core.exception.ServiceException;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.AbstractOSSClient;
import org.apache.commons.lang3.StringUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URI;
import java.net.URL;
import java.text.MessageFormat;
import java.time.Duration;

/**
 * 基于 S3 协议的文件客户端，实现 MinIO、阿里云、腾讯云、七牛云、华为云等云服务
 *
 * @author 芋道源码
 */
public class S3OSSClient extends AbstractOSSClient<S3OSSClientConfig> {

    /** 读预签名默认有效期（展示用，缩短泄露窗口） */
    private static final Duration EXPIRATION_GET_DEFAULT = Duration.ofMinutes(30);
    /** 写预签名默认有效期（直传 PUT） */
    private static final Duration EXPIRATION_PUT_DEFAULT = Duration.ofMinutes(15);

    private S3Client client;
    private S3Presigner presigner;

    public S3OSSClient(Long id, S3OSSClientConfig config) {
        super(id, config);
    }

    @Override
    protected void doInit() {
        // 补全 domain
        if (StringUtils.isBlank(config.getDomain())) {
            config.setDomain(buildDomain());
        }
        // 京东云签名版本 4 使用配置地域；MinIO 留空时按 us-east-1
        Region region = Region.of(StringUtils.defaultIfBlank(config.getRegion(), "us-east-1"));
        AwsCredentialsProvider credentialsProvider = StaticCredentialsProvider.create(
                AwsBasicCredentials.create(config.getAccessKey(), config.getAccessSecret()));
        URI endpoint = URI.create(buildEndpoint());
        // Path-style 访问
        S3Configuration serviceConfiguration = S3Configuration.builder()
                .pathStyleAccessEnabled(Boolean.TRUE.equals(config.getEnablePathStyleAccess()))
                // 禁用分块编码，参见 https://t.zsxq.com/kBy57
                .chunkedEncodingEnabled(false)
                .build();
        client = S3Client.builder()
                .credentialsProvider(credentialsProvider)
                .region(region)
                .endpointOverride(endpoint)
                .serviceConfiguration(serviceConfiguration)
                .build();
        presigner = S3Presigner.builder()
                .credentialsProvider(credentialsProvider)
                .region(region)
                .endpointOverride(endpoint)
                .serviceConfiguration(serviceConfiguration)
                .build();
    }

    @Override
    public String upload(byte[] content, String path, String type) {
        // 构造 PutObjectRequest
        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(config.getBucket())
                .key(path)
                .contentType(type)
                .contentLength((long) content.length)
                .build();
        try {
            client.putObject(putRequest, RequestBody.fromBytes(content));
        } catch (S3Exception ex) {
            throw explain(ex);
        }
        // 入库只存稳定地址，读时再签
        return getStableUrl(path);
    }

    @Override
    public void delete(String path) {
        DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                .bucket(config.getBucket())
                .key(path)
                .build();
        try {
            client.deleteObject(deleteRequest);
        } catch (S3Exception ex) {
            throw explain(ex);
        }
    }

    @Override
    public byte[] getContent(String path) {
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(config.getBucket())
                .key(path)
                .build();
        try {
            return client.getObject(getRequest).readAllBytes();
        } catch (S3Exception ex) {
            throw explain(ex);
        } catch (Exception e) {
            throw new RuntimeException(MessageFormat.format("Error reading file {0}", path), e);
        }
    }

    /**
     * HeadObject 探测，避免为存在性检查拉取整对象
     */
    @Override
    public boolean exists(String path) {
        try {
            client.headObject(HeadObjectRequest.builder()
                    .bucket(config.getBucket())
                    .key(path)
                    .build());
            return true;
        } catch (NoSuchKeyException ex) {
            return false;
        } catch (S3Exception ex) {
            // 京东云 NoSuchKey 为 404。NoSuchBucket 也是 404，不能当成文件不存在
            String code = errorCode(ex);
            if ("NoSuchKey".equals(code) || (ex.statusCode() == 404 && code == null)) {
                return false;
            }
            throw explain(ex);
        }
    }

    /**
     * 把 S3 兼容接口的错误码转成京东云文档中的中文说明。
     *
     * @param ex S3 异常
     * @return 业务异常
     */
    private ServiceException explain(S3Exception ex) {
        String code = errorCode(ex);
        String message = S3ErrorMessages.describe(code);
        if ("NoSuchBucket".equals(code) && StringUtils.isNotBlank(config.getBucket())) {
            message = message + "：" + config.getBucket();
        }
        if (StringUtils.isNotBlank(ex.requestId())) {
            message = message + "。RequestId: " + ex.requestId();
        }
        int status = ex.statusCode() > 0 ? ex.statusCode() : 500;
        return new ServiceException(status, message);
    }

    private static String errorCode(S3Exception ex) {
        if (ex.awsErrorDetails() == null) {
            return null;
        }
        return ex.awsErrorDetails().errorCode();
    }

    @Override
    public String presignPutUrl(String path) {
        return presigner.presignPutObject(PutObjectPresignRequest.builder()
                        .signatureDuration(EXPIRATION_PUT_DEFAULT)
                        .putObjectRequest(b -> b.bucket(config.getBucket()).key(path)).build())
                .url().toString();
    }

    @Override
    public String presignGetUrl(String url, Integer expirationSeconds) {
        String path = parsePath(url);

        // 公开访问：无需签名
        if (Boolean.TRUE.equals(config.getEnablePublicAccess())) {
            return getStableUrl(path);
        }

        String finalPath = path;
        Duration expiration = expirationSeconds != null ? Duration.ofSeconds(expirationSeconds) : EXPIRATION_GET_DEFAULT;
        URL signedUrl = presigner.presignGetObject(GetObjectPresignRequest.builder()
                        .signatureDuration(expiration)
                        .getObjectRequest(b -> b.bucket(config.getBucket()).key(finalPath)).build())
                .url();
        return signedUrl.toString();
    }

    @Override
    public String getStableUrl(String path) {
        return buildDomain() + "/" + path;
    }

    @Override
    public String parsePath(String url) {
        String path = CharSequenceUtils.removePrefixIgnoreCase(url, config.getDomain() + "/");
        return HttpContextUtils.removeUrlQuery(path);
    }

    @Override
    public boolean allowAnonymousGet() {
        return Boolean.TRUE.equals(config.getEnablePublicAccess());
    }

    /**
     * 基于 bucket + endpoint 构建访问的 Domain 地址
     *
     * @return Domain 地址
     */
    private String buildDomain() {
        // 如果已经是 http 或者 https，则不进行拼接.主要适配 MinIO
        if (HttpContextUtils.isHttp(config.getEndpoint()) || HttpContextUtils.isHttps(config.getEndpoint())) {
            return MessageFormat.format("{0}/{1}", config.getEndpoint(), config.getBucket());
        }
        // 阿里云、腾讯云、华为云都适合。七牛云比较特殊，必须有自定义域名
        return MessageFormat.format("https://{0}.{1}", config.getBucket(), config.getEndpoint());
    }

    /**
     * 节点地址补全协议头
     *
     * @return 节点地址
     */
    private String buildEndpoint() {
        // 如果已经是 http 或者 https，则不进行拼接
        if (HttpContextUtils.isHttp(config.getEndpoint()) || HttpContextUtils.isHttps(config.getEndpoint())) {
            return config.getEndpoint();
        }
        return MessageFormat.format("https://{0}", config.getEndpoint());
    }

}
