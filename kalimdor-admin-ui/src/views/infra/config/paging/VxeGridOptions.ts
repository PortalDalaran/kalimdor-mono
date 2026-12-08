import type { VxeGridProps, VxeGridPropTypes } from 'vxe-table'
import { assembleQueryParams, defaultGridOptions, LOCKED_FIELDS } from '@/components/VxeTable'
import { VxeHandleCode } from '@/components/VxeTable'
import { renderSortSlot } from '@/components/VxeTable/src/VxeTableConfig'
import { DICT_TYPE, getIntDictOptions, getDictLabel } from '@/utils/dict'
import XEUtils from 'xe-utils'
import * as ConfigPagingApi from '@/api/infra/config/paging'
import { useConfigPagingStore } from '@/store/modules/configPaging'

export const initVxeGridOptions = async (
  gridOptions: VxeGridProps,
  pageConfig: {
    pageSize: number
    bottomOffset: number
    minHeight: number
  },
  queryParams: ConfigPagingApi.ConfigPagingPageReqVO,
  _selectRow: Ref<ConfigPagingApi.ConfigPagingVO[]>
) => {
  // store 实例延迟到函数内获取，避免模块加载阶段 Pinia 未初始化
  const configPagingStore = useConfigPagingStore()
  const customConfig = await configPagingStore.getCustomByModelCode(ConfigPagingApi.entity.code)
  const lockedFields = [...(customConfig.lockedFields || LOCKED_FIELDS)]
  const nextPageSize = Number(customConfig.pageSize)
  if (Number.isFinite(nextPageSize) && nextPageSize > 0) {
    pageConfig.pageSize = nextPageSize
  }
  const columns: VxeGridPropTypes.Columns = [
    { field: 'op_checkbox', type: 'checkbox', width: 50 },
    { field: 'op_seq', type: 'seq', title: '#', width: 60, fixed: 'left' },
    {
      field: 'userNickname',
      title: '用户昵称',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'modelName',
      title: '实体名称',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'modelCode',
      title: '实体编码',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'type',
      title: '类型',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterDict' },
      filters: [
        { data: { vals: getIntDictOptions(DICT_TYPE.INFRA_CONFIG_PAGING_TYPE), sVal: '' } }
      ],
      sortable: true,
      slots: { sort: renderSortSlot },
      formatter: ({ cellValue }) => getDictLabel(DICT_TYPE.INFRA_CONFIG_PAGING_TYPE, cellValue)
    },
    {
      field: 'op_operate',
      title: '操作',
      width: 200,
      slots: { default: 'operate' },
      fixed: 'right'
    }
  ]

  const pageVxeGridOptions: VxeGridProps = {
    id: `grid${ConfigPagingApi.entity.code}`,
    toolbarConfig: {
      tools: [
        { code: VxeHandleCode.SEARCH, icon: 'vxe-icon-search', title: '筛选', circle: true },
        { code: 'zoom', icon: 'vxe-icon-fullscreen', title: '全屏', circle: true },
        { code: 'refresh', icon: 'vxe-icon-refresh', title: '刷新', circle: true },
        { code: 'custom', icon: 'vxe-icon-custom-column', title: '列设置', circle: true }
      ]
    },
    pagerConfig: {
      pageSize: pageConfig.pageSize
    },
    // 个性化列（列显隐 / 列宽 / 冻结 / 顺序），通过 useConfigPaging 持久化到服务端
    customConfig: {
      async restoreStore({ storeData }) {
        // 仅当有持久化数据时才生效，避免覆盖默认顺序/可见性
        if (customConfig.storeData) {
          XEUtils.merge(storeData, customConfig.storeData)
        }

        return Promise.resolve(storeData)
      },
      // 保存：从当前列状态导出简化 columns 列表，回调到外部 hook
      updateStore({ type, storeData }) {
        try {
          if (type === 'reset') {
            configPagingStore.resetCustom(ConfigPagingApi.entity)
          } else {
            configPagingStore.saveCustom(ConfigPagingApi.entity, { storeData })
          }
        } catch (e) {
          console.warn('[VxeConfig] saveCustom failed', e)
        }
        return Promise.resolve()
      },
      checkMethod: ({ column }) => !lockedFields.includes(column.field)
    },
    // 列拖拽配置：仅同级拖拽，禁止辅助列（复选框 / 序号 / 操作列）参与拖拽
    columnDragConfig: {
      // 拖拽开始时拦截，锁定列不可拖动
      dragStartMethod: ({ column }) => !lockedFields.includes(column.field),
      // 拖拽落点拦截：不可放置到锁定列旁边的位置
      dragEndMethod: ({ newColumn }) => !lockedFields.includes(newColumn.field)
    },
    proxyConfig: {
      autoLoad: false,
      ajax: {
        query: async ({ page, filters, sorts }, customParams) => {
          const queryCriteria: ConfigPagingApi.ConfigPagingPageReqVO = Object.assign(
            {},
            customParams
          )
          queryCriteria['userNickname'] = undefined
          queryCriteria['userNickname@like'] = queryParams.userNickname
            ? queryParams.userNickname
            : undefined
          queryCriteria['modelName'] = undefined
          queryCriteria['modelName@like'] = queryParams.modelName
            ? queryParams.modelName
            : undefined
          assembleQueryParams({ page, sorts, filters, queryCriteria })
          return await ConfigPagingApi.page(queryCriteria)
        }
      }
    },
    columns: columns
  }

  XEUtils.merge(gridOptions, defaultGridOptions, pageVxeGridOptions)
  return gridOptions
}
