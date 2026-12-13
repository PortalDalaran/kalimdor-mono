import request from '@/config/axios'

/** 管理端智能体令牌 */
export const entity = {
  name: 'MCP令牌管理',
  code: 'AuthMcpTokenClient',
  module: 'auth',
  modelVar: 'mcpToken',
  routePath: 'mcp-token'
}

export interface OAuth2McpTokenVO {
  id?: number
  accessTokenMasked?: string
  expiresTime?: string
  createTime?: string
}

export interface OAuth2McpTokenCreateVO {
  accessToken?: string
  expiresTime?: string
  endpoint?: string
  hint?: string
}

export interface McpTokenCreateReq {
  expiresTime?: string
}

/** 签发令牌。明文只在这次响应里 */
export const create = (data?: McpTokenCreateReq) => {
  return request.post<OAuth2McpTokenCreateVO>({ url: '/auth/oauth2-mcp-token/create', data })
}

/** 分页自己的令牌 */
export const page = (params: PageParam) => {
  return request.get({ url: '/auth/oauth2-mcp-token/page', params })
}

/** 按编号吊销令牌 */
export const deleteById = (id: number) => {
  return request.delete({ url: '/auth/oauth2-mcp-token/delete?id=' + id })
}
