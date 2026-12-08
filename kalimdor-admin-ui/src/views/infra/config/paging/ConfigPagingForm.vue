<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1000px" :close-on-click-modal="false">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="150px"
      v-loading="formLoading"
      class="kalimdor_dialog_el_form"
      size="large"
    >
      <el-row>
        <el-col :span="12">
          <el-form-item label="用户昵称" prop="userNickname">
            <el-input v-model="formData.userNickname" placeholder="请输入用户昵称" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="类型" prop="type">
            <el-select v-model="formData.type" placeholder="请选择类型" clearable>
              <el-option
                v-for="dict in getIntDictOptions(DICT_TYPE.INFRA_CONFIG_PAGING_TYPE)"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="实体名称" prop="modelName">
            <el-input v-model="formData.modelName" placeholder="请输入实体名称" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="实体编码" prop="modelCode">
            <el-input v-model="formData.modelCode" placeholder="请输入实体编码" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="配置JSON" prop="configData">
            <el-input v-model="formData.configData" type="textarea" placeholder="请输入配置JSON" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import * as FormRuleUtils from '@/utils/formRules'
import * as ConfigPagingApi from '@/api/infra/config/paging'
const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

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

const formRules = reactive<
  Record<string, FormRuleUtils.XFormItemRule | FormRuleUtils.XFormItemRule[]>
>({
  modelName: [{ required: true, message: '实体名称不能为空', trigger: 'blur' }],
  modelCode: [{ required: true, message: '实体编码不能为空', trigger: 'blur' }],
  type: [{ required: true, message: '类型不能为空', trigger: 'change' }]
})
const formRef = ref() // 表单 Ref

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = `${ConfigPagingApi.entity.name}${t('action.' + type)}`
  formType.value = type
  resetForm()
  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      formData.value = await ConfigPagingApi.detail(id)
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/** 提交表单 */
const emit = defineEmits(['success']) // 定义 success 事件，用于操作成功后的回调
const submitForm = async () => {
  // 校验表单
  if (!formRef.value) return
  const valid = await handleFormValid()
  if (!valid) return
  // 提交请求
  formLoading.value = true
  try {
    const data = formData.value as unknown as ConfigPagingApi.ConfigPagingVO
    if (formType.value === 'create') {
      await ConfigPagingApi.create(data)
      message.success(t('common.createSuccess'))
    } else {
      await ConfigPagingApi.update(data)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    // 发送操作成功的事件
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/** 验证表单 */
const handleFormValid = async () => {
  let valid = true
  await formRef.value
    .validate()
    .then(() => {
      valid = true
    })
    .catch((err) => {
      if (typeof err === 'object' && err !== null) {
        const errKeys = Object.keys(err)
        if (Array.isArray(errKeys) && errKeys.length > 0) {
          formRef.value.scrollToField(errKeys[0])
        }
      }
      valid = false
    })
  return valid
}

/** 重置表单 */
const resetForm = () => {
  formData.value = {
    id: undefined,
    userId: undefined,
    userNickname: undefined,
    modelName: undefined,
    modelCode: undefined,
    type: undefined,
    configData: undefined
  }
  formRef.value?.resetFields()
}
</script>
