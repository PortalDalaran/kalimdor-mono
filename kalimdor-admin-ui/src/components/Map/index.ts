import TiandituMap from './src/TiandituMap.vue'
import MapDialog from './src/MapDialog.vue'
import type { MapPoint, MapSearchOption } from './src/helper'

export { TiandituMap, MapDialog }
export {
  getBrowserLocation,
  getCurrentLocation,
  getTiandituSdkLocation,
  isGeolocationDenied
} from './src/helper'
export {
  buildImgWmsUrl,
  buildWmtsUrl,
  createTiandituTileLayers,
  forceHttps,
  getSdkMapTypeByStyle,
  getTiandituApiBase,
  getTiandituMapKey,
  getTiandituTileBase,
  getTiandituTileHost,
  installTiandituHttpsPatch,
  loadTiandituMapSdk,
  resolveTiandituLayerCodes,
  reverseGeocodeTianditu,
  rewriteTiandituUrl,
  searchTiandituByKeyword,
  setTiandituMapKey,
  shouldUseTiandituProxy,
  TIANDITU_LAYER_KINDS,
  TIANDITU_MAP_TYPE_LAYERS,
  toTiandituLayerCode
} from './src/utils'
export type {
  TiandituGeocodeResult,
  TiandituLayerCode,
  TiandituLayerKind,
  TiandituMapType,
  TiandituProjection
} from './src/utils'
export type { MapPoint, MapSearchOption }
