<template>
  <div ref="wrapperRef" v-loading="loading" class="area-region-tree">
    <el-cascader
      v-model="selectedValue"
      :options="treeOptions"
      :props="cascaderProps"
      :disabled="disabled"
      :clearable="clearable"
      :placeholder="placeholderText"
      :filter-method="filterMethod"
      :before-filter="beforeFilter"
      :popper-class="popperClass"
      :separator="AREA_CASCADER_SEPARATOR"
      filterable
      class="w-1/1"
      @change="handleChange"
      @visible-change="handleVisibleChange"
    >
      <template #empty>
        <div class="area-region-tree__empty">{{ emptyText }}</div>
      </template>
    </el-cascader>
  </div>
</template>

<script lang="ts" setup>
import { ElMessage } from 'element-plus'
import * as AreaStreetApi from '@/api/infra/area/street'
import {
  AREA_CASCADER_SEPARATOR,
  buildAreaDetailObject,
  buildAreaValueObject,
  buildDistrictChildHits,
  buildDistrictTree,
  buildSearchOptionTree,
  buildStreetChildHits,
  filterStreetChildren,
  findNodeByPath,
  findNodesByPath,
  getNextStreetDeep,
  getStreetRequestPlans,
  mapStreetChildren,
  mergeNodeChildren,
  normalizeAreaValue,
  searchAreaDistricts,
  shouldLoadStreetChildren,
  type AreaRegionLabelMode,
  type AreaRegionSearchHit,
  type AreaRegionTreeLevel,
  type AreaRegionTreeNode,
  type AreaRegionTreeValue,
  type AreaRegionValueObject
} from './helper'
import { useAreaDistrictStoreWithOut } from '@/store/modules/areaDistrict'

defineOptions({ name: 'AreaRegionTree' })

const props = withDefaults(
  defineProps<{
    modelValue?: AreaRegionTreeValue
    level?: AreaRegionTreeLevel
    disabled?: boolean
    clearable?: boolean
    placeholder?: string
    checkStrictly?: boolean
    emitObject?: boolean
    labelMode?: AreaRegionLabelMode
  }>(),
  {
    modelValue: () => [],
    level: 3,
    disabled: false,
    clearable: true,
    placeholder: '',
    checkStrictly: false,
    emitObject: false,
    labelMode: 'name'
  }
)

const emit = defineEmits<{
  (e: 'update:modelValue', value: AreaRegionTreeValue): void
  (e: 'change', value: AreaRegionTreeValue, detail?: AreaRegionValueObject): void
}>()

const areaDistrictStore = useAreaDistrictStoreWithOut()

const treeOptions = ref<AreaRegionTreeNode[]>([])
const loading = ref(false)
const streetRequestCache = new Map<string, Promise<AreaStreetApi.AreaStreetVO[]>>()
const wrapperRef = ref<HTMLElement>()
const selectedValue = ref<AreaRegionTreeValue>([])
// 还原选项树时级联会短暂清空已选值，这段时间不要把空值回写给表单
const restoringSelection = ref(false)
const searchLoading = ref(false)
const drilling = ref(false)
const searched = ref(false)
const popperClass = `area-region-tree-popper-${Math.random().toString(36).slice(2, 8)}`
let lastKeyword = ''
let baseOptions: AreaRegionTreeNode[] | null = null
const hitIndex = new Map<string, AreaRegionSearchHit>()
let currentHits: AreaRegionSearchHit[] = []
// 点击建议项时同步记下路径。面板关闭的同一轮渲染里级联可能先把值清掉。
let pendingValue: AreaRegionTreeValue | null = null

// 外部传入的值可能比当前层级更长，这里统一裁剪到当前组件层级。
const normalizeCurrentValue = (value?: AreaRegionTreeValue) => {
  return normalizeAreaValue(value).slice(0, props.level)
}

const isSameAreaValue = (left?: AreaRegionTreeValue, right?: AreaRegionTreeValue) => {
  return normalizeAreaValue(left).join('|') === normalizeAreaValue(right).join('|')
}

const emptyText = computed(() => {
  if (searchLoading.value || drilling.value) {
    return '搜索中…'
  }
  return lastKeyword ? '没有匹配的行政区划' : '暂无数据'
})

const placeholderText = computed(() => {
  if (props.placeholder) {
    return props.placeholder
  }
  if (props.level === 4) {
    return '请选择省市区街道'
  }
  if (props.level === 5) {
    return '请选择省市区街道社区'
  }
  return '请选择省市区'
})

const cascaderProps = computed(() => ({
  value: 'value',
  label: 'label',
  children: 'children',
  leaf: 'leaf',
  emitPath: true,
  checkStrictly: props.checkStrictly,
  lazy: props.level > 3,
  lazyLoad: (node, resolve) => {
    const currentNode = node?.data as AreaRegionTreeNode | undefined
    if (!currentNode) {
      resolve(treeOptions.value)
      return
    }

    loadStreetChildren(currentNode)
      .then((children) => resolve(children))
      .catch(() => resolve([]))
  }
}))

// 层级或显示模式变化后，重新构建省市区基础树。
watch(
  () => props.level,
  async () => {
    await initTreeOptions()
  },
  {
    immediate: true
  }
)

// 编辑态直接回填编码数组时，这里负责补齐懒加载节点，确保能正确回显。
watch(
  () => normalizeAreaValue(props.modelValue).join('|'),
  async () => {
    const normalized = normalizeCurrentValue(props.modelValue)
    if (!searched.value) {
      await ensureModelValueLoaded(normalized)
    }
    if (!isSameAreaValue(selectedValue.value, normalized)) {
      selectedValue.value = normalized
    }
  }
)

watch(selectedValue, (value) => {
  if (restoringSelection.value) {
    return
  }
  const normalized = normalizeCurrentValue(value)
  if (isSameAreaValue(normalized, props.modelValue)) {
    return
  }
  emit('update:modelValue', normalized)
})

/**
 * 只放行本次搜索注入的命中节点。
 * 省市区数据已经在本地，但默认过滤会把命中节点下面的所有区县都列出来。
 */
function filterMethod(node: { data?: AreaRegionTreeNode }) {
  return node?.data?.searchHit === true
}

function cloneNodes(list: AreaRegionTreeNode[]) {
  if (!Array.isArray(list) || list.length === 0) {
    return []
  }
  return JSON.parse(JSON.stringify(list)) as AreaRegionTreeNode[]
}

function rememberBaseOptions() {
  if (baseOptions || !treeOptions.value.length) {
    return
  }
  baseOptions = cloneNodes(treeOptions.value)
}

/** 用命中路径替换选项树，关闭面板后再还原成完整省市区树 */
function applySearchResult(hits: AreaRegionSearchHit[]) {
  rememberBaseOptions()
  currentHits = hits
  hitIndex.clear()
  hits.forEach((hit) => {
    if (hit.pathLabel) {
      hitIndex.set(hit.pathLabel, hit)
    }
  })
  searched.value = true
  treeOptions.value = buildSearchOptionTree(hits)
}

/**
 * 级联面板在异步改完 options 后不会自己重算建议。
 * 先写入一个尾空格再还原，借输入值变化把过滤再跑一遍。
 */
function refreshSuggestions() {
  nextTick(async () => {
    const input = wrapperRef.value?.querySelector('input') as HTMLInputElement | null
    if (!input) {
      return
    }
    const raw = input.value
    input.value = `${raw} `
    input.dispatchEvent(new Event('input', { bubbles: true }))
    await nextTick()
    input.value = raw
    input.dispatchEvent(new Event('input', { bubbles: true }))
  })
}

/** 按名称、简称、编码、全拼、简拼、英文名在已加载的省市区中查找 */
async function beforeFilter(value: string) {
  const keyword = (value || '').trim()
  if (!keyword) {
    return false
  }
  if (keyword === lastKeyword && searched.value) {
    await nextTick()
    return true
  }
  lastKeyword = keyword
  searchLoading.value = true
  try {
    let districtList = areaDistrictStore.getSimpleList
    if (!districtList.length) {
      await areaDistrictStore.setSimpleList()
      districtList = areaDistrictStore.getSimpleList
    }
    applySearchResult(
      searchAreaDistricts(
        districtList,
        keyword,
        props.level,
        props.labelMode,
        AREA_CASCADER_SEPARATOR
      )
    )
    await nextTick()
    return true
  } finally {
    searchLoading.value = false
  }
}

/** 命中省或市时不直接选中，展开下一级继续点 */
async function drillDown(hit: AreaRegionSearchHit) {
  if (drilling.value || !hit.hasChild) {
    return
  }
  drilling.value = true
  try {
    const parent = hit.nodes[hit.nodes.length - 1]
    let children: AreaRegionSearchHit[] = []
    if (parent.deep >= 3) {
      const streets = await loadStreetChildren(parent)
      children = buildStreetChildHits(hit.nodes, streets, props.level, AREA_CASCADER_SEPARATOR)
    } else {
      children = buildDistrictChildHits(
        areaDistrictStore.getSimpleList,
        hit.nodes,
        props.level,
        props.labelMode,
        AREA_CASCADER_SEPARATOR
      )
    }
    if (!children.length) {
      ElMessage.warning(`「${parent.label}」下没有更细的行政区划`)
      return
    }
    applySearchResult(children)
    refreshSuggestions()
  } catch (error) {
    console.error('展开下级行政区划出错:', error)
  } finally {
    drilling.value = false
  }
}

/**
 * 选项树换回完整数据后，把已选路径末级标成叶子。
 * 级联在只能选末级时，找不到叶子会把刚选中的值清掉，输入框就空了。
 */
function markSelectedPathLeaf(value: AreaRegionTreeValue) {
  const normalized = normalizeAreaValue(value)
  const matched = findNodesByPath(treeOptions.value, normalized)
  const last = matched[matched.length - 1]
  if (last && matched.length === normalized.length) {
    last.leaf = true
  }
}

/** 关闭面板后切回完整选项树，并按当前值重新挂上已选路径 */
async function restoreRealOptions() {
  if (!searched.value && !baseOptions) {
    return
  }
  // 先挡住级联在关面板时抛出的空 change，避免把刚选中的地区清掉
  restoringSelection.value = true
  try {
    // 点击建议项时，级联要等一次渲染才把路径写进 v-model。先等它写完再读。
    await nextTick()
    const current = normalizeCurrentValue(pendingValue ?? selectedValue.value)
    pendingValue = null
    const savedBase = baseOptions
    searched.value = false
    lastKeyword = ''
    hitIndex.clear()
    currentHits = []
    if (savedBase?.length) {
      baseOptions = null
      treeOptions.value = savedBase
      await nextTick()
      await ensureModelValueLoaded(current)
      markSelectedPathLeaf(current)
      // 先清空再写回，级联才会按还原后的树重新匹配叶子并显示路径
      selectedValue.value = []
      await nextTick()
      selectedValue.value = [...current]
      await nextTick()
      if (!isSameAreaValue(selectedValue.value, current)) {
        selectedValue.value = [...current]
        await nextTick()
      }
    } else {
      baseOptions = null
      await initTreeOptions()
      if (!isSameAreaValue(selectedValue.value, current)) {
        selectedValue.value = [...current]
      }
    }
    if (current.length && !isSameAreaValue(current, props.modelValue)) {
      emit('update:modelValue', current)
    }
  } finally {
    restoringSelection.value = false
  }
}

async function handleVisibleChange(visible: boolean) {
  if (!visible) {
    await restoreRealOptions()
  }
}

/** 末级命中先写入选中值，避免面板关闭时还读到筛选前的空值 */
function commitSearchHit(hit: AreaRegionSearchHit) {
  const value = normalizeCurrentValue(hit.nodes.map((node) => node.value))
  pendingValue = [...value]
  selectedValue.value = [...value]
  const detail = props.emitObject
    ? buildAreaDetailObject(buildSearchOptionTree([hit]), value)
    : undefined
  emit('change', value, detail)
}

function handleWrapperInput(event: Event) {
  const target = event.target as HTMLInputElement | null
  if (!target || target.tagName !== 'INPUT') {
    return
  }
  if (!(target.value || '').trim()) {
    lastKeyword = ''
  }
}

/**
 * 建议项在 teleport 出去的面板里。
 * 中间级命中要拦住级联自己的选中，改成展开下一级。
 */
function handleSuggestionClick(event: MouseEvent) {
  const target = event.target as HTMLElement | null
  const item = target?.closest?.('.el-cascader__suggestion-item') as HTMLElement | null
  if (!item || !item.closest(`.${popperClass}`)) {
    return
  }
  const text = (item.querySelector('span')?.textContent || '').trim()
  const hit = hitIndex.get(text)
  if (!hit) {
    return
  }
  if (hit.hasChild) {
    event.preventDefault()
    event.stopPropagation()
    drillDown(hit)
    return
  }
  commitSearchHit(hit)
}

onMounted(() => {
  wrapperRef.value?.addEventListener('input', handleWrapperInput, true)
  document.addEventListener('click', handleSuggestionClick, true)
})

onBeforeUnmount(() => {
  wrapperRef.value?.removeEventListener('input', handleWrapperInput, true)
  document.removeEventListener('click', handleSuggestionClick, true)
})

/** 搜索期间选项树只有命中路径，回填名称时要落到对应那一条，避免同名上级串线 */
const resolveDetailTree = (value: AreaRegionTreeValue) => {
  const hit = currentHits.find((item) =>
    isSameAreaValue(
      item.nodes.map((node) => node.value),
      value
    )
  )
  if (hit) {
    return buildSearchOptionTree([hit])
  }
  if (searched.value && baseOptions?.length) {
    return baseOptions
  }
  return treeOptions.value
}

const handleChange = (value: AreaRegionTreeValue) => {
  // 还原选项树时级联会抛出空值，不能拿它覆盖刚选中的地区
  if (restoringSelection.value) {
    return
  }
  const normalized = normalizeCurrentValue(value)
  const detail = props.emitObject
    ? buildAreaDetailObject(resolveDetailTree(normalized), normalized)
    : undefined
  emit('change', normalized, detail)
}

const getAreaDetailObject = (value?: AreaRegionTreeValue) => {
  const normalized = normalizeCurrentValue(value ?? selectedValue.value)
  return buildAreaDetailObject(resolveDetailTree(normalized), normalized)
}

const getAreaNameObject = (value?: AreaRegionTreeValue) => {
  const detail = getAreaDetailObject(value)
  return {
    provinceName: detail.provinceName,
    cityName: detail.cityName,
    districtName: detail.districtName,
    streetName: detail.streetName,
    communityName: detail.communityName
  }
}

const getAreaAbbrObject = (value?: AreaRegionTreeValue) => {
  const detail = getAreaDetailObject(value)
  return {
    provinceAbbr: detail.provinceAbbr,
    cityAbbr: detail.cityAbbr,
    districtAbbr: detail.districtAbbr,
    streetAbbr: detail.streetAbbr,
    communityAbbr: detail.communityAbbr
  }
}

const getAreaValueOnlyObject = (value?: AreaRegionTreeValue) => {
  return buildAreaValueObject(normalizeCurrentValue(value ?? selectedValue.value))
}

defineExpose({
  getAreaDetailObject,
  getAreaNameObject,
  getAreaAbbrObject,
  getAreaValueOnlyObject
})

// 初始化只构建省市区树，街道/社区在用户展开时按需加载。
async function initTreeOptions() {
  loading.value = true
  try {
    let districtList = areaDistrictStore.getSimpleList
    if (!districtList.length) {
      await areaDistrictStore.setSimpleList()
      districtList = areaDistrictStore.getSimpleList
    }

    const normalizedValue = normalizeCurrentValue(props.modelValue)
    if (normalizedValue.join('|') !== normalizeAreaValue(props.modelValue).join('|')) {
      emit('update:modelValue', normalizedValue)
    }

    treeOptions.value = buildDistrictTree(districtList, props.level, props.labelMode)
    baseOptions = null
    searched.value = false
    await ensureModelValueLoaded(normalizedValue)
    if (!isSameAreaValue(selectedValue.value, normalizedValue)) {
      selectedValue.value = normalizedValue
    }
  } finally {
    loading.value = false
  }
}

// 根据当前值补齐未加载的街道/社区路径，避免编辑态只有编码但没有选项树。
async function ensureModelValueLoaded(value: AreaRegionTreeValue) {
  const normalized = normalizeAreaValue(value)
  if (!treeOptions.value.length || normalized.length <= 3 || props.level <= 3) {
    return
  }

  const districtPath = normalized.slice(0, 3)
  const districtNode = findNodeByPath(treeOptions.value, districtPath)
  if (!districtNode) {
    return
  }

  if (normalized.length >= 4 && shouldLoadStreetChildren(districtNode, props.level)) {
    await loadStreetChildren(districtNode)
  }

  if (props.level !== 5 || normalized.length <= 4) {
    return
  }

  const streetNode = findNodeByPath(treeOptions.value, normalized.slice(0, 4))
  if (!streetNode) {
    return
  }

  if (shouldLoadStreetChildren(streetNode, props.level)) {
    await loadStreetChildren(streetNode)
  }
}

// 统一处理区 -> 街道、街道 -> 社区的懒加载逻辑。
async function loadStreetChildren(parentNode: AreaRegionTreeNode): Promise<AreaRegionTreeNode[]> {
  if (!shouldLoadStreetChildren(parentNode, props.level)) {
    return parentNode.children || []
  }

  const targetDeep = getNextStreetDeep(parentNode.deep, props.level)
  if (!targetDeep) {
    parentNode.loaded = true
    parentNode.leaf = true
    return []
  }

  const children = await fetchStreetChildren(parentNode, targetDeep)
  return mergeNodeChildren(parentNode, children)
}

// 后端父子关系字段并不绝对固定，因此按多套请求参数和过滤条件兜底匹配。
async function fetchStreetChildren(
  parentNode: AreaRegionTreeNode,
  targetDeep: 4 | 5
): Promise<AreaRegionTreeNode[]> {
  const requestPlans = getStreetRequestPlans(parentNode, targetDeep)

  for (const plan of requestPlans) {
    const streetList = await requestStreetList(plan)
    const matchedList = filterStreetChildren(parentNode, streetList, targetDeep)
    if (matchedList.length) {
      return mapStreetChildren(matchedList, props.level, targetDeep, props.labelMode)
    }
  }

  return []
}

// 同一页面内缓存相同参数请求，避免重复展开节点时重复访问接口。
async function requestStreetList(
  params: Record<string, string | number>
): Promise<AreaStreetApi.AreaStreetVO[]> {
  const cacheKey = JSON.stringify(params)
  if (!streetRequestCache.has(cacheKey)) {
    streetRequestCache.set(
      cacheKey,
      AreaStreetApi.simpleList(params).catch((error) => {
        streetRequestCache.delete(cacheKey)
        throw error
      })
    )
  }

  return await streetRequestCache.get(cacheKey)!
}
</script>

<style lang="scss" scoped>
.area-region-tree {
  width: 100%;

  &__empty {
    padding: 10px 0;
    font-size: 13px;
    line-height: 1.5;
    color: var(--el-text-color-secondary);
    text-align: center;
  }
}
</style>
