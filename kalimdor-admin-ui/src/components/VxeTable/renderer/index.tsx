import { VxeUI } from 'vxe-table'
import FilterDict from './FilterDict.vue'
import FilterCondition from './FilterCondition.vue'
import './AreaDistrict'
import './FileUpload'
import './ImageUpload'
import './TagList'
import './DictTag'

// 创建一个显示列表的筛选的筛选渲染器
VxeUI.renderer.add('FilterDict', {
  // 不显示底部按钮，使用自定义的按钮
  showTableFilterFooter: false,
  // 自定义筛选模板
  renderTableFilter(renderOpts, renderParams) {
    return <FilterDict render-opts={renderOpts} render-params={renderParams} />
  },
  // 自定义重置数据方法
  tableFilterResetMethod(params) {
    const { options } = params
    options.forEach((option) => {
      option.data.vals.forEach((item) => (item.checked = false))
      option.data.sVal = ''
    })
  },
  // 自定义筛选数据方法
  tableFilterMethod(params) {
    const { option, row, column } = params
    const cellValue = row[column.field]
    return option.data.vals.includes(cellValue)
  }
})

// 创建一个带条件的筛选渲染器
VxeUI.renderer.add('FilterCondition', {
  // 不显示底部按钮，使用自定义的按钮
  showTableFilterFooter: false,
  // 自定义筛选模板
  renderTableFilter(renderOpts, renderParams) {
    return <FilterCondition render-opts={renderOpts} render-params={renderParams} />
  },
  // 自定义重置数据方法
  tableFilterResetMethod(params) {
    const { options } = params
    options.forEach((option) => {
      option.data = {
        label: '等于',
        mode: 'eq',
        type: 'text',
        vals: ''
      }
      option.value = ''
    })
  },
  // 自定义筛选数据方法
  tableFilterMethod(params) {
    const { option, row, column } = params
    const cellValue = row[column.field]
    if (cellValue == null) return false

    const mode = option.data?.mode || 'eq'
    const rawVal = option.data?.vals ?? option.value
    const filterVal = rawVal == null ? '' : rawVal

    // 数值比较：尽量转 number，失败则按字符串回退
    const asNumber = (v: unknown) => {
      if (typeof v === 'number') return v
      const n = Number(v)
      return Number.isFinite(n) ? n : null
    }

    if (mode === 'like' || mode === 'notLike') {
      const haystack = String(cellValue)
      const needle = String(filterVal)
      const hit = needle ? haystack.includes(needle) : false
      return mode === 'like' ? hit : !hit
    }

    if (mode === 'gt' || mode === 'ge' || mode === 'lt' || mode === 'le') {
      const left = asNumber(cellValue)
      const right = asNumber(filterVal)
      if (left == null || right == null) return false
      if (mode === 'gt') return left > right
      if (mode === 'ge') return left >= right
      if (mode === 'lt') return left < right
      return left <= right
    }

    // eq / ne：优先数值相等，否则按字符串对比
    const leftNum = asNumber(cellValue)
    const rightNum = asNumber(filterVal)
    const isEqual =
      leftNum != null && rightNum != null
        ? leftNum === rightNum
        : String(cellValue) === String(filterVal)
    return mode === 'ne' ? !isEqual : isEqual
  }
})
