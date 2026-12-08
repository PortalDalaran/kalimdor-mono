package io.github.portaldalaran.kalimdor.framework.oss.core.client.s3;

/**
 * 京东云对象存储 S3 兼容接口的错误码说明。
 * 对照错误响应：https://docs.jdcloud.com/cn/object-storage-service/api/error-response-2
 *
 * @author aohee@163.com
 */
public final class S3ErrorMessages {

    private S3ErrorMessages() {
    }

    /**
     * 按错误码取中文说明。未知码保留原码。
     *
     * @param code 响应里的 Code，如 NoSuchBucket
     * @return 说明
     */
    public static String describe(String code) {
        if (code == null || code.isBlank()) {
            return "对象存储请求失败";
        }
        return switch (code) {
            case "NoSuchBucket" -> "不存在该 bucket";
            case "NoSuchKey" -> "指定的文件名不存在";
            case "NoSuchDomain" -> "指定域名不存在";
            case "AccessDenied", "AccessForbidden" -> "签名或者权限不正确，拒绝访问";
            case "InvalidAccessKeyId" -> "AccessKey 不存在";
            case "SignatureDoesNotMatch" -> "提供的签名不符合规则";
            case "SignatureDoesNotMatchV2" -> "签名版本错误，只支持签名版本 4";
            case "AccessKeyLimited" -> "签名或权限被 policy 阻止";
            case "AccountProblem" -> "账号拒绝了此次操作";
            case "AccountArrear" -> "账户欠费";
            case "InvalidBucketName" -> "bucket 名称不合法";
            case "InvalidObjectKey" -> "文件名称不合法";
            case "InvalidLocationConstraint" -> "指定的位置约束不合法";
            case "InvalidArgument", "InvalidParamError" -> "请求参数不合法";
            case "KeyTooLong" -> "文件名过长";
            case "EntityTooLarge" -> "上传文件的大小超过要求的最大值";
            case "RequestTimeTooSkewed" -> "请求时间超过权限有效时间";
            case "RequestTimeOut" -> "读取数据超时";
            case "SlowDown" -> "请降低访问频率";
            case "PermanentRedirect" -> "资源位置已永久变更，请检查节点和地域";
            case "TemporaryRedirect", "Redirect" -> "资源位置已临时变更，请检查节点和地域";
            case "BucketAlreadyExists" -> "bucket 名称已存在，名称全局唯一";
            case "BucketAlreadyOwnedByYou" -> "已创建该 bucket";
            case "BucketNotEmpty" -> "bucket 不为空，不能删除";
            case "InternalErrror", "InternalError" -> "对象存储服务端内部错误";
            case "ServiceUnavailable" -> "对象存储服务器繁忙，请重试";
            case "NotImplemented" -> "对象存储无法处理该请求";
            default -> "对象存储请求失败（" + code + "）";
        };
    }

}
