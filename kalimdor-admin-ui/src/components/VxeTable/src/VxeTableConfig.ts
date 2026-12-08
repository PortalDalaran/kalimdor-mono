import { h } from 'vue'
import type { VxeGridProps } from 'vxe-table'
import { VxeButton } from 'vxe-pc-ui'
/**
 * vxe-grid 默认配置（用于内部二次封装组件）
 *
 * 说明：这里不强行约束为 VxeGridProps，避免版本升级时类型联动导致大量改动。
 */
export const defaultGridOptions: VxeGridProps = {
  //是否带有边框:default（默认）, full（完整边框）, outer（外边框）, inner（内边框）, none（无边框）
  border: 'full',
  stripe: true,
  loading: true,
  showOverflow: true,
  height: 560,
  autoResize: true,
  // 启用原始数据追踪，用于 revertData / 判断行修改状态
  keepSource: true,
  align: 'left',
  headerAlign: 'center',
  footerAlign: 'left',
  mouseConfig: {
    // selected: true
  },
  rowConfig: {
    //当鼠标移到行时，是否要高亮当前行
    isCurrent: true,
    //当鼠标点击行时，是否要高亮当前行
    isHover: true,
    keyField: 'id'
  },
  currentRowConfig: {
    isFollowSelected: true
  },
  customConfig: {
    mode: 'modal',
    storage: true
  },
  columnDragConfig: {
    isPeerDrag: false,
    isCrossDrag: false,
    isToChildDrag: false
  },
  columnConfig: {
    //	每一列是否启用列宽调整
    resizable: true,
    isCurrent: true,
    isHover: true,
    drag: false
  },
  currentColumnConfig: {
    trigger: 'cell',
    isFollowSelected: true
  },
  keyboardConfig: {
    isArrow: true,
    isEnter: true,
    isTab: true,
    isDel: true
  },
  formConfig: {
    enabled: true
  },
  //复选框配置项
  checkboxConfig: {
    //复选框显示的字段名，可以直接显示在复选框中
    labelField: '',
    //是否保留勾选状态，对于某些场景可能会用到，比如数据被刷新之后还保留之前选中的状态（需要有 row-id）
    reserve: true,
    //高亮勾选行
    highlight: true
  },
  pagerConfig: {
    pageSize: 15,
    pageSizes: [10, 20, 50, 100],
    layouts: [
      'PrevJump',
      'PrevPage',
      'JumpNumber',
      'NextPage',
      'NextJump',
      'Sizes',
      'FullJump',
      'Total'
    ]
  },
  toolbarConfig: {
    enabled: true,
    // perfect: false
    slots: {
      buttons: 'toolbarButtons'
    }
  },
  editConfig: {
    //是否开始编辑功能  inTable模式要修改这里为true，其它为false
    enabled: false,
    trigger: 'dblclick',
    mode: 'row',
    showStatus: true,
    autoClear: false
  },
  sortConfig: {
    multiple: true,
    //所有列是否使用服务端排序，如果设置为 true 则不会对数据进行处理
    remote: true,
    chronological: true //只对 multiple 有效，是否按照先后触发顺序进行排序
  },
  filterConfig: {
    //所有列是否使用服务端筛选，如果设置为 true 则不会对数据进行处理
    remote: true,
    iconNone: 'fa fa-filter'
  },
  exportConfig: {
    //是否需要表尾
    isFooter: false,
    //是否服务端导出
    remote: true,
    //可选文件类型列表
    types: ['csv', 'xlsx'],
    modes: ['current', 'selected', 'all']
  },
  proxyConfig: {
    // 开启分页序号
    seq: true,
    // 启用排序代理，当点击排序时会自动触发 query 行为
    sort: true,
    // 启用筛选代理，当点击筛选时会自动触发 query 行为
    filter: true,
    enabled: true,
    autoLoad: true,
    showLoading: true,
    showResponseMsg: true,
    showActionMsg: true,
    response: {
      list: null,
      result: 'list',
      total: 'total',
      message: 'message'
    }
  }
}

/**
 * 公共排序插槽（用于列头自定义 sort icon/button）
 * 注意：这里用 h() 而不是 TSX，避免 .ts 文件 JSX 限制。
 *
 * 用法（列配置）：
 *   slots: { sort: renderSortSlot }
 * vxe-table 4 中提供 slots.sort 后，会以 slot 内容替换该列默认排序图标。
 */
export const renderSortSlot = ({ column, $grid, $table }: any) => {
  const inst: any = $grid || $table
  return h(VxeButton as any, {
    mode: 'text',
    title: '点击排序',
    status: column?.order ? 'primary' : '',
    icon: column?.order === 'desc' ? 'vxe-icon-sort-alpha-desc' : 'vxe-icon-sort-alpha-asc',
    onClick: async () => {
      const order = column?.order
      // null → desc → asc → null
      const nextOrder = order === 'desc' ? 'asc' : order === 'asc' ? null : 'desc'

      // 1) 更新当前列排序状态
      await inst?.setSort?.({ field: column.field, order: nextOrder })

      // 2) 通过 proxyConfig 触发一次代理查询（携带新的排序条件）
      if (inst?.commitProxy) {
        await inst.commitProxy('query')
      }
    }
  })
}

export function assembleQueryParams({ page, sorts, filters, queryCriteria }) {
  queryCriteria.pageNo = page.currentPage ? page.currentPage : undefined
  queryCriteria.pageSize = page.pageSize ? page.pageSize : 15

  // 处理排序条件
  if (sorts && sorts.length > 0) {
    const orderList = sorts.map((item) => item.property + '@' + item.order)
    if (queryCriteria['orderBy']) {
      queryCriteria['orderBy'] = queryCriteria['orderBy'] + ',' + orderList.join(',')
    } else {
      queryCriteria['orderBy'] = orderList.join(',')
    }
  }

  // 处理筛选条件
  if (filters && filters.length > 0) {
    filters.forEach(({ property, values, datas }) => {
      if (datas.length == 0) {
        return
      }
      const value = values[0]
      if (datas[0].type == 'dict') {
        if (value.length > 1) {
          queryCriteria[`${property}@in`] = value.join(',')
        } else {
          queryCriteria[property] = value[0]
        }
      } else {
        const mode = datas[0].mode ? datas[0].mode : 'eq'
        queryCriteria[`${property}@${mode}`] = value
      }
    })
  }

  //把所有为null的转为undefined
  Object.entries(queryCriteria).forEach((param) => {
    if (param[1] == null || param[1] === '') {
      queryCriteria[param[0]] = undefined
    }
  })
  return queryCriteria
}
