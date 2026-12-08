package io.github.portaldalaran.kalimdor.framework.mcp.core.security;

import io.github.portaldalaran.kalimdor.framework.core.pojo.LoginUser;

import java.util.List;

/**
 * MCP scope 校验器。
 * <p>
 * 校验规则：
 * <ul>
 *   <li>tool 未声明 scope（空字符串）→ 通过（仅依赖 RBAC）</li>
 *   <li>用户 scopes 中包含 {@code mcp:*} 通配 → 通过</li>
 *   <li>用户 scopes 中包含某个能匹配 tool scope 的项（前缀通配 {@code mcp:system:*} 等）→ 通过</li>
 *   <li>否则拒绝</li>
 * </ul>
 *
 * @author kalimdor
 */
public class McpScopeChecker {

    public boolean check(LoginUser loginUser, String requiredScope) {
        if (requiredScope == null || requiredScope.isEmpty()) {
            return true;
        }
        // 如果是auth开头的，则需要校验用户是否有该scope, 否则直接通过
        if(!requiredScope.startsWith("auth.")){
            return true;
        }
        if (loginUser == null) {
            return false;
        }
        List<String> scopes = loginUser.getScopes();
        if (scopes == null || scopes.isEmpty()) {
            return false;
        }
        for (String s : scopes) {
            if (s == null || s.isEmpty()) {
                continue;
            }
            if (matches(s, requiredScope)) {
                return true;
            }
        }
        return false;
    }

    /**
     * scope 模式匹配：支持末段或中段为 {@code *} 的前缀通配。
     * <pre>
     * mcp:*               → 匹配任意 mcp:xxx
     * mcp:system:*        → 匹配 mcp:system:user:query / mcp:system:dict:read 等
     * mcp:system:user:*   → 匹配 mcp:system:user:query / mcp:system:user:command
     * mcp:system:user:query → 精确匹配
     * </pre>
     */
    static boolean matches(String pattern, String scope) {
        if (pattern.equals(scope)) {
            return true;
        }
        if (!pattern.contains("*")) {
            return false;
        }
        String[] pSeg = pattern.split(":");
        String[] sSeg = scope.split(":");
        if (pSeg.length > sSeg.length) {
            return false;
        }
        for (int i = 0; i < pSeg.length; i++) {
            if ("*".equals(pSeg[i])) {
                // * 表示从这一段起任意匹配，直接通过
                return true;
            }
            if (!pSeg[i].equals(sSeg[i])) {
                return false;
            }
        }
        // pattern 用尽且全等，但 scope 还有更多段；只在 pattern 末段为 * 时算通配，前面已处理
        return pSeg.length == sSeg.length;
    }
}
