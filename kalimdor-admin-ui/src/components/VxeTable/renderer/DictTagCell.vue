<template>
  <DictTag
    v-if="hasValue"
    :type="dictType"
    :value="cellValue"
    :separator="separator"
    :gutter="gutter"
  />
</template>

<script lang="ts" setup>
import { computed, PropType } from 'vue'
import { VxeGlobalRendererHandles } from 'vxe-table'
import { DictTag } from '@/components/DictTag'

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

const rendererProps = computed<Record<string, any>>(() => props.renderOpts?.props || {})

const currentField = computed(() => props.renderParams?.column?.field || '')

const valueField = computed(
  () => rendererProps.value.field || rendererProps.value.valueField || currentField.value
)

const cellValue = computed(() => {
  const field = valueField.value
  if (!field) {
    return undefined
  }
  return props.renderParams?.row?.[field]
})

const hasValue = computed(
  () => cellValue.value !== undefined && cellValue.value !== null && cellValue.value !== ''
)

const dictType = computed(() => rendererProps.value.dictType || rendererProps.value.type || '')

const separator = computed(() => rendererProps.value.separator || ',')

const gutter = computed(() => rendererProps.value.gutter || '5px')
</script>
