<template>
  <ContentWrap>
    <!-- 搜索工作栏 -->
    <div v-if="pageConfig.showQueryForm" class="kalimdor_queryfrom">
      <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="auto">
        <el-form-item label="参数类型" prop="type">
          <el-select
            v-model="queryParams.type"
            placeholder="请选择参数类型"
            clearable
            class="!w-200px"
          >
            <el-option
              v-for="dict in getIntDictOptions(DICT_TYPE.INFRA_CONFIG_TYPE)"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="参数名称" prop="name">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入参数名称"
            clearable
            @keyup.enter="handleQuery"
            class="!w-200px"
          />
        </el-form-item>
        <el-form-item label="参数键名" prop="configKey">
          <el-input
            v-model="queryParams.configKey"
            placeholder="请输入参数键名"
            clearable
            @keyup.enter="handleQuery"
            class="!w-200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
          <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <vxe-grid
      v-if="pageConfig.pageConfigLoading"
      ref="gridRef"
      v-bind="gridOptions"
      @checkbox-change="handleCheckboxChange"
      @checkbox-all="handleCheckboxChange"
      :height="tableMaxHeight"
      v-on="gridEvents"
    >
      <template #toolbarButtons>
        <el-button
          type="primary"
          plain
          @click="handleAddRow"
          v-hasPermi="['infra:config-parameter:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="pageConfig.removeBatchBtnDisabled"
          @click="handleDeleteBatch"
          v-hasPermi="['infra:config-parameter:delete']"
        >
          <Icon icon="ep:delete" class="mr-5px" /> 删除
        </el-button>
      </template>
      <template #operate="{ row }">
        <template v-if="editingRow == row">
          <el-button link type="primary" @click="handleSaveRow(row)">保存</el-button>
          <el-button link @click="handleCancelRow(row)">取消</el-button>
        </template>
        <template v-else>
          <el-button
            link
            type="primary"
            @click="handleEditRow(row)"
            v-hasPermi="['infra:config-parameter:update']"
          >
            编辑
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(row.id)"
            v-hasPermi="['infra:config-parameter:delete']"
          >
            删除
          </el-button>
        </template>
      </template>
    </vxe-grid>
  </ContentWrap>
  <ImportExcel
    ref="importExcelRef"
    :options="importOptions"
    @import="handleImportSubmit"
    @import-template="handleImportTemplate"
  />
</template>

<script setup lang="ts" name="ConfigParameter">
import type { VxeGridInstance, VxeGridListeners, VxeGridProps } from 'vxe-table'
import { VxeHandleCode } from '@/components/VxeTable'
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import * as ConfigParameterApi from '@/api/infra/config/parameter'
import { initVxeGridOptions } from './VxeGridOptions'
import { useInlineEdit } from '@/hooks/web/useInlineEdit'
import { usePageConfig } from '@/hooks/web/usePageConfig'
import { useConfigPagingStore } from '@/store/modules/configPaging'
import ImportExcel from '@/components/ImportExcel'
import { useImportExcel, type ImportExcelInstance } from '@/hooks/web/useImportExcel'

defineOptions({ name: 'ConfigParameter' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const queryParams = reactive<ConfigParameterApi.ConfigParameterPageReqVO>({
  category: undefined,
  type: undefined,
  name: undefined,
  configKey: undefined,
  value: undefined,
  visible: undefined,
  remark: undefined,
  createTime: undefined,
  createTimeBet: []
})
// 搜索的表单
const queryFormRef = ref()
const gridRef = ref<VxeGridInstance>()
// 页面状态：自动高度 + 分页配置 + UI 状态
const {
  pageConfig,
  toggleQueryForm,
  heightNumber: tableMaxHeight
} = usePageConfig(gridRef, {
  mode: 'rectTop',
  bottomOffset: 200,
  minHeight: 600
})

const configPagingStore = useConfigPagingStore()

// 行内编辑 Hook
const { editingRow, handleAddRow, handleEditRow, saveRowEvent, handleCancelRow } = useInlineEdit(
  gridRef,
  {
    defaultRecord: {
      id: undefined,
      category: undefined,
      type: undefined,
      name: undefined,
      configKey: undefined,
      value: undefined,
      remark: undefined,
      visible: true
    } as Partial<ConfigParameterApi.ConfigParameterVO>
  }
)

// gridOptions 占位：等 loadPageConfig 加载完后，再用 initVxeGridOptions 合并进去
// 模板上通过 v-if="loaded" 延迟挂载 vxe-grid，避免空配置渲染
const gridOptions = shallowReactive<Partial<VxeGridProps>>({})

const selectRow = ref<ConfigParameterApi.ConfigParameterVO[]>([])
// 勾选变化：同步到 tableRows，供工具栏按钮使用
const handleCheckboxChange = () => {
  selectRow.value = (gridRef.value?.getCheckboxRecords() ||
    []) as ConfigParameterApi.ConfigParameterVO[]
  pageConfig.removeBatchBtnDisabled = selectRow.value.length === 0
}

const gridEvents: VxeGridListeners = {
  ready() {
    // 加载时默认查询一次，这里便于统计传入queryParams
    handleQuery()
    gridOptions.loading = false
  },
  dataRendered() {
    // 数据列表被赋值并渲染完成，关闭加载状态
    gridOptions.loading = false
  },
  toolbarToolClick(params) {
    if (params.code === VxeHandleCode.SEARCH) {
      toggleQueryForm()
      configPagingStore.saveCustom(ConfigParameterApi.entity, {
        showQueryForm: pageConfig.showQueryForm
      })
      return
    }
    if (params.code === VxeHandleCode.IMPORT) {
      handleImport()
      return
    }
  },
  cellDblclick({ row }) {
    if (editingRow.value && editingRow.value !== row) return
    handleEditRow(row)
  },
  // 分页大小变更时同步保存到 ConfigPaging
  pageChange({ pageSize }) {
    if (pageSize && pageConfig.pageSize !== pageSize) {
      pageConfig.pageSize = pageSize
      configPagingStore.saveCustom(ConfigParameterApi.entity, { pageSize })
    }
  }
}

// 搜索
const handleQuery = () => {
  gridOptions.loading = true
  editingRow.value = null
  gridRef.value?.commitProxy('query', queryParams)
  handleCheckboxChange()
}

const importExcelRef = useTemplateRef<ImportExcelInstance>('importExcelRef')
const {
  importOptions,
  showImport: handleImport,
  handleImportSubmit,
  handleImportTemplate
} = useImportExcel(
  importExcelRef,
  ConfigParameterApi,
  {
    title: `${ConfigParameterApi.entity.name}导入`,
    types: ['xls', 'xlsx']
  },
  {
    afterImport: handleQuery,
    templateFileName: `${ConfigParameterApi.entity.name}导入模版.xlsx`
  }
)

// 重置
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

// 单行删除
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await ConfigParameterApi.remove(id)
    message.success(t('common.delSuccess'))
    handleQuery()
  } catch (e) {
    console.warn('[ConfigParameter] delete failed', e)
  }
}

// 批量删除
const handleDeleteBatch = async () => {
  const ids = selectRow.value.map((r) => r.id!).filter((id) => id != null)
  if (!ids.length) return
  try {
    await message.delConfirm()
    await ConfigParameterApi.removeBatch({ ids: ids.join(',') })
    message.success(t('common.delSuccess'))
    handleQuery()
  } catch (e) {
    console.warn('[ConfigParameter] batch delete failed', e)
  }
}

// 保存行
const handleSaveRow = async (row: ConfigParameterApi.ConfigParameterVO) => {
  const success = await saveRowEvent(
    row,
    (data) => ConfigParameterApi.create(data),
    (data) => ConfigParameterApi.update(data)
  )
  if (success) {
    message.success(t('common.saveSuccess'))
    handleQuery()
  }
}

onMounted(async () => {
  // 加载持久化的 showQueryForm 状态
  const customConfig = await configPagingStore.getCustomByModelCode(ConfigParameterApi.entity.code)
  if (customConfig.showQueryForm !== undefined) {
    pageConfig.showQueryForm = customConfig.showQueryForm
  }
  await initVxeGridOptions(gridOptions, pageConfig, queryParams, selectRow)
  pageConfig.pageConfigLoading = true
})
</script>
