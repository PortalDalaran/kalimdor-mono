package io.github.portaldalaran.kalimdor.infra.service.file;


import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.UUIDUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.ValidationUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClient;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClientConfig;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClientFactory;
import io.github.portaldalaran.kalimdor.framework.oss.core.enums.OSSStorageEnum;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.config.FileConfigPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.config.FileConfigSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.convert.file.FileConfigConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.file.FileConfigDO;
import io.github.portaldalaran.kalimdor.infra.dal.mysql.file.FileConfigMapper;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.portaldalaran.kalimdor.framework.commons.cache.CacheUtils.buildAsyncReloadingCache;
import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.FILE_CONFIG_DELETE_FAIL_MASTER;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.FILE_CONFIG_NOT_EXISTS;

/**
 * 文件配置 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class FileConfigServiceImpl implements FileConfigService {

    private static final Long CACHE_MASTER_ID = 0L;
    @Resource
    private OSSClientFactory ossClientFactory;

    @Resource
    private FileConfigMapper fileConfigMapper;

    @Resource
    private Validator validator;
    /**
     * {@link OSSClient} 缓存，通过它异步刷新 fileClientFactory
     */
    @Getter
    private final LoadingCache<Long, OSSClient> clientCache = buildAsyncReloadingCache(Duration.ofSeconds(10L),
            new CacheLoader<Long, OSSClient>() {

                @Override
                public OSSClient load(Long id) {
                    FileConfigDO config = Objects.equals(CACHE_MASTER_ID, id) ?
                            fileConfigMapper.selectByMaster() : fileConfigMapper.selectById(id);
                    if (config != null) {
                        ossClientFactory.createOrUpdateClient(config.getId(), config.getStorage(), config.getConfig());
                    }
                    return ossClientFactory.getClient(null == config ? id : config.getId());
                }

            });


    @Override
    public Long createFileConfig(FileConfigSaveReqVO createReqVO) {
        FileConfigDO fileConfig = FileConfigConvert.INSTANCE.convert(createReqVO)
                .setConfig(parseClientConfig(createReqVO.getStorage(), createReqVO.getConfig()))
                // 默认非 master
                .setMaster(false);
        fileConfigMapper.insert(fileConfig);
        return fileConfig.getId();
    }

    @Override
    public void updateFileConfig(FileConfigSaveReqVO updateReqVO) {
        // 校验存在
        FileConfigDO config = validateFileConfigExists(updateReqVO.getId());
        // 更新
        FileConfigDO updateObj = FileConfigConvert.INSTANCE.convert(updateReqVO)
                .setConfig(parseClientConfig(config.getStorage(), updateReqVO.getConfig()));
        fileConfigMapper.updateById(updateObj);

        // 清空缓存
        clearCache(config.getId(), null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFileConfigMaster(Long id) {
        // 校验存在
        validateFileConfigExists(id);
        // 更新其它为非 master
        fileConfigMapper.updateBatch(new FileConfigDO().setMaster(false));
        // 更新
        fileConfigMapper.updateById(new FileConfigDO().setId(id).setMaster(true));

        // 清空缓存
        clearCache(null, true);
    }

    private OSSClientConfig parseClientConfig(Integer storage, Map<String, Object> config) {
        // 获取配置类。配置类带 @JsonTypeInfo，反序列化必须有 @class
        Class<? extends OSSClientConfig> configClass = OSSStorageEnum.getByStorage(storage)
                .getConfigClass();
        Map<String, Object> configWithType = new HashMap<>();
        if (config != null) {
            configWithType.putAll(config);
        }
        configWithType.put("@class", configClass.getName());
        OSSClientConfig clientConfig = JsonUtils.parseObject(JsonUtils.toJsonString(configWithType), configClass);
        // 参数校验
        ValidationUtils.validate(validator, clientConfig);
        // 设置参数
        return clientConfig;
    }

    @Override
    public void deleteFileConfig(Long id) {
        // 校验存在
        FileConfigDO config = validateFileConfigExists(id);
        if (Boolean.TRUE.equals(config.getMaster())) {
            throw exception(FILE_CONFIG_DELETE_FAIL_MASTER);
        }
        // 删除
        fileConfigMapper.deleteById(id);

        // 清空缓存
        clearCache(id, null);
    }

    @Override
    public void deleteFileConfigList(List<Long> ids) {
        // 校验是否有主配置
        List<FileConfigDO> configs = fileConfigMapper.selectByIds(ids);
        for (FileConfigDO config : configs) {
            if (Boolean.TRUE.equals(config.getMaster())) {
                throw exception(FILE_CONFIG_DELETE_FAIL_MASTER);
            }
        }

        // 批量删除
        fileConfigMapper.deleteByIds(ids);

        // 清空缓存
        ids.forEach(id -> clearCache(id, null));
    }

    /**
     * 清空指定文件配置
     *
     * @param id     配置编号
     * @param master 是否主配置
     */
    private void clearCache(Long id, Boolean master) {
        if (id != null) {
            clientCache.invalidate(id);
        }
        if (Boolean.TRUE.equals(master)) {
            clientCache.invalidate(CACHE_MASTER_ID);
        }
    }

    private FileConfigDO validateFileConfigExists(Long id) {
        FileConfigDO config = fileConfigMapper.selectById(id);
        if (config == null) {
            throw exception(FILE_CONFIG_NOT_EXISTS);
        }
        return config;
    }

    @Override
    public FileConfigDO getFileConfig(Long id) {
        return fileConfigMapper.selectById(id);
    }

    @Override
    public PageResult<FileConfigDO> getFileConfigPage(FileConfigPageReqVO pageReqVO) {
        return fileConfigMapper.selectPage(pageReqVO);
    }

    @Override
    public String testFileConfig(Long id) throws Exception {
        // 校验存在
        validateFileConfigExists(id);
        // 上传一张内存里生成的小图，确认存储器可写
        return getFileClient(id).upload(testImage(), UUIDUtils.get() + ".jpg", "image/jpeg");
    }

    /**
     * 测试上传用的 1×1 JPEG。不依赖 classpath 样例文件。
     *
     * @return 图片字节
     */
    private static byte[] testImage() throws IOException {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (!ImageIO.write(image, "jpg", out)) {
            throw new IOException("无法生成测试图片");
        }
        return out.toByteArray();
    }

    @Override
    public OSSClient getFileClient(Long id) {
        return clientCache.getUnchecked(id);
    }

    @Override
    public OSSClient getMasterFileClient() {
        return clientCache.getUnchecked(CACHE_MASTER_ID);
    }

}
