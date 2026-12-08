package io.github.portaldalaran.kalimdor.framework.oss.core.client;


import io.github.portaldalaran.kalimdor.framework.oss.core.enums.OSSStorageEnum;

/**
 * 对象存储客户端工厂
 *
 * @author aohee@163.com
 */
public interface OSSClientFactory {

    /**
     * 获得文件客户端
     *
     * @param configId 配置编号
     * @return 文件客户端
     */
    OSSClient getClient(Long configId);

    /**
     * 创建文件客户端
     *
     * @param configId 配置编号
     * @param storage  存储器的枚举 {@link OSSStorageEnum}
     * @param config   文件配置
     */
    <Config extends OSSClientConfig> void createOrUpdateClient(Long configId, Integer storage, Config config);

}
