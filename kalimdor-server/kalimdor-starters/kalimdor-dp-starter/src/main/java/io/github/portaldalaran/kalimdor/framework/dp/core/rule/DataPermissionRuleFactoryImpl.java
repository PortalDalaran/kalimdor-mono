package io.github.portaldalaran.kalimdor.framework.dp.core.rule;

import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import io.github.portaldalaran.kalimdor.framework.dp.core.annotation.DataPermission;
import io.github.portaldalaran.kalimdor.framework.dp.core.aop.DataPermissionContextHolder;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 默认的 DataPermissionRuleFactoryImpl 实现类
 * 支持通过 {@link DataPermissionContextHolder} 过滤数据权限
 *
 * @author aohee@163.com
 */
@RequiredArgsConstructor
public class DataPermissionRuleFactoryImpl implements DataPermissionRuleFactory {

    /**
     * 数据权限规则数组
     */
    private final List<DataPermissionRule> rules;

    @Override
    public List<DataPermissionRule> getDataPermissionRules() {
        return rules;
    }

    @Override // mappedStatementId 参数，暂时没有用。以后，可以基于 mappedStatementId + DataPermission 进行缓存
    public List<DataPermissionRule> getDataPermissionRule(String mappedStatementId) {
        // 1. 无数据权限
        if (CollectionUtils.isEmpty(rules)) {
            return Collections.emptyList();
        }
        // 2. 未配置，则默认开启
        DataPermission dataPermission = DataPermissionContextHolder.get();
        if (dataPermission == null) {
            return rules;
        }
        // 3. 已配置，但禁用
        if (!dataPermission.enable()) {
            return Collections.emptyList();
        }

        // 4. 已配置，只选择部分规则
        List<Class<? extends DataPermissionRule>> includeRules = Arrays.asList(dataPermission.includeRules());
        if (!includeRules.isEmpty()) {
            // 一般规则不会太多，所以不采用 HashSet 查询
            return rules.stream().filter(rule -> includeRules.contains(rule.getClass()))
                    .collect(Collectors.toList());
        }
        // 5. 已配置，只排除部分规则
        List<Class<? extends DataPermissionRule>> excludeRules = Arrays.asList(dataPermission.excludeRules());
        if (!excludeRules.isEmpty()) {
            // 一般规则不会太多，所以不采用 HashSet 查询
            return rules.stream().filter(rule -> !excludeRules.contains(rule.getClass()))
                    .collect(Collectors.toList());
        }
        // 6. 已配置，全部规则
        return rules;
    }

}
