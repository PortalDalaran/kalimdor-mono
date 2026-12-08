<template>
  <span>{{ cellLabel }}</span>
</template>

<script lang="ts" setup>
import { computed, onMounted, PropType } from 'vue'
import { VxeGlobalRendererHandles } from 'vxe-table'
import type { AreaDistrictVO } from '@/api/infra/area/district'
import { useAreaDistrictStoreWithOut } from '@/store/modules/areaDistrict'

type AreaDistrictLabelMode = 'name' | 'abbr'

const props = defineProps({
  renderOpts: {
    type: Object as PropType<VxeGlobalRendererHandles.RenderTableDefaultOptions>,
    default: () => ({})
  },
  renderParams: {
    type: Object as PropType<VxeGlobalRendererHandles.RenderTableDefaultParams>,
    default: () => ({})
  }
})

const areaDistrictStore = useAreaDistrictStoreWithOut()

const rendererProps = computed<Record<string, any>>(() => {
  return props.renderOpts?.props || {}
})

const currentField = computed(() => {
  return props.renderParams?.column?.field || ''
})

const currentRow = computed<Record<string, any>>(() => {
  return props.renderParams?.row || {}
})

const currentValue = computed(() => {
  const field = currentField.value
  if (!field) {
    return undefined
  }
  return currentRow.value[field]
})

const labelMode = computed<AreaDistrictLabelMode>(() => {
  return rendererProps.value.labelMode === 'name' ? 'name' : 'abbr'
})

const fallbackToCode = computed(() => {
  return rendererProps.value.fallbackToCode !== false
})

const separator = computed(() => {
  return rendererProps.value.separator || '/'
})

const districtMap = computed(() => {
  return areaDistrictStore.getSimpleList.reduce((map, item: AreaDistrictVO) => {
    const code = item.code
    if (code) {
      map.set(String(code), item)
    }
    return map
  }, new Map<string, AreaDistrictVO>())
})

// 优先取 renderer props 传入的 code；若 props 值命中当前行字段名，则自动按字段取值。
const resolveCodeValue = (
  inputValue: unknown,
  defaultField?: string,
  fallbackValue?: unknown
): string | undefined => {
  const row = currentRow.value
  if (typeof inputValue === 'string' && inputValue in row) {
    const rowValue = row[inputValue]
    return rowValue === undefined || rowValue === null || rowValue === ''
      ? undefined
      : String(rowValue)
  }
  if (inputValue !== undefined && inputValue !== null && inputValue !== '') {
    return String(inputValue)
  }
  if (defaultField && defaultField in row) {
    const rowValue = row[defaultField]
    return rowValue === undefined || rowValue === null || rowValue === ''
      ? undefined
      : String(rowValue)
  }
  if (fallbackValue !== undefined && fallbackValue !== null && fallbackValue !== '') {
    return String(fallbackValue)
  }
  return undefined
}

const areaCodeList = computed(() => {
  const provinceCode = resolveCodeValue(
    rendererProps.value.provinceCode,
    'provinceCode',
    currentField.value === 'provinceCode' ? currentValue.value : undefined
  )
  const cityCode = resolveCodeValue(
    rendererProps.value.cityCode,
    'cityCode',
    currentField.value === 'cityCode' ? currentValue.value : undefined
  )
  const districtCode = resolveCodeValue(
    rendererProps.value.districtCode,
    'districtCode',
    currentField.value === 'districtCode' ? currentValue.value : undefined
  )

  const codeList = [provinceCode, cityCode, districtCode].filter((item): item is string =>
    Boolean(item)
  )
  if (codeList.length) {
    return codeList
  }

  const currentCode = resolveCodeValue(undefined, undefined, currentValue.value)
  return currentCode ? [currentCode] : []
})

const resolveLabelByCode = (code: string) => {
  const district = districtMap.value.get(code)
  if (!district) {
    return fallbackToCode.value ? code : ''
  }
  if (labelMode.value === 'name') {
    return district.name || district.abbr || code
  }
  return district.abbr || district.name || code
}

const cellLabel = computed(() => {
  if (!areaCodeList.value.length) {
    return ''
  }

  return areaCodeList.value
    .map((code) => resolveLabelByCode(code))
    .filter(Boolean)
    .join(separator.value)
})

onMounted(() => {
  if (!areaDistrictStore.getSimpleList.length) {
    areaDistrictStore.setSimpleList().catch(() => undefined)
  }
})
</script>
