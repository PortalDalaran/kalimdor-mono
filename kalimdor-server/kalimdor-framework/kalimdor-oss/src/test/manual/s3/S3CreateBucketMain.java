package io.github.portaldalaran.kalimdor.framework.oss.core.client.s3;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.net.URI;

/**
 * 京东云创建桶示例的独立入口，不接入文件配置测试。
 * 对照 https://docs.jdcloud.com/cn/object-storage-service/create-bucketdemo ：
 * 先判断桶是否存在，不存在再创建。签名版本 4，关闭分块编码。
 * <p>
 * 参数依次为 accessKey、secretKey、endpoint、bucket、region。
 * endpoint 例：https://s3.cn-north-1.jdcloud-oss.com ，region 例：cn-north-1。
 *
 * @author aohee@163.com
 */
public final class S3CreateBucketMain {

    private S3CreateBucketMain() {
    }

    /**
     * 桶不存在则创建。
     *
     * @param args accessKey、secretKey、endpoint、bucket、region
     */
    public static void main(String[] args) {
        if (args.length < 5) {
            System.err.println("用法: S3CreateBucketMain <accessKey> <secretKey> <endpoint> <bucket> <region>");
            System.exit(1);
            return;
        }
        String bucket = args[3];
        try (S3Client client = createClient(args[0], args[1], args[2], args[4])) {
            if (bucketExists(client, bucket)) {
                System.out.println("存储桶 " + bucket + " 已存在！");
                return;
            }
            client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
            System.out.println("存储桶 " + bucket + " 创建成功！");
        } catch (S3Exception ex) {
            ex.printStackTrace();
            String code = errorCode(ex);
            if ("BucketAlreadyOwnedByYou".equals(code)) {
                System.out.println("存储桶 " + bucket + " 已存在！");
                return;
            }
            String message = S3ErrorMessages.describe(code);
            if (ex.requestId() != null && !ex.requestId().isBlank()) {
                message = message + "。RequestId: " + ex.requestId();
            }
            System.err.println(message);
            System.exit(1);
        }
    }

    /**
     * 按文件客户端同样的方式建连：指定地域、覆盖节点、关闭分块编码。
     *
     * @param accessKey 访问密钥
     * @param secretKey 密钥
     * @param endpoint  节点，可省略 https://
     * @param region    地域，京东云如 cn-north-1
     * @return S3 客户端
     */
    private static S3Client createClient(String accessKey, String secretKey, String endpoint, String region) {
        String url = endpoint.startsWith("http://") || endpoint.startsWith("https://")
                ? endpoint : "https://" + endpoint;
        S3Configuration configuration = S3Configuration.builder()
                .pathStyleAccessEnabled(false)
                .chunkedEncodingEnabled(false)
                .build();
        return S3Client.builder()
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .region(Region.of(region))
                .endpointOverride(URI.create(url))
                .serviceConfiguration(configuration)
                .build();
    }

    /**
     * HeadBucket 判断桶是否存在。404 视为不存在。
     *
     * @param client S3 客户端
     * @param bucket 桶名
     * @return 已存在时为 true
     */
    private static boolean bucketExists(S3Client client, String bucket) {
        try {
            client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
            return true;
        } catch (S3Exception ex) {
            if ("NoSuchBucket".equals(errorCode(ex)) || ex.statusCode() == 404) {
                return false;
            }
            throw ex;
        }
    }

    private static String errorCode(S3Exception ex) {
        if (ex.awsErrorDetails() == null) {
            return null;
        }
        return ex.awsErrorDetails().errorCode();
    }

}
