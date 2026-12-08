/** 地图选点坐标 */
export interface MapPoint {
  lng: number
  lat: number
  address?: string
}

/** 地址检索下拉项 */
export interface MapSearchOption {
  label: string
  value: string
}

/** 省市区 + 详细地址逐级定位的命中级别 */
export type AddressLocateMatchLevel = 'exact' | 'simplified' | 'local' | 'region'

/** 逐级地址定位结果 */
export interface AddressLocateResult {
  options: MapSearchOption[]
  matchLevel: AddressLocateMatchLevel
}

/**
 * 去掉门牌、楼栋、室号等噪声，便于天地图检索命中路名/小区
 */
export const simplifyAddressDetail = (detail: string): string => {
  let text = (detail || '').trim()
  if (!text) {
    return ''
  }
  text = text.replace(/[0-9０-９一二三四五六七八九十百千]+(?:号楼|栋|幢|单元|层|楼|室|号).*$/u, '')
  text = text.replace(/[A-Za-z]?[0-9０-９]+(?:号|室|层|楼|F)?.*$/u, '')
  text = text.replace(/[-—_#].*$/u, '')
  return text.trim()
}

export const toCoordinate = (value?: number | string | null): number | undefined => {
  if (value === undefined || value === null || value === '') {
    return undefined
  }
  const num = Number(value)
  return Number.isFinite(num) ? num : undefined
}

export const toPoint = (
  lng?: number | string | null,
  lat?: number | string | null
): MapPoint | undefined => {
  const lngNum = toCoordinate(lng)
  const latNum = toCoordinate(lat)
  if (lngNum === undefined || latNum === undefined) {
    return undefined
  }
  return { lng: lngNum, lat: latNum }
}

/** 解析 POI lonlat："经度,纬度" 或 "经度 纬度" */
export const parseLonlat = (value?: string): MapPoint | undefined => {
  if (!value) {
    return undefined
  }
  const parts = value.trim().split(/[,\s]+/)
  return toPoint(parts[0], parts[1])
}

export const parsePointString = (value?: string): MapPoint | undefined => {
  const [lng, lat] = (value || '').split(',')
  return toPoint(lng, lat)
}

export const formatPointString = (point: MapPoint) => `${point.lng},${point.lat}`

export const isSamePoint = (a?: MapPoint, b?: MapPoint) => {
  if (!a || !b) {
    return false
  }
  return Math.abs(a.lng - b.lng) < 1e-6 && Math.abs(a.lat - b.lat) < 1e-6
}

/** 浏览器定位被拒绝后不再反复弹权 */
let geolocationDenied = false

const LOCATION_TIMEOUT_MS = 5000

/**
 * 通过浏览器 Geolocation 获取当前位置（需 HTTPS/localhost 且用户授权）
 */
export const getBrowserLocation = (
  timeoutMs = LOCATION_TIMEOUT_MS
): Promise<MapPoint | undefined> => {
  return new Promise((resolve) => {
    if (geolocationDenied || !navigator.geolocation) {
      resolve(undefined)
      return
    }
    const timer = window.setTimeout(() => resolve(undefined), timeoutMs)
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        window.clearTimeout(timer)
        resolve({ lng: pos.coords.longitude, lat: pos.coords.latitude })
      },
      (error) => {
        window.clearTimeout(timer)
        if (error?.code === 1) {
          // 1 = PERMISSION_DENIED，拒绝后不再反复申请
          geolocationDenied = true
        }
        resolve(undefined)
      },
      { enableHighAccuracy: true, timeout: timeoutMs, maximumAge: 60_000 }
    )
  })
}

/**
 * 通过天地图 SDK T.Geolocation 获取当前位置（PC 多为 IP 定位，精度低于浏览器 GPS）
 */
export const getTiandituSdkLocation = (
  timeoutMs = LOCATION_TIMEOUT_MS
): Promise<MapPoint | undefined> => {
  return new Promise((resolve) => {
    const T = window.T
    if (typeof T?.Geolocation !== 'function') {
      resolve(undefined)
      return
    }
    const timer = window.setTimeout(() => resolve(undefined), timeoutMs)
    try {
      const geolocation = new T.Geolocation()
      geolocation.getCurrentPosition(function (this: { getStatus?: () => number }, e: any) {
        window.clearTimeout(timer)
        const status = this?.getStatus?.()
        const lnglat = e?.lnglat
        if ((status === 0 || status === 1) && lnglat) {
          const lng = Number(lnglat.lng)
          const lat = Number(lnglat.lat)
          if (Number.isFinite(lng) && Number.isFinite(lat)) {
            resolve({ lng, lat })
            return
          }
        }
        resolve(undefined)
      })
    } catch {
      window.clearTimeout(timer)
      resolve(undefined)
    }
  })
}

/**
 * 获取当前位置：优先浏览器定位，失败再尝试天地图 SDK
 */
export const getCurrentLocation = async (): Promise<MapPoint | undefined> => {
  return (await getBrowserLocation()) ?? (await getTiandituSdkLocation())
}

/** 是否已拒绝浏览器定位权限 */
export const isGeolocationDenied = () => geolocationDenied
