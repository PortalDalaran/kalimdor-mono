/**
 * MCP（Model Context Protocol）Server 框架层。
 * <p>
 * 详细设计见 <code>design/McpService.md</code>。
 * <p>
 * 模块约定：
 * <ul>
 *   <li>{@code annotation/}：{@code @McpModule}、{@code @McpMapping}、{@code @McpParam}</li>
 *   <li>{@code registry/}：启动期扫描 + 工具注册中心</li>
 *   <li>{@code protocol/}：JSON-RPC 2.0 协议层</li>
 *   <li>{@code executor/}：三档隔离线程池 + DeferredResult 异步</li>
 *   <li>{@code security/}：scope 校验、限流、Spring Security 适配</li>
 *   <li>{@code audit/}：写入 {@code system_operate_log}（{@code type=MCP}）</li>
 *   <li>{@code controller/}：按 module 暴露 {@code /mcp-api/endpoint/{module}}（前缀见 {@code kalimdor.web.mcp-api.prefix}）</li>
 * </ul>
 *
 * @author kalimdor
 */
package io.github.portaldalaran.kalimdor.framework.mcp;
