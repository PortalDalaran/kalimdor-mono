package io.github.portaldalaran.kalimdor.framework.fio.excel.annotation;

import java.lang.annotation.*;

/**
 * 字典格式化
 *
 * @author aohee@163.com
 * @apiNote 实现将字典数据的值，格式化成字典数据的标签
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface DictFormat {

    /**
     * 例如说，SysDictTypeConstants、InfDictTypeConstants
     *
     * @return
     */
    String value();

}
