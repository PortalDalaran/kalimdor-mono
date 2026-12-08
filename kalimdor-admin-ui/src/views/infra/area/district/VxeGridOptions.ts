import type { VxeGridProps, VxeGridPropTypes } from 'vxe-table'
import { assembleQueryParams, defaultGridOptions, LOCKED_FIELDS } from '@/components/VxeTable'
import { VxeHandleCode } from '@/components/VxeTable'
import { renderSortSlot } from '@/components/VxeTable/src/VxeTableConfig'
import { DICT_TYPE, getIntDictOptions, getDictLabel } from '@/utils/dict'
import XEUtils from 'xe-utils'
import * as AreaDistrictApi from '@/api/infra/area/district'
import { useConfigPagingStore } from '@/store/modules/configPaging'

export const initVxeGridOptions = async (
  gridOptions: VxeGridProps,
  pageConfig: {
    pageSize: number
    bottomOffset: number
    minHeight: number
  },
  queryParams: AreaDistrictApi.AreaDistrictPageReqVO,
  _selectRow: Ref<AreaDistrictApi.AreaDistrictVO[]>
) => {
  // store 实例延迟到函数内获取，避免模块加载阶段 Pinia 未初始化
  const configPagingStore = useConfigPagingStore()
  const customConfig = await configPagingStore.getCustomByModelCode(AreaDistrictApi.entity.code)
  const lockedFields = [...(customConfig.lockedFields || LOCKED_FIELDS)]
  const nextPageSize = Number(customConfig.pageSize)
  if (Number.isFinite(nextPageSize) && nextPageSize > 0) {
    pageConfig.pageSize = nextPageSize
  }
  const columns: VxeGridPropTypes.Columns = [
    { field: 'op_checkbox', type: 'checkbox', width: 50 },
    { field: 'op_seq', type: 'seq', title: '#', width: 60, fixed: 'left' },
    {
      field: 'parentId',
      title: '父ID',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'abbr',
      title: '简称',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'name',
      title: '名称',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'code',
      title: '编码',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'zoneCode',
      title: '区号',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'statsCode',
      title: '统计用区划代码',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'townCode',
      title: '城乡分类代码',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'postcode',
      title: '邮编',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'spell',
      title: '拼音',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'initial',
      title: '首字母',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'logogram',
      title: '简拼',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'englishName',
      title: '英文',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'latitude',
      title: '纬度',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'longitude',
      title: '经度',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'hasChild',
      title: '包含子集',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterDict' },
      filters: [{ data: { vals: getIntDictOptions(DICT_TYPE.INFRA_BOOLEAN_STRING), sVal: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot },
      formatter: ({ cellValue }) => getDictLabel(DICT_TYPE.INFRA_BOOLEAN_STRING, cellValue)
    },
    {
      field: 'deep',
      title: '等级',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterDict' },
      filters: [{ data: { vals: getIntDictOptions(DICT_TYPE.INFRA_BOOLEAN_STRING), sVal: '' } }],
      sortable: true,
      slots: { sort: renderSortSlot }
    },
    {
      field: 'createTime',
      title: '创建时间',
      visible: true,
      minWidth: 140,
      filterRender: { name: 'FilterCondition' },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      formatter: 'formatDate',
      sortable: true,
      slots: { sort: renderSortSlot }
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
    id: `grid${AreaDistrictApi.entity.code}`,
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
            configPagingStore.resetCustom(AreaDistrictApi.entity)
          } else {
            configPagingStore.saveCustom(AreaDistrictApi.entity, { storeData })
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
          const queryCriteria: AreaDistrictApi.AreaDistrictPageReqVO = Object.assign(
            {},
            customParams
          )
          queryCriteria['name'] = undefined
          queryCriteria['name@like'] = queryParams.name ? queryParams.name : undefined
          queryCriteria['englishName'] = undefined
          queryCriteria['englishName@like'] = queryParams.englishName
            ? queryParams.englishName
            : undefined
          if (queryParams.createTime && queryParams.createTime.length > 0) {
            queryCriteria['createTime'] = []
            queryCriteria['createTime@bet'] = queryParams.createTime.join(',')
          } else {
            queryCriteria['createTime'] = undefined
          }
          assembleQueryParams({ page, sorts, filters, queryCriteria })
          return await AreaDistrictApi.page(queryCriteria)
        }
      }
    },
    columns: columns
  }

  XEUtils.merge(gridOptions, defaultGridOptions, pageVxeGridOptions)
  return gridOptions
}
