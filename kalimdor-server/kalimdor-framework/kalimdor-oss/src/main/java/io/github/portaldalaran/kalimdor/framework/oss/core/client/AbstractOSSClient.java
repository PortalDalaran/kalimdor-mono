package io.github.portaldalaran.kalimdor.framework.oss.core.client;

import io.github.portaldalaran.kalimdor.framework.commons.http.HttpContextUtils;
import lombok.extern.slf4j.Slf4j;

import java.text.MessageFormat;

/**
 * 文件客户端的抽象类，提供模板方法，减少子类的冗余代码
 *
 * @author 芋道源码
 */
@Slf4j
public abstract class AbstractOSSClient<Config extends OSSClientConfig> implements OSSClient {

    /**
     * 配置编号
     */
    private final Long id;
    /**
     * 文件配置
     */
    protected Config config;

    public AbstractOSSClient(Long id, Config config) {
        this.id = id;
        this.config = config;
    }

    /**
     * 初始化
     */
    public final void init() {
        doInit();
        log.debug("[init][配置({}) 初始化完成]", config);
    }

    /**
     * 自定义初始化
     */
    protected abstract void doInit();

    public final void refresh(Config config) {
        // 判断是否更新
        if (config.equals(this.config)) {
            return;
        }
        log.info("[refresh][配置({})发生变化，重新初始化]", config);
        this.config = config;
        // 初始化
        this.init();
    }

    @Override
    public Long getId() {
        return id;
    }

    /**
     * 格式化文件的 URL 访问地址
     * 使用场景：local、ftp、db，通过 FileController 的 getFile 来获取文件内容
     *
     * @param domain 自定义域名
     * @param path   文件路径
     * @return URL 访问地址
     */
    protected String formatFileUrl(String domain, String path) {
        return MessageFormat.format("{0}/admin-api/infra/file/{1}/get/{2}", domain, getId(), path);
    }

    @Override
    public String parsePath(String url) {
        String clean = HttpContextUtils.removeUrlQuery(url);
        if (clean == null) {
            return url;
        }
        String marker = "/infra/file/" + getId() + "/get/";
        int idx = clean.indexOf(marker);
        if (idx >= 0) {
            return clean.substring(idx + marker.length());
        }
        return clean;
    }

}
