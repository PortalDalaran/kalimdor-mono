/**
 * 天地图调用约定（浏览器一律 https；官方文档常见 http，实际 http 瓦片易 403）
 *
 * 地图服务图层类型见：https://lbs.tianditu.gov.cn/server/MapService.html
 * 地址格式：https://t{0-7}.tianditu.gov.cn/{layer}_{proj}/wmts?...&tk=
 *
 * 1. JavaScript API 4.0
 *    https://api.tianditu.gov.cn/api?v=4.0&tk=您的密钥
 *
 * 2. 地图服务 WMTS（默认矢量底图 vec_w）
 *    https://t0.tianditu.gov.cn/vec_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0
 *      &LAYER=vec&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles
 *      &TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=您的密钥
 *
 * 3. 应用服务
 *    https://api.tianditu.gov.cn/geocoder?ds={"keyWord":"..."}&tk=您的密钥
 */

/** 补丁版本：升级后强制重装，避免 HMR 残留旧 rewrite（直连 t0 导致 403） */
const TIANDITU_URL_PATCH_VERSION = 3

declare global {
  interface Window {
    T: any
    TMAP_NORMAL_MAP?: any
    TMAP_SATELLITE_MAP?: any
    TMAP_HYBRID_MAP?: any
    TMAP_TERRAIN_MAP?: any
    TMAP_TERRAIN_HYBRID_MAP?: any
    __TIANDITU_HTTPS_PATCH__?: number
    __TIANDITU_IMG_SRC_DESC__?: PropertyDescriptor
    __TIANDITU_SET_ATTRIBUTE__?: typeof Element.prototype.setAttribute
    [key: string]: any
  }
}

const stripQuotes = (value?: string) => (value || '').replace(/^['"]|['"]$/g, '')
const normalizeBaseUrl = (url: string) => url.replace(/\/+$/, '')

/** 强制 https */
export const forceHttps = (url: string) => {
  if (!url) {
    return url
  }
  return url.replace(/^http:\/\//i, 'https://')
}

const DEFAULT_API_BASE = 'https://api.tianditu.gov.cn'
const DEFAULT_TILE_BASE = 'https://t0.tianditu.gov.cn'

let globalKey = stripQuotes(import.meta.env.VITE_TIANDITU_MAP_KEY)
let loadPromise: Promise<void> | null = null

export interface LoadTiandituMapSdkOptions {
  tk?: string
  timeout?: number
}

export interface TiandituGeocodeResult {
  address: string
  lng?: number
  lat?: number
}

/**
 * MapService 图层业务标识
 * @see https://lbs.tianditu.gov.cn/server/MapService.html
 */
export type TiandituLayerKind =
  | 'vec' // 矢量底图
  | 'cva' // 矢量注记（中文）
  | 'eva' // 矢量注记（英文）
  | 'img' // 影像底图
  | 'cia' // 影像注记（中文）
  | 'eia' // 影像注记（英文）
  | 'ter' // 地形晕渲
  | 'cta' // 地形注记
  | 'ibo' // 境界（省级以上）

/** 投影：w 球面墨卡托 | c 经纬度 */
export type TiandituProjection = 'w' | 'c'

/** 服务代码，如 img_w、cia_c */
export type TiandituLayerCode = `${TiandituLayerKind}_${TiandituProjection}`

/**
 * 常用地图样式（底图 ± 注记组合）
 * 默认 vec = 矢量底图
 */
export type TiandituMapType =
  | 'vec' // 矢量底图（默认）
  | 'vec_cva' // 矢量 + 中文注记
  | 'vec_eva' // 矢量 + 英文注记
  | 'img' // 影像底图
  | 'img_cia' // 影像 + 中文注记
  | 'img_eia' // 影像 + 英文注记
  | 'ter' // 地形底图
  | 'ter_cta' // 地形 + 注记

export const TIANDITU_LAYER_KINDS: readonly TiandituLayerKind[] = [
  'vec',
  'cva',
  'eva',
  'img',
  'cia',
  'eia',
  'ter',
  'cta',
  'ibo'
] as const

/** 样式 → 图层列表（不含投影后缀） */
export const TIANDITU_MAP_TYPE_LAYERS: Record<TiandituMapType, TiandituLayerKind[]> = {
  img: ['img'],
  img_cia: ['img', 'cia'],
  img_eia: ['img', 'eia'],
  vec: ['vec'],
  vec_cva: ['vec', 'cva'],
  vec_eva: ['vec', 'eva'],
  ter: ['ter'],
  ter_cta: ['ter', 'cta']
}

/** 是否走本地代理（去掉 Referer，规避浏览器端 Key「域名不匹配」403） */
export const shouldUseTiandituProxy = () => {
  if (import.meta.env.DEV) {
    return true
  }
  // 允许用环境变量强制（需部署侧同样配置 /tianditu-* 反代）
  const flag = stripQuotes(import.meta.env.VITE_TIANDITU_USE_PROXY || '').toLowerCase()
  return flag === 'true' || flag === '1'
}

export const getTiandituApiBase = () => {
  const configured = normalizeBaseUrl(stripQuotes(import.meta.env.VITE_TIANDITU_API_BASE) || '')
  // 已配置相对代理路径时优先
  if (configured.startsWith('/')) {
    return configured
  }
  // 本地开发：Vite proxy 去掉 Referer，否则会 403「域名不匹配」
  if (shouldUseTiandituProxy()) {
    return '/tianditu-api'
  }
  return forceHttps(configured || DEFAULT_API_BASE)
}

export const getTiandituTileBase = () => {
  const configured = normalizeBaseUrl(stripQuotes(import.meta.env.VITE_TIANDITU_TILE_BASE) || '')
  if (configured.startsWith('/')) {
    return configured
  }
  if (shouldUseTiandituProxy()) {
    return '/tianditu-tile'
  }
  return forceHttps(configured || DEFAULT_TILE_BASE)
}

/**
 * 把天地图绝对地址改写为可访问地址
 * - 开发：→ /tianditu-tile|api（Vite 代理且移除 Referer）
 * - 生产：http → https
 */
export const rewriteTiandituUrl = (url: string) => {
  if (typeof url !== 'string' || !url) {
    return url
  }
  if (shouldUseTiandituProxy()) {
    const tileMatch = url.match(/^https?:\/\/t[0-7]\.tianditu\.gov\.cn\/(.*)$/i)
    if (tileMatch) {
      return `/tianditu-tile/${tileMatch[1]}`
    }
    const apiMatch = url.match(/^https?:\/\/api\.tianditu\.gov\.cn\/(.*)$/i)
    if (apiMatch) {
      return `/tianditu-api/${apiMatch[1]}`
    }
    return url
  }
  if (/^http:\/\/([a-z0-9-]+\.)*tianditu\.gov\.cn/i.test(url)) {
    return forceHttps(url)
  }
  return url
}

/** https://t{0-7}.tianditu.gov.cn（代理模式下统一走 /tianditu-tile） */
export const getTiandituTileHost = (subdomain = 0) => {
  const base = getTiandituTileBase()
  if (base.startsWith('/') || shouldUseTiandituProxy()) {
    return base.startsWith('/') ? base : '/tianditu-tile'
  }
  const n = ((Math.floor(subdomain) % 8) + 8) % 8
  if (/^https:\/\/t[0-7]\.tianditu\.gov\.cn/i.test(base)) {
    return base.replace(/^(https:\/\/t)[0-7]/i, `$1${n}`)
  }
  return `https://t${n}.tianditu.gov.cn`
}

export const setTiandituMapKey = (key: string) => {
  globalKey = stripQuotes(key)
}

export const getTiandituMapKey = (tk?: string) => stripQuotes(tk || globalKey)

const isMapSdkReady = () =>
  typeof window.T?.Map === 'function' && typeof window.T?.LngLat === 'function'

export const isTiandituLayerKind = (value: string): value is TiandituLayerKind =>
  (TIANDITU_LAYER_KINDS as readonly string[]).includes(value)

export const parseTiandituLayerCode = (
  code: string
): { kind: TiandituLayerKind; projection: TiandituProjection } | null => {
  const match = /^([a-z]+)_([wc])$/i.exec(code.trim())
  if (!match || !isTiandituLayerKind(match[1].toLowerCase())) {
    return null
  }
  return {
    kind: match[1].toLowerCase() as TiandituLayerKind,
    projection: match[2].toLowerCase() as TiandituProjection
  }
}

export const toTiandituLayerCode = (
  kind: TiandituLayerKind,
  projection: TiandituProjection = 'w'
): TiandituLayerCode => `${kind}_${projection}`

/**
 * 解析最终要加载的图层服务代码列表
 * - layers 优先（可传 img / img_w / cia_w）
 * - 否则按 mapType + projection
 */
export const resolveTiandituLayerCodes = (options?: {
  mapType?: TiandituMapType
  layers?: Array<TiandituLayerKind | TiandituLayerCode | string>
  projection?: TiandituProjection
}): TiandituLayerCode[] => {
  const projection: TiandituProjection = options?.projection === 'c' ? 'c' : 'w'
  const mapType: TiandituMapType = options?.mapType || 'vec'

  if (options?.layers?.length) {
    const codes: TiandituLayerCode[] = []
    for (const item of options.layers) {
      const raw = String(item).trim()
      const parsed = parseTiandituLayerCode(raw)
      if (parsed) {
        codes.push(toTiandituLayerCode(parsed.kind, parsed.projection))
        continue
      }
      if (isTiandituLayerKind(raw.toLowerCase())) {
        codes.push(toTiandituLayerCode(raw.toLowerCase() as TiandituLayerKind, projection))
      }
    }
    if (codes.length) {
      return codes
    }
  }

  const kinds = TIANDITU_MAP_TYPE_LAYERS[mapType] || TIANDITU_MAP_TYPE_LAYERS.vec
  return kinds.map((kind) => toTiandituLayerCode(kind, projection))
}

/**
 * 2) 地图服务 WMTS URL（https）
 * https://t0.tianditu.gov.cn/{layerCode}/wmts?...&LAYER={kind}&TILEMATRIXSET={proj}&tk=
 */
export const buildWmtsUrl = (
  layer: TiandituLayerKind | TiandituLayerCode | string,
  tk?: string,
  subdomain = 0
) => {
  const key = getTiandituMapKey(tk)
  const parsed =
    parseTiandituLayerCode(String(layer)) ||
    (isTiandituLayerKind(String(layer).toLowerCase())
      ? { kind: String(layer).toLowerCase() as TiandituLayerKind, projection: 'w' as const }
      : null)
  if (!parsed) {
    throw new Error(`不支持的天地图图层：${layer}`)
  }
  const layerCode = toTiandituLayerCode(parsed.kind, parsed.projection)
  const host = getTiandituTileHost(subdomain)
  return (
    `${host}/${layerCode}/wmts?` +
    `SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=${parsed.kind}&STYLE=default` +
    `&TILEMATRIXSET=${parsed.projection}&FORMAT=tiles` +
    `&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${key}`
  )
}

/** 兼容旧名：影像底图 img_w */
export const buildImgWmsUrl = (tk?: string) => buildWmtsUrl('img_w', tk)

/**
 * 拦截 img.src：
 * - 开发：https://t*.tianditu.gov.cn → /tianditu-tile（去 Referer，避免 301007 域名不匹配）
 * - 生产：http → https
 */
export const installTiandituHttpsPatch = () => {
  if (typeof window === 'undefined') {
    return
  }
  if (window.__TIANDITU_HTTPS_PATCH__ === TIANDITU_URL_PATCH_VERSION) {
    return
  }

  // 保留原生描述符，避免重复 wrap 丢失原始 setter
  const descriptor =
    window.__TIANDITU_IMG_SRC_DESC__ ||
    Object.getOwnPropertyDescriptor(HTMLImageElement.prototype, 'src')
  if (descriptor?.configurable && descriptor.set && descriptor.get) {
    window.__TIANDITU_IMG_SRC_DESC__ = descriptor
    Object.defineProperty(HTMLImageElement.prototype, 'src', {
      configurable: true,
      enumerable: descriptor.enumerable,
      get() {
        return descriptor.get!.call(this)
      },
      set(value: string) {
        descriptor.set!.call(this, rewriteTiandituUrl(value))
      }
    })
  }

  const rawSetAttribute = window.__TIANDITU_SET_ATTRIBUTE__ || Element.prototype.setAttribute
  window.__TIANDITU_SET_ATTRIBUTE__ = rawSetAttribute
  Element.prototype.setAttribute = function (name: string, value: string) {
    if (this instanceof HTMLImageElement && String(name).toLowerCase() === 'src') {
      return rawSetAttribute.call(this, name, rewriteTiandituUrl(value))
    }
    return rawSetAttribute.call(this, name, value)
  }

  window.__TIANDITU_HTTPS_PATCH__ = TIANDITU_URL_PATCH_VERSION
}

/**
 * 创建官方 WMTS TileLayer 列表（https）
 */
export const createTiandituTileLayers = (
  codes: TiandituLayerCode[],
  tk?: string,
  options?: { minZoom?: number; maxZoom?: number }
) => {
  const T = window.T
  if (typeof T?.TileLayer !== 'function') {
    return []
  }
  const minZoom = options?.minZoom ?? 1
  const maxZoom = options?.maxZoom ?? 18
  return codes.map((code, index) => {
    const url = buildWmtsUrl(code, tk, index)
    return new T.TileLayer(url, { minZoom, maxZoom })
  })
}

/** 样式对应的 SDK 内置地图类型（有则优先，仍靠 HTTPS 补丁改写瓦片） */
export const getSdkMapTypeByStyle = (mapType: TiandituMapType) => {
  switch (mapType) {
    case 'img':
      return window.TMAP_SATELLITE_MAP
    case 'img_cia':
    case 'img_eia':
      return window.TMAP_HYBRID_MAP || window.TMAP_SATELLITE_MAP
    case 'vec':
    case 'vec_cva':
    case 'vec_eva':
      return window.TMAP_NORMAL_MAP
    case 'ter':
      return window.TMAP_TERRAIN_MAP
    case 'ter_cta':
      return window.TMAP_TERRAIN_HYBRID_MAP || window.TMAP_TERRAIN_MAP
    default:
      return window.TMAP_NORMAL_MAP
  }
}

/**
 * 1) JavaScript API：
 * https://api.tianditu.gov.cn/api?v=4.0&tk=您的密钥
 */
export const loadTiandituMapSdk = ({
  tk,
  timeout = 15000
}: LoadTiandituMapSdkOptions = {}): Promise<void> => {
  const key = getTiandituMapKey(tk)
  if (!key) {
    return Promise.reject(new Error('天地图 tk 未配置，请设置 VITE_TIANDITU_MAP_KEY 或传入 tk'))
  }

  installTiandituHttpsPatch()

  if (isMapSdkReady()) {
    return Promise.resolve()
  }
  if (loadPromise) {
    return loadPromise
  }

  loadPromise = new Promise((resolve, reject) => {
    const timeoutId = setTimeout(() => {
      loadPromise = null
      reject(new Error('天地图 SDK 加载超时'))
    }, timeout)

    const finish = () => {
      clearTimeout(timeoutId)
      resolve()
    }

    const fail = (message: string) => {
      clearTimeout(timeoutId)
      loadPromise = null
      reject(new Error(message))
    }

    const waitForReady = (remain = 100) => {
      if (isMapSdkReady()) {
        finish()
        return
      }
      if (remain <= 0) {
        fail('天地图 SDK 初始化失败')
        return
      }
      window.setTimeout(() => waitForReady(remain - 1), 50)
    }

    if (document.querySelector('script[data-tianditu-sdk="1"]') || window.T?.Map) {
      waitForReady()
      return
    }

    const script = document.createElement('script')
    script.type = 'text/javascript'
    script.dataset.tiandituSdk = '1'
    script.src = `${getTiandituApiBase()}/api?v=4.0&tk=${encodeURIComponent(key)}`
    script.onload = () => waitForReady()
    script.onerror = () => fail(`天地图 SDK 加载失败：${script.src}`)
    document.head.appendChild(script)
  })

  return loadPromise
}

/** JSONP（应用服务跨域） */
const jsonp = <T = any>(url: string, timeout = 8000): Promise<T> =>
  new Promise((resolve, reject) => {
    const callbackName = `__tianditu_cb_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`
    const script = document.createElement('script')
    const timer = window.setTimeout(() => {
      cleanup()
      reject(new Error('天地图应用服务超时'))
    }, timeout)

    const cleanup = () => {
      window.clearTimeout(timer)
      delete window[callbackName]
      script.remove()
    }

    window[callbackName] = (data: T) => {
      cleanup()
      resolve(data)
    }

    const joiner = url.includes('?') ? '&' : '?'
    script.src = forceHttps(`${url}${joiner}callback=${callbackName}`)
    script.onerror = () => {
      cleanup()
      reject(new Error('天地图应用服务请求失败'))
    }
    document.head.appendChild(script)
  })

/**
 * 3) 应用服务：地名关键字检索
 * https://api.tianditu.gov.cn/geocoder?ds={"keyWord":"..."}&tk=
 */
export const searchTiandituByKeyword = async (
  keyWord: string,
  tk?: string
): Promise<TiandituGeocodeResult[]> => {
  const key = getTiandituMapKey(tk)
  if (!key || !keyWord?.trim()) {
    return []
  }
  const ds = encodeURIComponent(JSON.stringify({ keyWord: keyWord.trim() }))
  const url = `${getTiandituApiBase()}/geocoder?ds=${ds}&tk=${encodeURIComponent(key)}`
  try {
    const data: any = await jsonp(url)
    if (String(data?.status) !== '0') {
      return []
    }
    const location = data?.location
    if (!location) {
      return []
    }
    const lng = Number(location.lon ?? location.lng)
    const lat = Number(location.lat)
    if (!Number.isFinite(lng) || !Number.isFinite(lat)) {
      return []
    }
    return [
      {
        address: location.keyWord || location.address || keyWord.trim(),
        lng,
        lat
      }
    ]
  } catch {
    return []
  }
}

/**
 * 3) 应用服务：逆地理编码
 * https://api.tianditu.gov.cn/geocoder?postStr={"lon":..,"lat":..,"ver":1}&type=geocode&tk=
 */
export const reverseGeocodeTianditu = async (
  lng: number,
  lat: number,
  tk?: string
): Promise<string> => {
  const key = getTiandituMapKey(tk)
  if (!key || !Number.isFinite(lng) || !Number.isFinite(lat)) {
    return ''
  }
  const postStr = encodeURIComponent(JSON.stringify({ lon: lng, lat, ver: 1 }))
  const url = `${getTiandituApiBase()}/geocoder?postStr=${postStr}&type=geocode&tk=${encodeURIComponent(key)}`
  try {
    const data: any = await jsonp(url)
    if (String(data?.status) !== '0') {
      return ''
    }
    const result = data?.result
    return result?.formatted_address || result?.addressComponent?.address || result?.address || ''
  } catch {
    return ''
  }
}
