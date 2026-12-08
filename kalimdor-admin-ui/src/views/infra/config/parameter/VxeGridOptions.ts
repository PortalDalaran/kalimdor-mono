import type { VxeGridProps, VxeGridPropTypes } from 'vxe-table'
import {
  assembleQueryParams,
  CustomEditRules,
  defaultGridOptions,
  LOCKED_FIELDS
} from '@/components/VxeTable'
import { renderSortSlot } from '@/components/VxeTable/src/VxeTableConfig'
import { DICT_TYPE, getIntDictOptions, getDictLabel, getBoolDictOptions } from '@/utils/dict'
import XEUtils from 'xe-utils'
import * as ConfigParameterApi from '@/api/infra/config/parameter'
import { useConfigPagingStore } from '@/store/modules/configPaging'
import { VxeHandleCode } from '@/components/VxeTable'

export const initVxeGridOptions = async (
  gridOptions: VxeGridProps,
  pageConfig: {
    pageSize: number
    bottomOffset: number
    minHeight: number
  },
  queryParams: ConfigParameterApi.ConfigParameterPageReqVO,
  selectRow: Ref<ConfigParameterApi.ConfigParameterVO[]>
) => {
  const message = useMessage() // 消息弹窗

  // store 实例延迟到函数内获取，避免模块加载阶段 Pinia 未初始化
  const configPagingStore = useConfigPagingStore()
  const customConfig = await configPagingStore.getCustomByModelCode(ConfigParameterApi.entity.code)
  const lockedFields = [...(customConfig.lockedFields || LOCKED_FIELDS)]
  const nextPageSize = Number(customConfig.pageSize)
  if (Number.isFinite(nextPageSize) && nextPageSize > 0) {
    pageConfig.pageSize = nextPageSize
  }

  // 行内编辑校验规则
  const editRules: CustomEditRules = {
    category: [
      { required: true, message: '参数分组不能为空' },
      { max: 50, message: '参数分组长度不能超过50' }
    ],
    type: [{ required: true, message: '参数类型不能为空' }],
    name: [
      { required: true, message: '参数名称不能为空' },
      { max: 100, message: '参数名称长度不能超过100' }
    ],
    configKey: [
      { required: true, message: '参数键名不能为空' },
      { max: 100, message: '参数键名长度不能超过100' }
    ],
    value: [
      { required: true, message: '参数键值不能为空' },
      { max: 500, message: '参数键值长度不能超过500' }
    ],
    visible: [{ required: true, message: '是否可见不能为空' }],
    remark: [{ max: 500, message: '备注长度不能超过500' }]
  }

  const columns: VxeGridPropTypes.Columns = [
    { field: 'op_checkbox', type: 'checkbox', width: 50 },
    { field: 'op_seq', type: 'seq', title: '序号', width: 60, fixed: 'left' },
    {
      field: 'category',
      title: '参数分组',
      minWidth: 160,
      sortable: true,
      slots: {
        sort: renderSortSlot
      },
      editRender: { name: 'VxeInput', props: { placeholder: '请输入参数分组', clearable: true } }
    },
    {
      field: 'type',
      title: '类型',
      width: 140,
      sortable: true,
      slots: { sort: renderSortSlot },
      filterRender: { name: 'FilterDict' },
      filters: [{ data: { vals: getIntDictOptions(DICT_TYPE.INFRA_CONFIG_TYPE), sVal: '' } }],
      editRender: {
        name: 'VxeSelect',
        options: getIntDictOptions(DICT_TYPE.INFRA_CONFIG_TYPE),
        props: { placeholder: '请选择参数类型', clearable: true }
      },
      formatter: ({ cellValue }) => getDictLabel(DICT_TYPE.INFRA_CONFIG_TYPE, cellValue)
    },
    {
      field: 'name',
      title: '参数名称',
      minWidth: 160,
      sortable: true,
      slots: {
        sort: renderSortSlot
      },
      editRender: { name: 'VxeInput', props: { placeholder: '请输入参数名称', clearable: true } }
    },
    {
      field: 'configKey',
      title: '参数键名',
      minWidth: 140,
      sortable: true,
      slots: {
        sort: renderSortSlot
      },
      filters: [{ data: { type: 'text', mode: 'eq', label: '等于', vals: '' } }],
      filterRender: { name: 'FilterCondition' },
      editRender: { name: 'VxeInput', props: { placeholder: '请输入参数键名', clearable: true } }
    },
    {
      field: 'value',
      title: '参数值',
      minWidth: 140,
      editRender: { name: 'VxeInput', props: { placeholder: '请输入参数键值', clearable: true } }
    },
    {
      field: 'visible',
      title: '是否可见',
      width: 140,
      editRender: {
        name: 'VxeSelect',
        options: getBoolDictOptions(DICT_TYPE.INFRA_BOOLEAN_STRING),
        props: { placeholder: '请选择是否可见', clearable: true }
      },
      formatter: ({ cellValue }) => getDictLabel(DICT_TYPE.INFRA_BOOLEAN_STRING, cellValue)
    },
    {
      field: 'remark',
      title: '备注',
      minWidth: 140,
      editRender: { name: 'VxeInput', props: { placeholder: '请输入备注', clearable: true } }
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
    id: `grid${ConfigParameterApi.entity.code}`,
    editRules,
    editConfig: {
      //是否开始编辑功能  inTable模式要修改这里为true，其它为false
      enabled: true
    },
    pagerConfig: {
      pageSize: pageConfig.pageSize
    },
    toolbarConfig: {
      tools: [
        { code: VxeHandleCode.SEARCH, icon: 'vxe-icon-search', title: '筛选', circle: true },
        { code: VxeHandleCode.IMPORT, icon: 'vxe-icon-upload', circle: true },
        { code: 'open_export', icon: 'vxe-icon-download', circle: true },
        { code: 'zoom', icon: 'vxe-icon-fullscreen', title: '全屏', circle: true },
        { code: 'refresh', icon: 'vxe-icon-refresh', title: '刷新', circle: true },
        { code: 'custom', icon: 'vxe-icon-custom-column', title: '列设置', circle: true }
      ]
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
            configPagingStore.resetCustom(ConfigParameterApi.entity)
          } else {
            configPagingStore.saveCustom(ConfigParameterApi.entity, { storeData })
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
          const queryCriteria: ConfigParameterApi.ConfigParameterPageReqVO = Object.assign(
            {},
            customParams
          )
          queryCriteria.name = undefined
          queryCriteria['name@like'] = queryParams.name ? queryParams.name : null
          queryCriteria.configKey = undefined
          queryCriteria['configKey@like'] = queryParams.configKey ? queryParams.configKey : null
          assembleQueryParams({ page, sorts, filters, queryCriteria })
          return await ConfigParameterApi.page(queryCriteria)
        }
      }
    },
    exportConfig: {
      filename: `${ConfigParameterApi.entity.name}-${XEUtils.toDateString(new Date(), 'yyyyMMddHHmm')}`,
      columns: columns
        .filter((item) => item.field !== 'op_operate' && item.field !== 'op_checkbox')
        .map((item) => {
          return { field: item.field, title: item.title }
        }),
      remote: true,
      type: 'xlsx',
      async exportMethod({ $grid, options }) {
        if (options.mode === 'selected') {
          if (selectRow.value.length === 0) {
            message.warning('请选择要导出的行')
            return
          }
          options.remote = false
          options.data = selectRow.value
          $grid?.exportData(options)
        } else if (options.mode === 'all') {
          options.remote = true
          const exportIncludeColumns = options.columns.map((column) => column.field)
          if (!exportIncludeColumns.includes('id')) {
            exportIncludeColumns.unshift('id')
          }
          // 处理条件参数
          const body = {
            exportFileName: options.filename,
            exportSheetName: options.sheetName,
            exportIncludeColumns
          }

          await ConfigParameterApi.exportExcel(body).then((response) => {
            $grid?.saveFile({ filename: options.filename, type: 'xlsx', content: response })
          })
        } else {
          options.remote = false
          $grid?.exportData(options)
        }
      }
    },
    columns: columns
  }

  XEUtils.merge(gridOptions, defaultGridOptions, pageVxeGridOptions)
  return gridOptions
}
