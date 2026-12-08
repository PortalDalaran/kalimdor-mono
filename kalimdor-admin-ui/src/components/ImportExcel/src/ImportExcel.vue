<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="600">
    <el-upload
      ref="uploadRef"
      :auto-upload="false"
      :limit="1"
      :on-change="handleUploadChange"
      :on-exceed="handleExceed"
      :accept="acceptAttr"
      drag
    >
      <Icon :size="72" :color="'#e6e6e6'" icon="ep:upload-filled" />
      <div class="el-upload__text">
        {{ t('importExcel.uploadHint', { types: importOptions.types?.join('、') ?? '' }) }}
        <em>{{ t('importExcel.uploadAction') }}</em>
      </div>
      <template #tip>
        <el-row class="import_excel_tip">
          <el-col :span="6">
            <el-link
              :underline="false"
              class="download_link"
              type="primary"
              @click="importTemplate"
            >
              {{ t('importExcel.downloadTemplate') }}
            </el-link>
          </el-col>
          <el-col :span="18">
            <div class="mode_selector">
              <span class="mode_label">{{ t('importExcel.modeLabel') }}</span>
              <el-select class="mode_select" v-model="storeData.mode">
                <el-option
                  v-for="option in visibleModeOptions"
                  :key="option.value"
                  :label="option.label"
                  :value="option.value"
                >
                  {{ option.label }}
                </el-option>
              </el-select>
            </div>
          </el-col>
        </el-row>
      </template>
    </el-upload>
    <template #footer>
      <el-button :disabled="formLoading" type="primary" @click="submitForm">
        {{ t('common.ok') }}
      </el-button>
      <el-button @click="dialogVisible = false">{{ t('common.cancel') }}</el-button>
    </template>
  </Dialog>
</template>
<script lang="ts" setup>
import { computed, ref, reactive } from 'vue'
import type { PropType } from 'vue'
import type { UploadFile } from 'element-plus'
import {
  ImportExcelOptions,
  ImportExcelDataType,
  defaultOptions,
  getImportModeOptions
} from './types'

const emits = defineEmits<{
  import: [data: ImportExcelDataType]
  'import-template': []
}>()

defineOptions({ name: 'ImportExcel' })

const props = defineProps({
  options: {
    type: Object as PropType<Partial<ImportExcelOptions>>,
    default: () => undefined
  }
})

const message = useMessage()
const { t } = useI18n()

const dialogVisible = ref(false)
const formLoading = ref(false)
const uploadRef = ref()

/** 合并默认配置与外部传入配置，跟随 props 响应式更新 */
const importOptions = computed<ImportExcelOptions>(() => ({
  ...defaultOptions,
  ...props.options
}))

/** 弹窗标题：优先使用调用方传入的 title，否则走 i18n 默认文案 */
const dialogTitle = computed(() => importOptions.value.title ?? t('importExcel.defaultTitle'))

/** 根据 types 自动生成 el-upload 的 accept 属性 */
const acceptAttr = computed(() => {
  const types = importOptions.value.types
  if (!types || types.length === 0) return ''
  return types.map((type) => (type.startsWith('.') ? type : `.${type}`)).join(',')
})

/** 根据 modes 配置过滤可选模式，默认展示全部 */
const visibleModeOptions = computed(() => {
  const all = getImportModeOptions(t)
  const modes = importOptions.value.modes
  if (!modes || modes.length === 0) {
    return all
  }
  return all.filter((opt) => modes.includes(opt.value))
})

const storeData: ImportExcelDataType = reactive({
  file: undefined as unknown as UploadFile | undefined,
  fileName: undefined,
  fileType: undefined,
  mode: importOptions.value.mode ?? 'auto'
})

const parseFile = (file: File) => {
  const name = file.name
  const tIndex = name.lastIndexOf('.')
  const type = name.substring(tIndex + 1, name.length).toLowerCase()
  const filename = name.substring(0, tIndex)
  return { filename, type }
}

function handleUploadChange(uploadFile: UploadFile) {
  if (!uploadFile.raw) return
  const { filename, type } = parseFile(uploadFile.raw)
  storeData.file = uploadFile
  storeData.fileName = filename
  storeData.fileType = type
}

/** 提交表单 */
const submitForm = async () => {
  if (!storeData.file) {
    message.error(t('importExcel.pleaseUpload'))
    return
  }
  if (!storeData.file.raw) {
    message.error(t('importExcel.fileFormatError'))
    return
  }
  formLoading.value = true
  emits('import', storeData)
}

/** 重置表单 */
const resetForm = () => {
  formLoading.value = false
  storeData.file = undefined as unknown as UploadFile | undefined
  storeData.mode = importOptions.value.mode ?? 'auto'
  uploadRef.value?.clearFiles()
}

/** 文件数超出提示 */
const handleExceed = (): void => {
  message.error(t('importExcel.onlyOneFile'))
}

/** 下载模板操作 */
const importTemplate = () => {
  emits('import-template')
}

function show() {
  dialogVisible.value = true
  resetForm()
}

function hideLoading() {
  formLoading.value = false
}

function close() {
  dialogVisible.value = false
}

defineExpose({ show, close, hideLoading })
</script>
<style lang="scss">
.import_excel_tip {
  .download_link {
    margin: 13px 15px 5px;
    font-size: 12pt;
    vertical-align: baseline;
  }

  .mode_selector {
    display: flex;
    align-items: center;
    margin: 10px 0 5px;
    font-size: 12pt;

    .mode_label {
      width: 120px;
      color: var(--el-text-color-regular);
    }

    .mode_select {
      width: 400px;
    }
  }
}
</style>
