<template>
  <div v-if="currOption" class="vxe-filter-dict">
    <div class="vxe-filter-dict__search">
      <div class="vxe-filter-dict__search-top">
        <vxe-input
          v-model="currOption.data.sVal"
          placeholder="搜索"
          clearable
          @change="searchEvent"
        />
      </div>
      <div class="vxe-filter-dict__search-content">
        <template v-if="columnValList.length">
          <ul class="vxe-filter-dict__list vxe-filter-dict__list--head">
            <li class="vxe-filter-dict__item">
              <vxe-checkbox v-model="isCheckedAll" @change="changeAllEvent">全选</vxe-checkbox>
            </li>
          </ul>
          <ul class="vxe-filter-dict__list vxe-filter-dict__list--body">
            <li class="vxe-filter-dict__item" v-for="(item, sIndex) in columnValList" :key="sIndex">
              <vxe-checkbox v-model="item.checked">{{ item.label }}</vxe-checkbox>
            </li>
          </ul>
        </template>
        <template v-else>
          <div class="vxe-filter-dict__empty">无匹配项</div>
        </template>
      </div>
    </div>
    <div class="vxe-filter-dict__footer">
      <vxe-button @click="resetFilterEvent">重置</vxe-button>
      <vxe-button status="primary" @click="confirmFilterEvent">确认</vxe-button>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { watch, PropType, ref, computed } from 'vue'
import { VxeTableDefines, VxeGlobalRendererHandles } from 'vxe-table'

const props = defineProps({
  renderOpts: Object as PropType<VxeGlobalRendererHandles.RenderTableFilterOptions>,
  renderParams: Object as PropType<VxeGlobalRendererHandles.RenderTableFilterParams>
})

interface ColValItem {
  checked: boolean
  value: string
  label: string
}

const currOption = ref<VxeTableDefines.FilterOption>()
const isCheckedAll = ref(false)
const columnValList = ref<ColValItem[]>([])

const currField = computed(() => {
  const { column } = props.renderParams || {}
  return column ? column.field : ''
})

const load = () => {
  const { renderParams } = props
  if (renderParams) {
    const { column } = renderParams
    const option = column.filters[0]
    const { vals } = option.data

    currOption.value = option
    columnValList.value = vals

    if (option.data.sVal) {
      searchEvent()
    }
  }
}

const searchEvent = () => {
  const option = currOption.value
  if (option) {
    columnValList.value = option.data
      ? option.data.vals.filter((item) => item.value.indexOf(option.data.sVal) > -1)
      : option.data.vals
  }
}

const changeAllEvent = () => {
  columnValList.value.forEach((item) => {
    item.checked = isCheckedAll.value
  })
}

const confirmFilterEvent = () => {
  const { renderParams } = props
  const option = currOption.value
  if (renderParams && option) {
    const { $table } = renderParams
    option.value = columnValList.value.filter((item) => item.checked).map((item) => item.value)
    option.data.mode = columnValList.value.filter((item) => item.checked).length > 1 ? 'in' : 'eq'
    option.data.type = 'dict'
    $table.updateFilterOptionStatus(option, true)
    $table.saveFilterPanelByEvent(new Event('click'))
  }
}

const resetFilterEvent = () => {
  const { renderParams } = props
  if (renderParams) {
    const { $table } = renderParams
    $table.resetFilterPanel()
  }
}

watch(currField, () => {
  load()
})

load()
</script>

<style lang="scss" scoped>
.vxe-filter-dict {
  padding: 10px;
  user-select: none;

  &__search-top {
    position: relative;
    padding: 5px 0;
  }

  &__search-top > input {
    width: 200px;
    height: 22px;
    padding: 0 20px 0 2px;
    line-height: 22px;
    border: 1px solid #ababab;
  }

  &__search-content {
    padding: 2px 10px;
  }

  &__empty {
    padding: 20px 0;
    text-align: center;
  }

  &__list {
    padding: 0;
    margin: 0;
    list-style: none;
  }

  &__list--body {
    height: 120px;
    overflow: auto;
  }

  &__item {
    display: block;
    padding: 2px 0;
  }

  &__footer {
    padding-top: 10px;
    text-align: right;
  }

  &__footer button {
    padding: 0 15px;
    margin-left: 15px;
  }
}
</style>
