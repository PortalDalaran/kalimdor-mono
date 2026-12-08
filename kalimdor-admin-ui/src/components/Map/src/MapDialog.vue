<!-- 地图选点弹窗：基于 TiandituMap 组件，确认后返回经纬度与地址 -->
<template>
  <Dialog
    v-model="dialogVisible"
    :title="title"
    :width="width"
    @opened="mapVisible = true"
    @closed="handleClosed"
  >
    <TiandituMap
      v-if="mapVisible"
      ref="mapRef"
      v-model:lng="lng"
      v-model:lat="lat"
      :tk="tk"
      :height="height"
      :zoom="zoom"
      :map-type="mapType"
      :layers="layers"
      :projection="projection"
      @change="handleChange"
      @ready="handleMapReady"
    />
    <div v-else class="map-dialog__loading" :style="{ height: cssHeight }">地图加载中...</div>
    <div class="map-dialog__summary">
      <span>经度：{{ lng ?? '-' }}</span>
      <span>纬度：{{ lat ?? '-' }}</span>
      <span class="map-dialog__address">地址：{{ address || '-' }}</span>
    </div>
    <template #footer>
      <el-button type="primary" :disabled="!hasPoint" @click="handleConfirm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import TiandituMap from './TiandituMap.vue'
import { toPoint, type MapPoint } from './helper'
import type {
  TiandituLayerCode,
  TiandituLayerKind,
  TiandituMapType,
  TiandituProjection
} from './utils'

defineOptions({ name: 'MapDialog' })

const props = withDefaults(
  defineProps<{
    /** 访问密钥（tk），不传则使用全局配置（VITE_TIANDITU_MAP_KEY） */
    tk?: string
    title?: string
    width?: string | number
    height?: number | string
    zoom?: number
    /** 默认矢量底图 */
    mapType?: TiandituMapType
    layers?: Array<TiandituLayerKind | TiandituLayerCode | string>
    projection?: TiandituProjection
  }>(),
  {
    tk: '',
    title: '地图选点',
    width: '760px',
    height: 420,
    zoom: 16,
    mapType: 'vec',
    layers: undefined,
    projection: 'w'
  }
)

const emit = defineEmits<{
  (e: 'confirm', point: MapPoint): void
}>()

const dialogVisible = ref(false)
const mapVisible = ref(false)
const mapRef = ref<InstanceType<typeof TiandituMap>>()
const lng = ref<number>()
const lat = ref<number>()
const address = ref('')
// 无初始坐标时，用于自动检索定位的关键字
let initialKeyword = ''

const hasPoint = computed(() => lng.value !== undefined && lat.value !== undefined)
const cssHeight = computed(() =>
  typeof props.height === 'number' ? `${props.height}px` : props.height
)

/** 打开弹窗；未传经纬度时可用 keyword（如详细地址）自动检索定位 */
const open = (initLng?: number | string, initLat?: number | string, keyword?: string) => {
  const point = toPoint(initLng, initLat)
  lng.value = point?.lng
  lat.value = point?.lat
  address.value = ''
  initialKeyword = keyword || ''
  dialogVisible.value = true
}

defineExpose({ open })

const handleMapReady = () => {
  if (!hasPoint.value && initialKeyword) {
    mapRef.value?.search(initialKeyword, true)
  }
}

const handleChange = (point: MapPoint) => {
  lng.value = point.lng
  lat.value = point.lat
  address.value = point.address || ''
}

const handleClosed = () => {
  mapVisible.value = false
}

const handleConfirm = () => {
  if (hasPoint.value) {
    emit('confirm', { lng: lng.value!, lat: lat.value!, address: address.value })
  }
  dialogVisible.value = false
}
</script>

<style lang="scss" scoped>
.map-dialog__loading {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--el-text-color-secondary);
  background-color: var(--el-fill-color-light);
  border-radius: 8px;
}

.map-dialog__summary {
  display: flex;
  gap: 16px;
  margin-top: 12px;
  font-size: 14px;
  color: var(--el-text-color-regular);
}

.map-dialog__address {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
