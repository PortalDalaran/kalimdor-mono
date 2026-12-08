<template>
  <ContentWrap>
    <!-- 搜索工作栏 -->
    <div v-if="pageConfig.showQueryForm" class="kalimdor_queryfrom">
      <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="auto">
        <el-form-item label="父ID" prop="parentId">
          <el-input
            v-model="queryParams.parentId"
            placeholder="请输入父ID"
            clearable
            @keyup.enter="handleQuery"
            class="!w-200px"
          />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入名称"
            clearable
            @keyup.enter="handleQuery"
            class="!w-200px"
          />
        </el-form-item>
        <el-form-item label="编码" prop="code">
          <el-input
            v-model="queryParams.code"
            placeholder="请输入编码"
            clearable
            @keyup.enter="handleQuery"
            class="!w-200px"
          />
        </el-form-item>
        <el-form-item label="简拼" prop="logogram">
          <el-input
            v-model="queryParams.logogram"
            placeholder="请输入简拼"
            clearable
            @keyup.enter="handleQuery"
            class="!w-200px"
          />
        </el-form-item>
        <el-form-item label="等级" prop="deep">
          <el-input
            v-model="queryParams.deep"
            placeholder="请输入等级"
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
          v-hasPermi="['infra:area-district:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="pageConfig.removeBatchBtnDisabled"
          @click="handleDeleteBatch"
          v-hasPermi="['infra:area-district:delete']"
        >
          <Icon icon="ep:delete" class="mr-5px" /> 删除
        </el-button>
      </template>
      <template #operate="{ row }">
        <el-button
          link
          type="primary"
          @click="handleEditRow(row)"
          v-hasPermi="['infra:area-district:update']"
        >
          编辑
        </el-button>
        <el-button
          link
          type="success"
          @click="handleDetail(row)"
          v-hasPermi="['infra:area-district:query']"
        >
          详情
        </el-button>
        <el-button
          link
          type="danger"
          @click="handleDelete(row.id)"
          v-hasPermi="['infra:area-district:delete']"
        >
          删除
        </el-button>
      </template>
    </vxe-grid>
  </ContentWrap>
  <!-- 表单弹窗：添加/修改 -->
  <AreaDistrictForm ref="formRef" @success="handleQuery" />
  <AreaDistrictDetail ref="detailRef" />
</template>

<script setup lang="ts" name="AreaDistrict">
import type { VxeGridInstance, VxeGridListeners, VxeGridProps } from 'vxe-table'
import { VxeHandleCode } from '@/components/VxeTable'
import { initVxeGridOptions } from './VxeGridOptions'
import { usePageConfig } from '@/hooks/web/usePageConfig'
import { useConfigPagingStore } from '@/store/modules/configPaging'
import * as AreaDistrictApi from '@/api/infra/area/district'
import AreaDistrictForm from './AreaDistrictForm.vue'
import AreaDistrictDetail from './AreaDistrictDetail.vue'

defineOptions({ name: 'AreaDistrict' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const queryParams = reactive<AreaDistrictApi.AreaDistrictPageReqVO>({
  parentId: undefined,
  abbr: undefined,
  name: undefined,
  code: undefined,
  zoneCode: undefined,
  statsCode: undefined,
  townCode: undefined,
  postcode: undefined,
  spell: undefined,
  initial: undefined,
  logogram: undefined,
  englishName: undefined,
  latitude: undefined,
  longitude: undefined,
  hasChild: undefined,
  deep: undefined,
  createTime: []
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

// gridOptions 占位：等 loadPageConfig 加载完后，再用 initVxeGridOptions 合并进去
const gridOptions = shallowReactive<Partial<VxeGridProps>>({})

const selectRow = ref<AreaDistrictApi.AreaDistrictVO[]>([])
// 勾选变化：同步到 tableRows，供工具栏按钮使用
const handleCheckboxChange = () => {
  selectRow.value = (gridRef.value?.getCheckboxRecords() || []) as AreaDistrictApi.AreaDistrictVO[]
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
      configPagingStore.saveCustom(AreaDistrictApi.entity, {
        showQueryForm: pageConfig.showQueryForm
      })
      return
    }
  },
  // 分页大小变更时同步保存到 ConfigPaging
  pageChange({ pageSize }) {
    if (pageSize && pageConfig.pageSize !== pageSize) {
      pageConfig.pageSize = pageSize
      configPagingStore.saveCustom(AreaDistrictApi.entity, { pageSize })
    }
  }
}

// 搜索
const handleQuery = () => {
  gridOptions.loading = true
  gridRef.value?.commitProxy('query', queryParams)
  handleCheckboxChange()
}

// 重置
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

// 表单弹窗
const formRef = ref()
const handleAddRow = () => {
  formRef.value?.open('create')
}
const handleEditRow = (row: AreaDistrictApi.AreaDistrictVO) => {
  formRef.value?.open('update', row.id)
}
// 详情弹窗
const detailRef = ref()
const handleDetail = (row: AreaDistrictApi.AreaDistrictVO) => {
  detailRef.value?.open('detail', row.id)
}
// 单行删除
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await AreaDistrictApi.remove(id)
    message.success(t('common.delSuccess'))
    handleQuery()
  } catch (e) {
    console.warn('[AreaDistrict] delete failed', e)
  }
}

// 批量删除
const handleDeleteBatch = async () => {
  const ids = selectRow.value.map((r) => r.id!).filter((id) => id != null)
  if (!ids.length) return
  try {
    await message.delConfirm()
    await AreaDistrictApi.removeBatch({ ids: ids.join(',') })
    message.success(t('common.delSuccess'))
    handleQuery()
  } catch (e) {
    console.warn('[AreaDistrict] batch delete failed', e)
  }
}

onMounted(async () => {
  // 加载持久化的 showQueryForm 状态
  const customConfig = await configPagingStore.getCustomByModelCode(AreaDistrictApi.entity.code)
  if (customConfig.showQueryForm !== undefined) {
    pageConfig.showQueryForm = customConfig.showQueryForm
  }
  await initVxeGridOptions(gridOptions, pageConfig, queryParams, selectRow)
  pageConfig.pageConfigLoading = true
})
</script>
