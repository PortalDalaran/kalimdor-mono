import request from '@/config/axios'

/** 文件预签名地址（直传 PUT） */
export interface FilePresignedUrlRespVO {
  /** 文件配置编号 */
  configId: number
  /** 文件上传 URL */
  uploadUrl: string
  /** 稳定 URL，入库 / v-model 只用这个 */
  url: string
  /** 临时读地址 */
  accessUrl?: string
  /** HMAC 刷新票 */
  accessTicket?: string
  /** accessUrl 过期时间（epoch 毫秒） */
  expireAt?: number
  /** 文件路径 */
  path: string
}

/** 上传响应（HTTP 不再返回裸字符串） */
export interface FileUploadRespVO {
  id?: number
  configId?: number
  path?: string
  name?: string
  type?: string
  size?: number
  url: string
  accessUrl?: string
  thumbUrl?: string
  thumbAccessUrl?: string
  accessTicket?: string
  expireAt?: number
}

/** 读访问刷新结果 */
export interface FileAccessRespVO {
  url: string
  accessUrl?: string
  /** 缩略图稳定地址 */
  thumbUrl?: string
  /** 缩略图临时读地址（列表展示优先） */
  thumbAccessUrl?: string
  accessTicket?: string
  expireAt?: number
  ticket?: string
}

// 查询文件列表
export const getFilePage = (params: PageParam) => {
  return request.get({ url: '/infra/file/page', params })
}

// 删除文件
export const deleteFile = (id: number) => {
  return request.delete({ url: '/infra/file/delete?id=' + id })
}

// 批量删除文件
export const deleteFileList = (ids: number[]) => {
  return request.delete({ url: '/infra/file/delete-list', params: { ids: ids.join(',') } })
}

// 获取文件预签名地址（上传 PUT）
export const getFilePresignedUrl = (name: string, directory?: string) => {
  return request.get<FilePresignedUrlRespVO>({
    url: '/infra/file/presigned-url',
    params: { name, directory }
  })
}

// 按 HMAC 票刷新读签名
export const refreshFileAccess = (tickets: string[]) => {
  return request.post<FileAccessRespVO[]>({
    url: '/infra/file/refresh-access',
    data: { tickets }
  })
}

// 按稳定 url 批量现签（富文本冷加载）
export const fillFileAccess = (urls: string[]) => {
  return request.post<FileAccessRespVO[]>({
    url: '/infra/file/fill-access',
    data: { urls }
  })
}

// 创建文件（直传后记账）
export const createFile = (data: any) => {
  return request.post({ url: '/infra/file/create', data })
}

// 上传文件
export const updateFile = (data: any, onUploadProgress?: Function) => {
  return request.upload({ url: '/infra/file/upload', data, onUploadProgress })
}
