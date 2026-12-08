<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="900">
    <el-descriptions
      :column="2"
      border
      size="large"
      direction="horizontal"
      class="kalimdor_dialog_el_desc"
    >
      <el-descriptions-item
        label="用户昵称"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.userNickname }}
      </el-descriptions-item>
      <el-descriptions-item
        label="类型"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        <dict-tag
          :type="DICT_TYPE.INFRA_CONFIG_PAGING_TYPE"
          :value="formData.type"
          v-if="formData.type || formData.type === 0"
        />
      </el-descriptions-item>
      <el-descriptions-item
        label="实体名称"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.modelName }}
      </el-descriptions-item>
      <el-descriptions-item
        label="实体编码"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.modelCode }}
      </el-descriptions-item>
      <el-descriptions-item
        label="配置JSON"
        label-align="right"
        align="left"
        :span="2"
        label-class-name="custom_el_desc_label"
      >
        <div class="custom_el_desc_json">
          {{ formData.configData }}
        </div>
      </el-descriptions-item>
    </el-descriptions>
    <template #footer>
      <el-button @click="dialogVisible = false">关 闭</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import { DICT_TYPE } from '@/utils/dict'
import * as ConfigPagingApi from '@/api/infra/config/paging'

const { t } = useI18n() // 国际化

const dialogVisible = ref(false) // 弹窗的是否展示
const dialogTitle = ref('') // 弹窗的标题
const formLoading = ref(false) // 表单的加载中：1）修改时的数据加载；2）提交的按钮禁用
const formType = ref('') // 表单的类型：create - 新增；update - 修改
const formData = ref<ConfigPagingApi.ConfigPagingVO>({
  id: undefined,
  userId: undefined,
  userNickname: undefined,
  modelName: undefined,
  modelCode: undefined,
  type: undefined,
  configData: undefined
})

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = `${ConfigPagingApi.entity.name}${t('action.' + type)}`
  formType.value = type
  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      formData.value = await ConfigPagingApi.detail(id)
      //todo 自定义值转换
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗
</script>

<style scoped lang="scss">
.custom_el_desc_json {
  max-height: 260px;
  padding: 8px 10px;
  overflow: auto;
  font-family:
    ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, 'Liberation Mono', 'Courier New',
    monospace;
  font-size: 12px;
  line-height: 18px;
  word-break: break-word;
  white-space: pre-wrap;
  background: var(--el-fill-color-extra-light);
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 6px;
}
</style>
