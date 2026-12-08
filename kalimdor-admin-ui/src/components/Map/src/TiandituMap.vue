<!--
  天地图组件
  - 地址一律 https
  - 图层类型对齐 MapService：https://lbs.tianditu.gov.cn/server/MapService.html
  - 默认矢量底图 vec_w
-->
<template>
  <div
    class="tianditu-map"
    :class="{ 'is-expanded': expanded }"
    :style="expanded ? undefined : { height: cssHeight }"
  >
    <div v-if="searchable" class="tianditu-map__search">
      <el-select
        v-model="searchValue"
        class="w-1/1"
        clearable
        filterable
        remote
        reserve-keyword
        :disabled="readonly || !!errorMessage"
        :loading="searching"
        :placeholder="searchPlaceholder"
        :remote-method="handleSearch"
        @change="handleSearchSelect"
      >
        <el-option
          v-for="item in searchOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </div>
    <div
      class="tianditu-map__body"
      :style="expanded ? { height: '100%' } : { height: mapBodyHeight }"
    >
      <div :id="containerId" class="tianditu-map__container"></div>
      <!-- 地图功能区：回填地址 / 放大（缩放控件右侧） -->
      <div v-if="!errorMessage" class="tianditu-map__toolbar">
        <button
          v-if="showFillAddressButton && !readonly"
          type="button"
          class="tianditu-map__toolbar-btn"
          :disabled="fillingAddress"
          title="根据当前选点坐标反查并回填详细地址"
          @click="handleFillAddress"
        >
          <Icon icon="ep:document-copy" />
          <span>{{ fillingAddress ? '解析中…' : '回填地址' }}</span>
        </button>
        <button
          v-if="showExpandButton"
          type="button"
          class="tianditu-map__toolbar-btn"
          :title="expanded ? '退出放大' : '放大地图'"
          @click="toggleExpand"
        >
          <Icon :icon="expanded ? 'ep:close' : 'ep:full-screen'" />
          <span>{{ expanded ? '收起' : '放大' }}</span>
        </button>
      </div>
      <div v-if="!readonly && !errorMessage" class="tianditu-map__layer-switcher">
        <button
          v-for="item in mapTypeOptions"
          :key="item.value"
          class="tianditu-map__layer-btn"
          :class="{ 'is-active': currentMapType === item.value }"
          :title="item.label"
          @click="switchMapType(item.value)"
        >
          {{ item.label }}
        </button>
      </div>
      <button
        v-if="showLocateButton && !errorMessage"
        type="button"
        class="tianditu-map__locate-btn"
        :class="{ 'is-loading': locatingCurrent }"
        title="回到当前位置"
        @click="handleLocateCurrent"
      >
        <Icon icon="ep:aim" />
      </button>
      <div v-if="loading" class="tianditu-map__mask">地图加载中...</div>
      <div v-if="errorMessage" class="tianditu-map__mask tianditu-map__mask--error">
        {{ errorMessage }}
      </div>
    </div>
  </div>
  <Teleport to="body">
    <div v-if="expanded" class="tianditu-map__backdrop" @click="toggleExpand"></div>
  </Teleport>
</template>

<script lang="ts" setup>
import {
  createTiandituTileLayers,
  getSdkMapTypeByStyle,
  getTiandituMapKey,
  loadTiandituMapSdk,
  resolveTiandituLayerCodes,
  reverseGeocodeTianditu,
  searchTiandituByKeyword,
  type TiandituLayerCode,
  type TiandituLayerKind,
  type TiandituMapType,
  type TiandituProjection
} from './utils'
import {
  formatPointString,
  getBrowserLocation,
  getCurrentLocation,
  getTiandituSdkLocation,
  isGeolocationDenied,
  isSamePoint,
  parseLonlat,
  parsePointString,
  simplifyAddressDetail,
  toPoint,
  type AddressLocateResult,
  type MapPoint,
  type MapSearchOption
} from './helper'

/** 当前位置蓝点（与选点 Marker 区分） */
const CURRENT_LOCATION_ICON =
  'data:image/svg+xml,' +
  encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10" fill="#ffffff"/><circle cx="12" cy="12" r="8" fill="#409EFF" fill-opacity=".28"/><circle cx="12" cy="12" r="5" fill="#409EFF"/></svg>'
  )

defineOptions({ name: 'TiandituMap' })

const props = withDefaults(
  defineProps<{
    tk?: string
    lng?: number | string
    lat?: number | string
    zoom?: number
    height?: number | string
    readonly?: boolean
    searchable?: boolean
    searchPlaceholder?: string
    scrollWheelZoom?: boolean
    defaultCenter?: [number, number]
    /** 无选点坐标时，初始化中心点自动落到当前位置 */
    autoLocateCurrent?: boolean
    /** 是否显示「回到当前位置」按钮 */
    showLocateButton?: boolean
    /** 是否显示「根据坐标回填详细地址」 */
    showFillAddressButton?: boolean
    /** 是否显示放大地图 */
    showExpandButton?: boolean
    /**
     * 地图样式组合，默认矢量底图
     * vec | vec_cva | vec_eva | img | img_cia | img_eia | ter | ter_cta
     */
    mapType?: TiandituMapType
    /**
     * 直接指定 MapService 图层（优先于 mapType）
     * 支持 img / img_w / cia_w 等
     */
    layers?: Array<TiandituLayerKind | TiandituLayerCode | string>
    /** 投影：w 球面墨卡托（默认）| c 经纬度；仅在 layers 传业务标识时生效 */
    projection?: TiandituProjection
  }>(),
  {
    tk: '',
    lng: undefined,
    lat: undefined,
    zoom: 16,
    height: 400,
    readonly: false,
    searchable: true,
    searchPlaceholder: '可输入地址关键字检索',
    scrollWheelZoom: true,
    defaultCenter: () => [116.40969, 39.89945],
    autoLocateCurrent: true,
    showLocateButton: true,
    showFillAddressButton: true,
    showExpandButton: true,
    mapType: 'vec_cva',
    layers: undefined,
    projection: 'w'
  }
)

const emit = defineEmits<{
  (e: 'update:lng', value?: number): void
  (e: 'update:lat', value?: number): void
  (e: 'change', point: MapPoint): void
  (e: 'ready', map: any): void
  (e: 'error', error: Error): void
  /** 根据坐标反查得到的详细地址（供表单强制回填） */
  (e: 'fill-address', address: string): void
}>()

const message = useMessage()

const containerId = `mapDiv_${Math.random().toString(36).slice(2, 10)}`
const loading = ref(true)
const errorMessage = ref('')
const searching = ref(false)
const searchValue = ref('')
const searchOptions = ref<MapSearchOption[]>([])
const currentPoint = ref<MapPoint>()
const locatingCurrent = ref(false)
const currentLocation = ref<MapPoint>()
const expanded = ref(false)
const fillingAddress = ref(false)

/** 根据当前选点逆地理编码，回填详细地址 */
const handleFillAddress = async () => {
  const point = currentPoint.value ?? toPoint(props.lng, props.lat)
  if (!point) {
    message.warning('请先在地图上选点')
    return
  }
  if (fillingAddress.value) {
    return
  }
  fillingAddress.value = true
  try {
    const address = await resolveAddress(point)
    if (!address) {
      message.warning('未能解析该坐标对应的地址')
      return
    }
    emit('fill-address', address)
    emit('change', { ...point, address })
    message.success('已根据坐标回填详细地址')
  } finally {
    fillingAddress.value = false
  }
}

/** 放大 / 收起地图，并触发尺寸重算 */
const toggleExpand = () => {
  expanded.value = !expanded.value
  document.body.style.overflow = expanded.value ? 'hidden' : ''
  nextTick(() => {
    map?.checkResize?.()
    window.setTimeout(() => map?.checkResize?.(), 200)
  })
}

/** 地图类型切换选项 */
const mapTypeOptions: { label: string; value: TiandituMapType }[] = [
  { label: '矢量', value: 'vec_cva' },
  { label: '影像', value: 'img_cia' },
  { label: '地形', value: 'ter_cta' }
]
const currentMapType = ref<TiandituMapType>(props.mapType)

const switchMapType = (mapType: TiandituMapType) => {
  if (currentMapType.value === mapType) return
  currentMapType.value = mapType
  if (map) {
    applyMapLayers(getTiandituMapKey(props.tk), { mapType })
  }
}

let map: any = null
let marker: any = null
let locationMarker: any = null
let geocoder: any = null
let localSearch: any = null
let resizeObserver: ResizeObserver | null = null
let pointToken = 0
let searchResolve: ((options: MapSearchOption[]) => void) | null = null
let searchAutoLocate = false
let customLayers: any[] = []

const cssHeight = computed(() =>
  typeof props.height === 'number' ? `${props.height}px` : props.height
)

const mapBodyHeight = computed(() => {
  if (typeof props.height === 'number') {
    return `${Math.max(props.height - (props.searchable ? 40 : 0), 200)}px`
  }
  return props.height
})

const getLayerCodes = (override?: {
  mapType?: TiandituMapType
  layers?: Array<TiandituLayerKind | TiandituLayerCode | string>
  projection?: TiandituProjection
}) =>
  resolveTiandituLayerCodes({
    mapType: override?.mapType ?? currentMapType.value,
    layers: override?.layers ?? props.layers,
    projection: override?.projection ?? props.projection
  })

/** 移除自定义 WMTS 图层 */
const clearCustomLayers = () => {
  if (!map) {
    customLayers = []
    return
  }
  for (const layer of customLayers) {
    try {
      map.removeLayer?.(layer)
    } catch {
      // ignore
    }
  }
  customLayers = []
}

/**
 * 加载 MapService 图层（https WMTS）
 * 1. 优先自定义 TileLayer（地址可控，默认 img_w）
 * 2. 无 TileLayer 时回退 SDK setMapType（依赖 HTTPS 补丁）
 */
const applyMapLayers = (
  tk: string,
  override?: {
    mapType?: TiandituMapType
    layers?: Array<TiandituLayerKind | TiandituLayerCode | string>
    projection?: TiandituProjection
  }
) => {
  if (!map) {
    return
  }
  clearCustomLayers()

  const mapType = override?.mapType ?? currentMapType.value
  const layers = override?.layers ?? props.layers
  const codes = getLayerCodes(override)
  const tileLayers = createTiandituTileLayers(codes, tk)
  if (tileLayers.length) {
    try {
      const baseLayers = map.getLayers?.() || []
      for (const layer of [...baseLayers]) {
        map.removeLayer?.(layer)
      }
    } catch {
      // ignore
    }
    for (const layer of tileLayers) {
      map.addLayer(layer)
    }
    customLayers = tileLayers
    return
  }

  if (!layers?.length) {
    const sdkType = getSdkMapTypeByStyle(mapType)
    if (sdkType && typeof map.setMapType === 'function') {
      map.setMapType(sdkType)
    }
  }
}

/** 在地图上绘制当前位置蓝点（不回填选点坐标） */
const showLocationMarker = (point: MapPoint) => {
  if (!map) {
    return
  }
  const T = window.T
  const mapPoint = new T.LngLat(point.lng, point.lat)
  if (locationMarker) {
    map.removeOverLay(locationMarker)
  }
  const icon =
    typeof T.Icon === 'function'
      ? new T.Icon({
          iconUrl: CURRENT_LOCATION_ICON,
          iconSize: new T.Point(24, 24),
          iconAnchor: new T.Point(12, 12)
        })
      : undefined
  locationMarker = icon ? new T.Marker(mapPoint, { icon }) : new T.Marker(mapPoint)
  map.addOverLay(locationMarker)
}

/** 将地图中心移到当前位置 */
const panToCurrentLocation = (point: MapPoint) => {
  if (!map) {
    return
  }
  map.centerAndZoom(new window.T.LngLat(point.lng, point.lat), props.zoom)
  showLocationMarker(point)
}

/** 预取当前位置，供蓝点与「回到当前位置」使用 */
const prefetchCurrentLocation = async () => {
  const point = await getCurrentLocation()
  if (point && map) {
    currentLocation.value = point
    showLocationMarker(point)
  }
}

/** 初始化地图：无选点时优先落到当前位置，不回填基地经纬度 */
const initMap = async () => {
  loading.value = true
  errorMessage.value = ''

  const selectedPoint = toPoint(props.lng, props.lat)
  const shouldAutoLocate = !selectedPoint && props.autoLocateCurrent

  try {
    // SDK 与浏览器定位并行；天地图 IP 定位需等 SDK 就绪后再兜底
    const [, browserLocated] = await Promise.all([
      loadTiandituMapSdk({ tk: props.tk }),
      shouldAutoLocate ? getBrowserLocation() : Promise.resolve(undefined)
    ])
    if (browserLocated) {
      currentLocation.value = browserLocated
    } else if (shouldAutoLocate) {
      currentLocation.value = await getTiandituSdkLocation()
    }
  } catch (error) {
    errorMessage.value = (error as Error).message
    emit('error', error as Error)
    loading.value = false
    return
  }

  await nextTick()

  const el = document.getElementById(containerId)
  if (!el) {
    errorMessage.value = '地图容器未就绪'
    loading.value = false
    return
  }
  if (el.clientWidth === 0 || el.clientHeight === 0) {
    el.style.width = '100%'
    el.style.height = mapBodyHeight.value
  }

  try {
    const T = window.T
    const tk = getTiandituMapKey(props.tk)
    const center = selectedPoint ??
      currentLocation.value ?? {
        lng: props.defaultCenter[0],
        lat: props.defaultCenter[1]
      }
    const codes = getLayerCodes()
    const tileLayers = createTiandituTileLayers(codes, tk)
    const mapOptions: Record<string, any> = {}
    // 经纬度投影图层需声明 EPSG:4326
    if (props.projection === 'c' || codes.some((code) => code.endsWith('_c'))) {
      mapOptions.projection = 'EPSG:4326'
    }
    // 官方单图层写法：创建时直接传入 https WMTS layers
    if (tileLayers.length) {
      mapOptions.layers = tileLayers
      customLayers = tileLayers
    }

    map = new T.Map(containerId, mapOptions)
    map.centerAndZoom(new T.LngLat(center.lng, center.lat), props.zoom)
    if (props.scrollWheelZoom) {
      map.enableScrollWheelZoom()
    }
    // 未成功注入自定义图层时再应用
    if (!tileLayers.length) {
      applyMapLayers(tk)
    }

    map.disableDoubleClickZoom?.()
    if (T.Control?.Zoom) {
      map.addControl(new T.Control.Zoom())
    }
    if (T.Control?.Scale) {
      map.addControl(new T.Control.Scale())
    }

    if (typeof T.Geocoder === 'function') {
      geocoder = new T.Geocoder()
    }
    if (typeof T.LocalSearch === 'function') {
      localSearch = new T.LocalSearch(map, {
        pageCapacity: 10,
        onSearchComplete: handleSearchComplete
      })
    }

    map.addEventListener('click', handleMapClick)
    observeResize(el)

    requestAnimationFrame(() => {
      map?.checkResize?.()
      window.setTimeout(() => map?.checkResize?.(), 200)
    })

    loading.value = false

    if (currentLocation.value) {
      showLocationMarker(currentLocation.value)
    } else {
      prefetchCurrentLocation()
    }

    if (selectedPoint) {
      await applyPoint(selectedPoint, true)
    }
    emit('ready', map)
  } catch (error) {
    console.error('[TiandituMap] 初始化失败', error)
    errorMessage.value = (error as Error).message || '地图初始化失败'
    emit('error', error as Error)
    loading.value = false
  }
}

const observeResize = (el: HTMLElement) => {
  if (typeof ResizeObserver === 'undefined') {
    return
  }
  resizeObserver = new ResizeObserver(() => map?.checkResize?.())
  resizeObserver.observe(el)
}

const handleMapClick = (e: any) => {
  if (props.readonly) {
    return
  }
  const point = toPoint(e?.lnglat?.lng, e?.lnglat?.lat)
  if (point) {
    applyPoint(point)
  }
}

/** 将选点标记落到指定坐标；silent 时不回填表单，zoom 时同时缩放 */
const applyPoint = async (
  point: MapPoint,
  silentOrOptions: boolean | { silent?: boolean; zoom?: number } = false
) => {
  if (!map) {
    return
  }
  const options =
    typeof silentOrOptions === 'boolean' ? { silent: silentOrOptions } : silentOrOptions
  const silent = options.silent ?? false
  const T = window.T
  const mapPoint = new T.LngLat(point.lng, point.lat)

  if (marker) {
    map.removeOverLay(marker)
  }
  marker = new T.Marker(mapPoint)
  map.addOverLay(marker)
  if (options.zoom != null) {
    map.centerAndZoom(mapPoint, options.zoom)
  } else {
    map.panTo?.(mapPoint)
  }

  currentPoint.value = point
  if (!silent) {
    emit('update:lng', point.lng)
    emit('update:lat', point.lat)
  }

  const token = ++pointToken
  const address = await resolveAddress(point)
  if (token !== pointToken) {
    return
  }
  currentPoint.value = { ...point, address }
  if (!silent) {
    emit('change', { ...point, address })
  }
}

/** 获取并回到当前位置（不覆盖已选基地坐标） */
const handleLocateCurrent = async () => {
  if (locatingCurrent.value) {
    return
  }
  locatingCurrent.value = true
  try {
    const cached = currentLocation.value
    if (cached) {
      panToCurrentLocation(cached)
    }
    const point = await getCurrentLocation()
    if (!point) {
      if (!cached) {
        message.warning(
          isGeolocationDenied()
            ? '未获得定位权限，请在浏览器中允许位置访问'
            : '定位失败，请检查定位服务后重试'
        )
      }
      return
    }
    currentLocation.value = point
    panToCurrentLocation(point)
  } finally {
    locatingCurrent.value = false
  }
}

/**
 * 全国范围地名检索（不落点）
 */
const searchKeywordNationwide = async (keyword: string): Promise<MapSearchOption[]> => {
  const webResults = await searchTiandituByKeyword(keyword.trim(), props.tk)
  return webResults
    .filter((item) => item.lng != null && item.lat != null)
    .map((item) => ({
      label: item.address,
      value: formatPointString({ lng: item.lng!, lat: item.lat! })
    }))
}

/**
 * 仅走 SDK LocalSearch（依赖当前地图视野）
 */
const searchKeywordLocal = async (keyword: string): Promise<MapSearchOption[]> => {
  if (!localSearch || !keyword?.trim()) {
    return []
  }
  return await new Promise<MapSearchOption[]>((resolve) => {
    let settled = false
    const done = (list: MapSearchOption[]) => {
      if (settled) {
        return
      }
      settled = true
      searchResolve = null
      resolve(list)
    }
    searchResolve = (list) => done(list)
    try {
      localSearch.search(keyword.trim())
    } catch {
      done([])
      return
    }
    window.setTimeout(() => done(searchOptions.value), 4000)
  })
}

const applyFirstSearchOption = async (options: MapSearchOption[], zoom?: number) => {
  const first = options[0]
  if (!first) {
    return
  }
  const point = parsePointString(first.value)
  if (point) {
    await applyPoint(point, { zoom: zoom ?? props.zoom })
  }
}

/**
 * 全国范围地名检索并落点（不走地图视野内 LocalSearch，避免被当前中心误导）
 */
const locateByKeyword = async (keyword: string): Promise<MapSearchOption[]> => {
  if (!map || !keyword?.trim()) {
    return []
  }
  searching.value = true
  try {
    const options = await searchKeywordNationwide(keyword)
    searchOptions.value = options
    await applyFirstSearchOption(options)
    return options
  } finally {
    searching.value = false
  }
}

/**
 * 按「所在地 + 详细地址」逐级定位：完整地址 → 简化路名 → 视野内检索 → 行政区中心
 */
const locateByRegionAndDetail = async (
  region: string,
  detail?: string
): Promise<AddressLocateResult> => {
  const regionKey = region?.trim() || ''
  const detailKey = detail?.trim() || ''
  if (!map || !regionKey) {
    return { options: [], matchLevel: 'region' }
  }
  searching.value = true
  try {
    if (detailKey) {
      const exact = await searchKeywordNationwide(`${regionKey}${detailKey}`)
      if (exact.length) {
        searchOptions.value = exact
        await applyFirstSearchOption(exact)
        return { options: exact, matchLevel: 'exact' }
      }

      const simplified = simplifyAddressDetail(detailKey)
      if (simplified && simplified !== detailKey) {
        const soft = await searchKeywordNationwide(`${regionKey}${simplified}`)
        if (soft.length) {
          searchOptions.value = soft
          await applyFirstSearchOption(soft)
          return { options: soft, matchLevel: 'simplified' }
        }
      }

      // 先落到行政区，再在视野内搜详细地址（提高 POI / 路名命中）
      const regionOptions = await searchKeywordNationwide(regionKey)
      if (regionOptions[0]) {
        const regionPoint = parsePointString(regionOptions[0].value)
        if (regionPoint && window.T) {
          map.centerAndZoom(new window.T.LngLat(regionPoint.lng, regionPoint.lat), 14)
          await nextTick()
          const localQueries = [detailKey, simplified].filter(
            (item, index, arr): item is string => !!item && arr.indexOf(item) === index
          )
          for (const query of localQueries) {
            const localOptions = await searchKeywordLocal(query)
            if (localOptions.length) {
              searchOptions.value = localOptions
              await applyFirstSearchOption(localOptions)
              return { options: localOptions, matchLevel: 'local' }
            }
          }
          searchOptions.value = regionOptions
          await applyFirstSearchOption(regionOptions, 14)
          return { options: regionOptions, matchLevel: 'region' }
        }
      }
    }

    const options = await searchKeywordNationwide(regionKey)
    searchOptions.value = options
    await applyFirstSearchOption(options, detailKey ? 14 : props.zoom)
    return { options, matchLevel: 'region' }
  } finally {
    searching.value = false
  }
}

const clearPoint = () => {
  pointToken++
  if (marker && map) {
    map.removeOverLay(marker)
  }
  marker = null
  currentPoint.value = undefined
}

/** 逆地理：优先 JS API Geocoder，失败则走官方应用服务 geocoder */
const resolveAddress = async (point: MapPoint): Promise<string> => {
  if (geocoder) {
    const fromSdk = await new Promise<string>((resolve) => {
      try {
        geocoder.getLocation(new window.T.LngLat(point.lng, point.lat), (result: any) => {
          resolve(result?.getStatus?.() === 0 ? result.getAddress?.() || '' : '')
        })
      } catch {
        resolve('')
      }
    })
    if (fromSdk) {
      return fromSdk
    }
  }
  return reverseGeocodeTianditu(point.lng, point.lat, props.tk)
}

const parseSearchResult = (result: any): MapSearchOption[] => {
  const options: MapSearchOption[] = []
  const resultType = Number(result?.getResultType?.() ?? 0)

  if (resultType === 1) {
    for (const poi of result.getPois?.() || []) {
      const point = parseLonlat(poi?.lonlat)
      if (!point) {
        continue
      }
      const title = poi.name || ''
      options.push({
        label: poi.address ? `${title}（${poi.address}）` : title,
        value: formatPointString(point)
      })
    }
  } else if (resultType === 3) {
    const area = result.getArea?.()
    const point = parseLonlat(area?.lonlat)
    if (point) {
      options.push({
        label: area.name || '行政区划',
        value: formatPointString(point)
      })
    }
  }
  return options
}

const handleSearchComplete = (result: any) => {
  searching.value = false
  const options = parseSearchResult(result)
  searchOptions.value = options
  const first = options[0]
  if (searchAutoLocate && first) {
    searchValue.value = first.value
    applyPoint(parsePointString(first.value)!)
  }
  searchAutoLocate = false
  searchResolve?.(options)
  searchResolve = null
}

/** 地名搜索：优先 LocalSearch，失败则走官方 geocoder?ds={"keyWord":...} */
const runSearch = async (keyword: string, autoLocate = false): Promise<MapSearchOption[]> => {
  if (!map || !keyword?.trim()) {
    searchOptions.value = []
    return []
  }

  searching.value = true
  searchAutoLocate = false

  let options: MapSearchOption[] = []
  if (localSearch) {
    options = await new Promise<MapSearchOption[]>((resolve) => {
      let settled = false
      const done = (list: MapSearchOption[]) => {
        if (settled) {
          return
        }
        settled = true
        searchResolve = null
        resolve(list)
      }
      searchResolve = (list) => done(list)
      try {
        localSearch.search(keyword)
      } catch {
        done([])
        return
      }
      window.setTimeout(() => done(searchOptions.value), 4000)
    })
  }

  if (!options.length) {
    const webResults = await searchTiandituByKeyword(keyword, props.tk)
    options = webResults
      .filter((item) => item.lng != null && item.lat != null)
      .map((item) => ({
        label: item.address,
        value: formatPointString({ lng: item.lng!, lat: item.lat! })
      }))
    searchOptions.value = options
  }

  searching.value = false
  if (autoLocate && options[0]) {
    searchValue.value = options[0].value
    applyPoint(parsePointString(options[0].value)!)
  }
  return options
}

const handleSearch = (keyword: string) => runSearch(keyword)

const handleSearchSelect = (value: string) => {
  const point = parsePointString(value)
  if (point) {
    applyPoint(point)
  }
}

watch(
  () => [props.lng, props.lat],
  () => {
    if (!map) {
      return
    }
    const point = toPoint(props.lng, props.lat)
    if (!point) {
      clearPoint()
      if (props.autoLocateCurrent && currentLocation.value) {
        panToCurrentLocation(currentLocation.value)
      }
      return
    }
    if (!isSamePoint(point, currentPoint.value)) {
      applyPoint(point, true)
    }
  }
)

watch(
  () => [props.mapType, props.projection, props.layers?.join(',')],
  () => {
    currentMapType.value = props.mapType
    if (!map) {
      return
    }
    applyMapLayers(getTiandituMapKey(props.tk))
  }
)

onMounted(() => {
  requestAnimationFrame(() => initMap())
})

onBeforeUnmount(() => {
  document.body.style.overflow = ''
  resizeObserver?.disconnect()
  resizeObserver = null
  map?.removeEventListener?.('click', handleMapClick)
  clearCustomLayers()
  try {
    map?.clearOverLays?.()
  } catch {
    // ignore
  }
  map = null
  marker = null
  locationMarker = null
  geocoder = null
  localSearch = null
  searchResolve = null
})

defineExpose({
  locate: (lng?: number | string, lat?: number | string) => {
    const point = toPoint(lng, lat)
    return point ? applyPoint(point) : Promise.resolve()
  },
  search: runSearch,
  /** 全国范围按地址检索并落点 */
  locateByKeyword,
  /** 所在地 + 详细地址逐级定位（完整 → 简化 → 视野内 → 行政区） */
  locateByRegionAndDetail,
  /** 回到当前位置（仅移动视野，不改选点） */
  locateCurrent: handleLocateCurrent,
  clear: clearPoint,
  getMap: () => map,
  /** 运行时切换地图样式/图层（https WMTS） */
  setMapType: (
    mapType: TiandituMapType,
    options?: {
      layers?: Array<TiandituLayerKind | TiandituLayerCode | string>
      projection?: TiandituProjection
    }
  ) => {
    currentMapType.value = mapType
    return applyMapLayers(getTiandituMapKey(props.tk), {
      mapType,
      layers: options?.layers,
      projection: options?.projection
    })
  }
})
</script>

<style lang="scss" scoped>
.tianditu-map {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;

  &.is-expanded {
    position: fixed;
    inset: 24px;
    z-index: 3010;
    height: auto !important;
    padding: 12px;
    background: var(--el-bg-color);
    border-radius: 12px;
    box-shadow: 0 12px 40px rgb(0 0 0 / 25%);
  }
}

.tianditu-map__body {
  position: relative;
  width: 100%;
  overflow: hidden;
  background: var(--el-fill-color-blank);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
}

.tianditu-map__container {
  width: 100%;
  height: 100%;
}

/* 控件需高于天地图瓦片层；放在原生缩放右侧，避开比例尺 */
.tianditu-map__toolbar {
  position: absolute;
  top: 10px;
  left: 48px;
  z-index: 1200;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  max-width: calc(100% - 186px);
}

.tianditu-map__toolbar-btn {
  display: inline-flex;
  gap: 4px;
  align-items: center;
  height: 32px;
  padding: 0 10px;
  font-size: 12px;
  line-height: 1;
  color: var(--el-text-color-primary);
  cursor: pointer;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 6px;
  box-shadow: var(--el-box-shadow-light);

  &:hover:not(:disabled) {
    color: var(--el-color-primary);
    background: var(--el-fill-color-blank);
    border-color: var(--el-color-primary-light-5);
  }

  &:disabled {
    cursor: not-allowed;
    opacity: 0.65;
  }
}

.tianditu-map__layer-switcher {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 1200;
  display: flex;
  gap: 2px;
  padding: 3px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 6px;
  box-shadow: var(--el-box-shadow-light);
}

.tianditu-map__layer-btn {
  padding: 5px 10px;
  font-size: 12px;
  line-height: 1.2;
  color: var(--el-text-color-primary);
  cursor: pointer;
  background: transparent;
  border: none;
  border-radius: 4px;
  transition: all 0.2s;

  &:hover {
    background: var(--el-fill-color-light);
  }

  &.is-active {
    color: var(--el-color-white);
    background: var(--el-color-primary);
  }
}

.tianditu-map__locate-btn {
  position: absolute;
  right: 10px;
  bottom: 28px;
  z-index: 1200;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  padding: 0;
  color: var(--el-text-color-primary);
  cursor: pointer;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 6px;
  box-shadow: var(--el-box-shadow-light);
  transition: all 0.2s;

  &:hover {
    color: var(--el-color-primary);
    background: var(--el-fill-color-blank);
    border-color: var(--el-color-primary-light-5);
  }

  &.is-loading {
    color: var(--el-color-primary);
    pointer-events: none;
  }
}

.tianditu-map__mask {
  position: absolute;
  inset: 0;
  z-index: 1100;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: var(--el-text-color-secondary);
  pointer-events: none;
  background-color: color-mix(in srgb, var(--el-bg-color) 70%, transparent);
}

.tianditu-map__mask--error {
  color: var(--el-color-danger);
  pointer-events: auto;
  background-color: var(--el-fill-color-light);
}
</style>

<style lang="scss">
/* Teleport 到 body，需非 scoped */
.tianditu-map__backdrop {
  position: fixed;
  inset: 0;
  z-index: 3000;
  background: rgb(0 0 0 / 45%);
}
</style>
