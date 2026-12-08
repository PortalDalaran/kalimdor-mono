import { fillFileAccess } from '@/api/infra/file'
import {
  FileAccessInfo,
  parseUploadResult,
  stripUrlQuery
} from '@/components/UploadFile/src/fileAccess'
import { putFileAccessCache, getCachedAccessUrl } from '@/components/UploadFile/src/useFileUrl'

/** 会话内：临时 accessUrl → 稳定 url（富文本写回用） */
const accessToStable = new Map<string, string>()
/** 会话内：稳定 url → 临时 accessUrl（编辑器预览用） */
const stableToAccess = new Map<string, string>()

/** 从 HTML 抽取 img/video/source 的 src */
const MEDIA_SRC_RE = /<(?:img|video|source)\b[^>]*?\bsrc=["']([^"']+)["']/gi

/**
 * 记录本次上传的稳定地址与临时读地址映射
 */
export const rememberEditorMedia = (info: FileAccessInfo) => {
  const stable = stripUrlQuery(info.url)
  if (!stable) {
    return
  }
  const access = info.accessUrl || stable
  accessToStable.set(access, stable)
  stableToAccess.set(stable, access)
  const accessWithoutQuery = stripUrlQuery(access)
  if (accessWithoutQuery && accessWithoutQuery !== access) {
    accessToStable.set(accessWithoutQuery, stable)
  }
  putFileAccessCache({
    url: stable,
    accessUrl: access,
    accessTicket: info.accessTicket,
    expireAt: info.expireAt
  })
}

/**
 * 抽取富文本中的媒体地址（去重、剥 query）
 */
export const extractEditorMediaUrls = (html: string): string[] => {
  if (!html) {
    return []
  }
  const urls: string[] = []
  const seen = new Set<string>()
  MEDIA_SRC_RE.lastIndex = 0
  let match: RegExpExecArray | null
  while ((match = MEDIA_SRC_RE.exec(html)) !== null) {
    const stable = stripUrlQuery(match[1] || '')
    if (!stable || seen.has(stable) || stable.startsWith('data:') || stable.startsWith('blob:')) {
      continue
    }
    seen.add(stable)
    urls.push(stable)
  }
  return urls
}

/**
 * 将 HTML 中的临时读地址还原为稳定 url，供 v-model / 入库
 */
export const toPersistEditorHtml = (html: string): string => {
  if (!html || accessToStable.size === 0) {
    return html || ''
  }
  let result = html
  for (const [access, stable] of accessToStable) {
    if (access && stable && access !== stable && result.includes(access)) {
      result = result.split(access).join(stable)
    }
  }
  return result
}

/**
 * 将 HTML 中的稳定 url 替换为会话内临时读地址，供编辑器内预览
 */
export const toDisplayEditorHtml = (html: string): string => {
  if (!html || stableToAccess.size === 0) {
    return html || ''
  }
  let result = html
  for (const [stable, access] of stableToAccess) {
    if (stable && access && access !== stable && result.includes(stable)) {
      result = result.split(stable).join(access)
    }
  }
  return result
}

/**
 * 冷加载：对 HTML 中稳定 url 批量 fill-access，再换成可预览地址
 */
export const hydrateEditorHtml = async (html: string): Promise<string> => {
  const persist = toPersistEditorHtml(html || '')
  const urls = extractEditorMediaUrls(persist)
  // 先吃上传/封面等链路已写入的缓存，减少重复 fill
  for (const url of urls) {
    const cached = getCachedAccessUrl(url)
    if (cached && cached !== url) {
      rememberEditorMedia({ url, accessUrl: cached })
    }
  }
  const needFill = urls.filter((url) => {
    const access = stableToAccess.get(url)
    return !access || access === url
  })
  if (needFill.length > 0) {
    try {
      // 后端单次上限 50
      for (let i = 0; i < needFill.length; i += 50) {
        const chunk = needFill.slice(i, i + 50)
        const list = await fillFileAccess(chunk)
        const rows = list || []
        for (let j = 0; j < chunk.length; j++) {
          const requested = chunk[j]
          const item = rows.find((row) => stripUrlQuery(row?.url) === requested) || rows[j]
          const accessUrl = item?.accessUrl || requested
          // 必须按「HTML 里的稳定 url」建映射，否则服务端回写 url 与原文不一致时替换失败
          rememberEditorMedia({
            url: requested,
            accessUrl,
            accessTicket: item?.accessTicket,
            expireAt: item?.expireAt
          })
          const returned = stripUrlQuery(item?.url)
          if (returned && returned !== requested) {
            rememberEditorMedia({
              url: returned,
              accessUrl,
              accessTicket: item?.accessTicket,
              expireAt: item?.expireAt
            })
          }
        }
      }
    } catch {
      // 现签失败时仍返回稳定 HTML，避免阻断编辑
    }
  }
  return toDisplayEditorHtml(persist)
}

/**
 * 从上传响应解析并登记映射，返回编辑器 insert 用的展示地址与稳定地址。
 * <p>
 * 富文本只入库原图稳定 url，不使用 thumbUrl（缩略图留给列表/封面）。
 */
export const resolveEditorInsertUrl = (
  data: unknown
): { displayUrl: string; stableUrl: string } => {
  const parsed = parseUploadResult(data)
  rememberEditorMedia(parsed)
  return {
    stableUrl: parsed.url,
    displayUrl: parsed.accessUrl || parsed.url
  }
}
