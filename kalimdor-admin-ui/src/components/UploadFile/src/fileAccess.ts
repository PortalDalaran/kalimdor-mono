/** 文件读访问信息：稳定 url + 临时 accessUrl + 刷新票 */
export interface FileAccessInfo {
  url: string
  accessUrl?: string
  /** 缩略图稳定地址（仅图片；路径约定推导） */
  thumbUrl?: string
  /** 缩略图临时读地址（私有桶为预签名 GET） */
  thumbAccessUrl?: string
  accessTicket?: string
  expireAt?: number
}

/**
 * 剥掉 URL query（含历史签名参数），得到可入库的稳定地址
 */
export const stripUrlQuery = (url?: string): string => {
  if (!url) {
    return ''
  }
  const index = url.indexOf('?')
  return index >= 0 ? url.substring(0, index) : url
}

/** 可生成缩略图的图片扩展名（与后端 ThumbPathUtils.IMAGE_EXTS 保持一致） */
const THUMB_IMAGE_EXTS = ['jpg', 'jpeg', 'png', 'bmp', 'gif']

/**
 * 按路径约定推导缩略图稳定地址：xxx/aaa.jpg -> xxx/aaa_t400.jpg
 * <p>
 * 仅用于已知缩略图已落库时的展示推导；上传解析勿用（生成失败时对象不存在）。
 */
export const deriveThumbUrl = (url?: string): string => {
  const stable = stripUrlQuery(url)
  if (!stable) {
    return ''
  }
  const slash = stable.lastIndexOf('/')
  const dot = stable.lastIndexOf('.')
  if (dot <= slash + 1) {
    return ''
  }
  const ext = stable.substring(dot + 1).toLowerCase()
  if (!THUMB_IMAGE_EXTS.includes(ext)) {
    return ''
  }
  return stable.substring(0, dot) + '_t400.jpg'
}

/**
 * 列表展示用缩略图地址：优先业务 thumbUrl，否则按主图路径推导。
 */
export const resolveListThumbUrl = (thumbUrl?: string, mediaUrl?: string): string => {
  const fromField = stripUrlQuery(thumbUrl)
  if (fromField) {
    return fromField
  }
  return deriveThumbUrl(mediaUrl) || stripUrlQuery(mediaUrl) || ''
}

/**
 * 解析上传接口 data：兼容旧版裸字符串与新版 FileUploadRespVO。
 * <p>
 * 缩略图地址仅信任后端返回（生成成功才会签发）；不再本地推导，避免写入不存在的 _t400 URL。
 */
export const parseUploadResult = (data: unknown): FileAccessInfo => {
  if (data == null) {
    return { url: '' }
  }
  if (typeof data === 'string') {
    return { url: stripUrlQuery(data), accessUrl: data }
  }
  const record = data as Record<string, unknown>
  const rawUrl = typeof record.url === 'string' ? record.url : ''
  const url = stripUrlQuery(rawUrl)
  const thumbUrl =
    typeof record.thumbUrl === 'string' && record.thumbUrl ? record.thumbUrl : undefined
  return {
    url,
    accessUrl: typeof record.accessUrl === 'string' ? record.accessUrl : rawUrl,
    thumbUrl,
    thumbAccessUrl: typeof record.thumbAccessUrl === 'string' ? record.thumbAccessUrl : undefined,
    accessTicket: typeof record.accessTicket === 'string' ? record.accessTicket : undefined,
    expireAt: typeof record.expireAt === 'number' ? record.expireAt : undefined
  }
}
