package io.github.portaldalaran.kalimdor.codegen.core;

import java.util.List;
import java.util.Map;

/**
 * 代码生成产物。
 *
 * @param files     仓库相对路径 → 源码内容，可直接落盘
 * @param menuSql   菜单与按钮权限的 INSERT 脚本（跑一次即可）
 * @param nextSteps 落盘后仍需人工确认的事项
 * @author aohee@163.com
 */
public record CodegenResult(
        Map<String, String> files,
        String menuSql,
        List<String> nextSteps) {
}
