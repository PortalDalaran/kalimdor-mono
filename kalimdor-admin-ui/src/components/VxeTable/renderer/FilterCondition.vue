<template>
  <div v-if="currOption" class="vxe-filter-condition">
    <div class="vxe-filter-condition__top">
      <div class="vxe-filter-condition__conditions">
        <ul class="vxe-filter-condition__group" v-for="(cList, gIndex) in caseGroups" :key="gIndex">
          <li
            v-for="(cItem, cIndex) in cList"
            :key="cIndex"
            class="vxe-filter-condition__condition"
          >
            <vxe-checkbox
              :model-value="currOption?.data?.mode === cItem.mode"
              @change="() => childMenuClickEvent(cItem)"
            >
              {{ cItem.label }}
            </vxe-checkbox>
          </li>
        </ul>
      </div>
    </div>

    <div class="vxe-filter-condition__value">
      <vxe-input
        v-model="currOption.value"
        :type="currOption.data.type"
        placeholder="筛选值"
        @input="changeOptionEvent"
      />
    </div>

    <div class="vxe-filter-condition__footer">
      <vxe-button status="primary" @click="confirmEvent">确认</vxe-button>
      <vxe-button @click="resetFilterEvent">重置</vxe-button>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, PropType, ref, watch } from 'vue'
import { VxeGlobalRendererHandles, VxeTableDefines } from 'vxe-table'

type ConditionMode =
  | 'like'
  | 'notLike'
  | 'eq'
  | 'ne'
  | 'gt'
  | 'ge'
  | 'lt'
  | 'le'
  | 'startWith'
  | 'endWith'

interface ConditionItem {
  mode: ConditionMode
  label: string
}

const props = defineProps({
  renderOpts: Object as PropType<VxeGlobalRendererHandles.RenderTableFilterOptions>,
  renderParams: Object as PropType<VxeGlobalRendererHandles.RenderTableFilterParams>
})

const currOption = ref<VxeTableDefines.FilterOption>()
const selectLabel = ref<string>('等于')

const caseGroups = ref<ConditionItem[][]>([])

const currField = computed(() => {
  const { column } = props.renderParams || {}
  return column ? column.field : ''
})

const ensureDefaultData = (option: VxeTableDefines.FilterOption) => {
  const data = (option.data ||= {})
  if (!data.label) {
    data.label = '等于'
    data.mode = 'eq'
    data.type = 'text'
  }
  selectLabel.value = data.label || '等于'
  if (option.value == null) option.value = ''
}

const load = () => {
  const { renderParams } = props
  if (!renderParams) return

  const option = renderParams.column.filters[0] as VxeTableDefines.FilterOption
  currOption.value = option
  if (option.data.type == 'text') {
    caseGroups.value = [
      [
        { mode: 'like', label: '包含' },
        { mode: 'notLike', label: '不包含' }
      ],
      [
        { mode: 'startWith', label: '开头是' },
        { mode: 'endWith', label: '结尾是' }
      ],
      [
        { mode: 'eq', label: '等于' },
        { mode: 'ne', label: '不等于' }
      ]
    ]
  } else {
    caseGroups.value = [
      [
        { mode: 'eq', label: '等于' },
        { mode: 'ne', label: '不等于' }
      ],
      [
        { mode: 'gt', label: '大于' },
        { mode: 'ge', label: '大于或等于' },
        { mode: 'lt', label: '小于' },
        { mode: 'le', label: '小于或等于' }
      ]
    ]
  }
  ensureDefaultData(option)
}

const updateStatus = (checked: boolean) => {
  const { renderParams } = props
  const option = currOption.value
  if (!renderParams || !option) return
  renderParams.$table.updateFilterOptionStatus(option, checked)
}

const changeOptionEvent = () => {
  const option = currOption.value
  if (!option) return
  const checked = String(option.value ?? '').trim().length > 0
  updateStatus(checked)
}

const confirmEvent = () => {
  const { renderParams } = props
  const option = currOption.value
  if (!renderParams || !option) return

  option.data.vals = option.value
  renderParams.$table.updateFilterOptionStatus(option, true)
  renderParams.$table.saveFilterPanelByEvent(new Event('click'))
}

const resetFilterEvent = () => {
  const { renderParams } = props
  const option = currOption.value
  if (!renderParams || !option) return

  option.data.vals = ''
  option.value = ''
  selectLabel.value = '等于'
  renderParams.$table.resetFilterPanel()
}

const childMenuClickEvent = (cItem: ConditionItem) => {
  const option = currOption.value
  if (!option) return

  option.data.label = cItem.label
  option.data.mode = cItem.mode
  option.data.vals = option.value
  selectLabel.value = cItem.label

  const checked = String(option.value ?? '').trim().length > 0
  updateStatus(checked)
}

watch(currField, () => {
  load()
})

load()
</script>

<style lang="scss" scoped>
.vxe-filter-condition {
  padding: 10px;
  user-select: none;

  &__top {
    position: relative;
  }

  &__conditions {
    // padding-top: 8px;
  }

  &__group {
    padding: 6px 0;
    margin: 0;
    list-style: none;
  }

  &__group + &__group {
    padding-top: 10px;
    margin-top: 6px;
    border-top: 1px solid #e2e4e7;
  }

  &__condition {
    padding: 4px 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__value {
    padding: 8px 0;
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
