package io.github.portaldalaran.kalimdor.infra.support;

import io.github.portaldalaran.taming.pojo.QueryCriteria;
import io.github.portaldalaran.taming.pojo.QueryCriteriaParam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 核对 {@code @RequestQueryParam} 写进查询对象的条件。
 * 带运算符的参数只进 criteria，不写同名属性；等值查询的运算符是空串。
 *
 * @author aohee@163.com
 */
public final class QueryCriteriaChecks {

    private QueryCriteriaChecks() {
    }

    /**
     * 按字段名找到条件，核对运算符和请求里的原始值。
     *
     * @param criteria  解析后的查询对象
     * @param name      字段名
     * @param operation 运算符，等值查询为空串
     * @param value     请求里的原始值
     */
    public static void assertCriteria(QueryCriteria<?> criteria, String name, String operation, Object value) {
        assertNotNull(criteria.getCriteriaParams(), "criteriaParams 未装配");
        QueryCriteriaParam<?> found = null;
        for (QueryCriteriaParam<?> param : criteria.getCriteriaParams()) {
            if (name.equals(param.getName())) {
                found = param;
                break;
            }
        }
        assertNotNull(found, () -> "缺少条件 " + name + "，实际 " + criteria.getCriteriaParams());
        assertEquals(operation, found.getOperation());
        assertEquals(value, found.getValue());
    }
}
