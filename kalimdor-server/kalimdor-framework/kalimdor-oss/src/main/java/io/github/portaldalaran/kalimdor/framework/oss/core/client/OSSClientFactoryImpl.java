package io.github.portaldalaran.kalimdor.framework.oss.core.client;

import io.github.portaldalaran.kalimdor.framework.commons.clazz.ClassUtils;
import io.github.portaldalaran.kalimdor.framework.oss.core.enums.OSSStorageEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 文件客户端的工厂实现类
 *
 * @author 芋道源码
 */
@Slf4j
public class OSSClientFactoryImpl implements OSSClientFactory {

    /**
     * 文件客户端 Map
     * key：配置编号
     */
    private final ConcurrentMap<Long, AbstractOSSClient<?>> clients = new ConcurrentHashMap<>();

    @Override
    public OSSClient getClient(Long configId) {
        AbstractOSSClient<?> client = clients.get(configId);
        if (client == null) {
            log.error("[getFileClient][配置编号({}) 找不到客户端]", configId);
        }
        return client;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <Config extends OSSClientConfig> void createOrUpdateClient(Long configId, Integer storage, Config config) {
        AbstractOSSClient<Config> client = (AbstractOSSClient<Config>) clients.get(configId);
        if (client == null) {
            client = this.createFileClient(configId, storage, config);
            client.init();
            clients.put(client.getId(), client);
        } else {
            client.refresh(config);
        }
    }

    @SuppressWarnings("unchecked")
    private <Config extends OSSClientConfig> AbstractOSSClient<Config> createFileClient(
            Long configId, Integer storage, Config config) {
        OSSStorageEnum storageEnum = OSSStorageEnum.getByStorage(storage);
        Assert.notNull(storageEnum, String.format("文件配置(%s) 为空", storageEnum));
        // 创建客户端
        try {
            return (AbstractOSSClient<Config>) ClassUtils.newInstance(storageEnum.getClientClass(), configId, config);
        } catch (Exception e) {
            throw new IllegalArgumentException(String.format("文件配置(%s) 创建客户端失败", storageEnum), e);
        }
    }

}
