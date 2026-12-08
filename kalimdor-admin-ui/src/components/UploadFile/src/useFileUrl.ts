import { type MaybeRef } from 'vue'
import { fillFileAccess, refreshFileAccess } from '@/api/infra/file'
import { FileAccessInfo, stripUrlQuery } from '@/components/UploadFile/src/fileAccess'

/** 按稳定 url 缓存临时读地址，expireAt 前 60 秒失效 */
const accessCache = new Map<string, FileAccessInfo>()
/** 同一稳定 url 并发 fill 合并为一次请求 */
const fillInFlight = new Map<string, Promise<FileAccessInfo | undefined>>()
/** 缩略图加载失败：回退原图后不再请求 thumb */
const thumbFailed = new Set<string>()
/** 原图/换签已失败：停止 error 重试，避免 404 换签死循环 */
const displayFailed = new Set<string>()

const PRE_EXPIRE_MS = 60 * 1000

export interface UseFileUrlOptions {
  /** 列表展示优先 thumbAccessUrl（预览仍用原图 accessUrl） */
  preferThumb?: MaybeRef<boolean>
}

const isFreshInfo = (info?: Partial<FileAccessInfo>) => {
  if (!info?.accessUrl) {
    return false
  }
  if (!info.expireAt) {
    return true
  }
  return Date.now() < info.expireAt - PRE_EXPIRE_MS
}

const isSignedUrl = (url: string) => url.includes('X-Amz-') || url.includes('Signature=')

/** 按 preferThumb 选取展示用读地址 */
const pickDisplayAccessUrl = (info: Partial<FileAccessInfo>, preferThumb: boolean) => {
  const stable = stripUrlQuery(info.url || '')
  if (preferThumb && info.thumbAccessUrl && !(stable && thumbFailed.has(stable))) {
    return info.thumbAccessUrl
  }
  return info.accessUrl || ''
}

/**
 * 写入读访问缓存（与已有字段合并，避免用 undefined 冲掉 thumbAccessUrl）
 */
export const putFileAccessCache = (info: FileAccessInfo) => {
  const stable = stripUrlQuery(info.url)
  if (!stable) {
    return
  }
  const prev = accessCache.get(stable)
  accessCache.set(stable, {
    url: stable,
    accessUrl: info.accessUrl || prev?.accessUrl || stable,
    thumbUrl: info.thumbUrl || prev?.thumbUrl,
    thumbAccessUrl: info.thumbAccessUrl || prev?.thumbAccessUrl,
    accessTicket: info.accessTicket || prev?.accessTicket,
    expireAt: info.expireAt || prev?.expireAt
  })
}

/** 读缓存中的完整读访问信息（含 thumbUrl），供批量建档回填缩略图 */
export const getCachedFileAccess = (url?: string): FileAccessInfo | undefined => {
  const stable = stripUrlQuery(url)
  if (!stable) {
    return undefined
  }
  return accessCache.get(stable)
}

/** 读缓存中的临时读地址；未命中则回退传入 url（可能已是现签地址） */
export const getCachedAccessUrl = (url?: string, preferThumb = false) => {
  const stable = stripUrlQuery(url)
  if (!stable) {
    return url || ''
  }
  const cached = accessCache.get(stable)
  if (cached) {
    const picked = pickDisplayAccessUrl({ ...cached, url: stable }, preferThumb)
    if (picked) {
      return picked
    }
  }
  return url || stable
}

/** 是否为可向后端现签的远程地址 */
const canFillRemoteUrl = (url: string) => {
  if (!url) {
    return false
  }
  if (url.startsWith('blob:') || url.startsWith('data:') || url.startsWith('wxfile:')) {
    return false
  }
  return url.startsWith('http://') || url.startsWith('https://') || url.startsWith('/')
}

/**
 * 批量现签并写入缓存（列表页冷加载可用）
 */
export const hydrateFileAccess = async (urls: string[]) => {
  const need = [
    ...new Set(
      (urls || [])
        .map((u) => stripUrlQuery(u))
        .filter((u) => canFillRemoteUrl(u) && !isFreshInfo(accessCache.get(u)))
    )
  ]
  if (need.length === 0) {
    return
  }
  for (let i = 0; i < need.length; i += 50) {
    const chunk = need.slice(i, i + 50)
    try {
      const list = await fillFileAccess(chunk)
      for (const item of list || []) {
        if (!item?.url || !item.accessUrl) {
          continue
        }
        putFileAccessCache({
          url: item.url,
          accessUrl: item.accessUrl,
          thumbUrl: item.thumbUrl,
          thumbAccessUrl: item.thumbAccessUrl,
          accessTicket: item.accessTicket,
          expireAt: item.expireAt
        })
      }
    } catch {
      // 批量现签失败不阻断页面
    }
  }
}

const toFileAccessInfo = (
  stableUrl: string,
  item: {
    accessUrl?: string
    thumbUrl?: string
    thumbAccessUrl?: string
    accessTicket?: string
    expireAt?: number
  }
): FileAccessInfo => ({
  url: stableUrl,
  accessUrl: item.accessUrl,
  thumbUrl: item.thumbUrl,
  thumbAccessUrl: item.thumbAccessUrl,
  accessTicket: item.accessTicket,
  expireAt: item.expireAt
})

/**
 * 把稳定 url 解析成可展示的临时地址；有票则过期/403 时换签；无票则 fill-access 冷加载
 */
export const useFileUrl = (
  source: MaybeRef<string | undefined>,
  extras?: MaybeRef<Partial<FileAccessInfo> | undefined>,
  options?: UseFileUrlOptions
) => {
  const displayUrl = ref('')
  const currentTicket = ref('')

  const applyDisplay = (
    info: Partial<FileAccessInfo>,
    preferThumb: boolean,
    fallbackStable: string
  ) => {
    const picked = pickDisplayAccessUrl({ ...info, url: info.url || fallbackStable }, preferThumb)
    displayUrl.value = picked || info.accessUrl || fallbackStable
  }

  /** 用 HMAC 票换一把新的读地址 */
  const refreshByTicket = async (stableUrl: string, ticket: string) => {
    if (displayFailed.has(stableUrl)) {
      return
    }
    const preferThumb = unref(options?.preferThumb) ?? false
    try {
      const list = await refreshFileAccess([ticket])
      const item =
        (list || []).find((row) => row.ticket === ticket || row.url === stableUrl) || list?.[0]
      if (item?.accessUrl) {
        const info = toFileAccessInfo(stableUrl, item)
        putFileAccessCache(info)
        applyDisplay(info, preferThumb, stableUrl)
        currentTicket.value = info.accessTicket || ticket
        return
      }
    } catch {
      // 换票失败时回退稳定地址，避免抛到页面
    }
    displayUrl.value = stableUrl
  }

  /** 冷加载：按稳定 url 现签一次；已现签过（含无缩略图）不再打 fill-access */
  const fillByUrl = async (stableUrl: string) => {
    const preferThumb = unref(options?.preferThumb) ?? false
    const cached = accessCache.get(stableUrl)
    if (isFreshInfo(cached)) {
      applyDisplay(cached || {}, preferThumb, stableUrl)
      currentTicket.value = cached?.accessTicket || ''
      return
    }
    let pending = fillInFlight.get(stableUrl)
    if (!pending) {
      pending = (async () => {
        try {
          const list = await fillFileAccess([stableUrl])
          const item = (list || []).find((row) => stripUrlQuery(row.url) === stableUrl) || list?.[0]
          if (item?.accessUrl) {
            const info = toFileAccessInfo(stableUrl, item)
            putFileAccessCache(info)
            return info
          }
        } catch {
          // ignore
        }
        return undefined
      })().finally(() => {
        fillInFlight.delete(stableUrl)
      })
      fillInFlight.set(stableUrl, pending)
    }
    const info = await pending
    if (info) {
      applyDisplay(info, preferThumb, stableUrl)
    } else {
      displayUrl.value = stableUrl
    }
    currentTicket.value = info?.accessTicket || ''
  }

  const resolve = async () => {
    const raw = unref(source) || ''
    const extra = unref(extras) || {}
    const preferThumb = unref(options?.preferThumb) ?? false
    // 列表接口已现签：直接展示。缩略图优先时只在缓存未命中时 fill 一次。
    if (raw && isSignedUrl(raw) && canFillRemoteUrl(raw)) {
      const stableFromSigned = stripUrlQuery(raw)
      putFileAccessCache({
        url: stableFromSigned,
        accessUrl: raw,
        thumbUrl: extra.thumbUrl,
        thumbAccessUrl: extra.thumbAccessUrl,
        accessTicket: extra.accessTicket,
        expireAt: extra.expireAt
      })
      currentTicket.value =
        extra.accessTicket || accessCache.get(stableFromSigned)?.accessTicket || ''
      if (preferThumb) {
        const cached = accessCache.get(stableFromSigned)
        if (cached?.thumbAccessUrl && !thumbFailed.has(stableFromSigned)) {
          applyDisplay(cached, true, stableFromSigned)
          return
        }
        if (isFreshInfo(cached)) {
          applyDisplay(cached || {}, true, stableFromSigned)
          return
        }
        await fillByUrl(stableFromSigned)
        return
      }
      displayUrl.value = raw
      return
    }
    if (extra.accessUrl && isFreshInfo(extra) && extra.accessUrl.includes('?')) {
      applyDisplay(extra, preferThumb, stripUrlQuery(extra.url || raw || extra.accessUrl))
      currentTicket.value = extra.accessTicket || ''
      const stableFromExtra = stripUrlQuery(extra.url || raw || extra.accessUrl)
      if (stableFromExtra) {
        putFileAccessCache({
          url: stableFromExtra,
          accessUrl: extra.accessUrl,
          thumbUrl: extra.thumbUrl,
          thumbAccessUrl: extra.thumbAccessUrl,
          accessTicket: extra.accessTicket,
          expireAt: extra.expireAt
        })
      }
      return
    }
    const stableUrl = stripUrlQuery(raw)
    if (!stableUrl) {
      displayUrl.value = ''
      currentTicket.value = ''
      return
    }
    const cached = accessCache.get(stableUrl)
    const merged: FileAccessInfo = {
      url: stableUrl,
      accessUrl: extra.accessUrl || cached?.accessUrl,
      thumbUrl: extra.thumbUrl || cached?.thumbUrl,
      thumbAccessUrl: extra.thumbAccessUrl || cached?.thumbAccessUrl,
      accessTicket: extra.accessTicket || cached?.accessTicket,
      expireAt: extra.expireAt || cached?.expireAt
    }
    if (merged.accessUrl && merged.accessTicket) {
      putFileAccessCache(merged)
    }
    currentTicket.value = merged.accessTicket || ''
    if (isFreshInfo(merged) && merged.accessUrl !== stableUrl) {
      applyDisplay(merged, preferThumb, stableUrl)
      return
    }
    if (merged.accessTicket) {
      await refreshByTicket(stableUrl, merged.accessTicket)
      return
    }
    if (canFillRemoteUrl(stableUrl)) {
      await fillByUrl(stableUrl)
      return
    }
    displayUrl.value = pickDisplayAccessUrl(merged, preferThumb) || merged.accessUrl || stableUrl
  }

  watch([() => unref(source), () => unref(options?.preferThumb)], () => resolve(), {
    immediate: true
  })

  watch(
    () => {
      const extra = unref(extras)
      return [
        extra?.accessUrl,
        extra?.accessTicket,
        extra?.expireAt,
        extra?.thumbAccessUrl
      ] as const
    },
    () => resolve()
  )

  /**
   * img 加载失败：缩略图失败回退原图且不再请求；原图失败最多换签一次。
   */
  const onDisplayError = () => {
    const raw = unref(source) || ''
    const stableUrl = stripUrlQuery(raw)
    if (!stableUrl) {
      return
    }
    const preferThumb = unref(options?.preferThumb) ?? false
    const cached = accessCache.get(stableUrl)
    if (preferThumb && !thumbFailed.has(stableUrl) && cached?.accessUrl) {
      thumbFailed.add(stableUrl)
      applyDisplay(cached, false, stableUrl)
      return
    }
    if (displayFailed.has(stableUrl)) {
      return
    }
    displayFailed.add(stableUrl)
    if (currentTicket.value) {
      refreshByTicket(stableUrl, currentTicket.value)
    }
  }

  return {
    displayUrl,
    onDisplayError
  }
}
