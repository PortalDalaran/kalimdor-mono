import request from '@/config/axios'

export interface OAuth2TokenVO {
  id: number
  accessToken: string
  refreshToken: string
  userId: number
  userType: number
  clientId: string
  createTime: Date
  expiresTime: Date
}

export interface McpTokenCreateReq {
  expiresTime?: string
}

export const create = (data?: McpTokenCreateReq) => {
  return request.post({ url: '/auth/oauth2-mcp-token/create', data })
}

export const page = (params: PageParam) => {
  return request.get({ url: '/auth/oauth2-mcp-token/page', params })
}

export const deleteAccessToken = (accessToken: string) => {
  return request.delete({
    url: '/auth/oauth2-mcp-token/delete?accessToken=' + encodeURIComponent(accessToken)
  })
}
