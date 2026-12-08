package io.github.portaldalaran.kalimdor.framework.commons.spring;

import io.github.portaldalaran.kalimdor.framework.commons.clazz.ReflectionUtils;
import org.springframework.aop.framework.AdvisedSupport;
import org.springframework.aop.framework.AopProxy;
import org.springframework.aop.support.AopUtils;

/**
 * Spring AOP 工具类
 * <a href="http://www.bubuko.com/infodetail-3471885.html">参考波克尔实现</a>
 *
 * @author aohee@163.com
 */
public class SpringAopUtils {

    /**
     * 获取代理的目标对象
     *
     * @param proxy 代理对象
     * @return 目标对象
     */
    public static Object getTarget(Object proxy) throws Exception {
        // 不是代理对象
        if (!AopUtils.isAopProxy(proxy)) {
            return proxy;
        }
        // Jdk 代理
        if (AopUtils.isJdkDynamicProxy(proxy)) {
            return getJdkDynamicProxyTargetObject(proxy);
        }
        // Cglib 代理
        return getCglibProxyTargetObject(proxy);
    }

    private static Object getCglibProxyTargetObject(Object proxy) throws Exception {
        Object dynamicAdvisedInterceptor = ReflectionUtils.getFieldValue(proxy, "CGLIB$CALLBACK_0");
        AdvisedSupport advisedSupport = (AdvisedSupport) ReflectionUtils.getFieldValue(dynamicAdvisedInterceptor, "advised");
        assert advisedSupport != null;
        return advisedSupport.getTargetSource().getTarget();
    }

    private static Object getJdkDynamicProxyTargetObject(Object proxy) throws Exception {
        AopProxy aopProxy = (AopProxy) ReflectionUtils.getFieldValue(proxy, "h");
        AdvisedSupport advisedSupport = (AdvisedSupport) ReflectionUtils.getFieldValue(aopProxy, "advised");
        assert advisedSupport != null;
        return advisedSupport.getTargetSource().getTarget();
    }

}
