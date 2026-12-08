package io.github.portaldalaran.kalimdor.framework.mcp.core.annotation;

/**
 * MCP 工具的风险等级。
 *
 * @author kalimdor
 */
public enum RiskLevel {

    /**
     * 只读 / 纯计算，不修改任何数据。默认所有工具的等级。
     */
    SAFE,

    /**
     * 写业务数据（DB / 文件存储等）。需要显式授权，独立线程池，更严格限流。
     */
    PRIVILEGED,

    /**
     * 写外部资源（落盘、调外部 API、发邮件、commit 代码等）。需显式开关 + 二次确认。
     */
    DESTRUCTIVE
}
