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
          <el-form-item label="父ID" prop="parentId">
            <el-input v-model="formData.parentId" placeholder="请输入父ID" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="简称" prop="abbr">
            <el-input v-model="formData.abbr" placeholder="请输入简称" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="名称" prop="name">
            <el-input v-model="formData.name" placeholder="请输入名称" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="编码" prop="code">
            <el-input v-model="formData.code" placeholder="请输入编码" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="区号" prop="zoneCode">
            <el-input v-model="formData.zoneCode" placeholder="请输入区号" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="统计用区划代码" prop="statsCode">
            <el-input v-model="formData.statsCode" placeholder="请输入统计用区划代码" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="城乡分类代码" prop="townCode">
            <el-input v-model="formData.townCode" placeholder="请输入城乡分类代码" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮编" prop="postcode">
            <el-input v-model="formData.postcode" placeholder="请输入邮编" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="拼音" prop="spell">
            <el-input v-model="formData.spell" placeholder="请输入拼音" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="首字母" prop="initial">
            <el-input v-model="formData.initial" placeholder="请输入首字母" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="简拼" prop="logogram">
            <el-input v-model="formData.logogram" placeholder="请输入简拼" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="英文" prop="englishName">
            <el-input v-model="formData.englishName" placeholder="请输入英文" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="纬度" prop="latitude">
            <el-input v-model="formData.latitude" placeholder="请输入纬度" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="经度" prop="longitude">
            <el-input v-model="formData.longitude" placeholder="请输入经度" clearable />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="包含子集" prop="hasChild">
            <el-radio-group v-model="formData.hasChild">
              <el-radio-button
                v-for="dict in getBoolDictOptions(DICT_TYPE.INFRA_BOOLEAN_STRING)"
                :key="dict.value"
                :label="dict.value"
              >
                {{ dict.label }}
              </el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="等级" prop="deep">
            <el-input v-model="formData.deep" placeholder="请输入等级" clearable />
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
import { DICT_TYPE, getBoolDictOptions } from '@/utils/dict'
import * as FormRuleUtils from '@/utils/formRules'
import * as AreaDistrictApi from '@/api/infra/area/district'
const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

const dialogVisible = ref(false) // 弹窗的是否展示
const dialogTitle = ref('') // 弹窗的标题
const formLoading = ref(false) // 表单的加载中：1）修改时的数据加载；2）提交的按钮禁用
const formType = ref('') // 表单的类型：create - 新增；update - 修改
const formData = ref<AreaDistrictApi.AreaDistrictVO>({
  id: undefined,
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
  deep: undefined
})

const formRules = reactive<
  Record<string, FormRuleUtils.XFormItemRule | FormRuleUtils.XFormItemRule[]>
>({
  abbr: [{ max: 255, message: '简称长度不能超过255', trigger: 'blur' }],
  name: [{ max: 50, message: '名称长度不能超过50', trigger: 'blur' }],
  code: [{ max: 20, message: '编码长度不能超过20', trigger: 'blur' }],
  zoneCode: [{ max: 255, message: '区号长度不能超过255', trigger: 'blur' }],
  statsCode: [{ max: 255, message: '统计用区划代码长度不能超过255', trigger: 'blur' }],
  townCode: [{ max: 255, message: '城乡分类代码长度不能超过255', trigger: 'blur' }],
  postcode: [{ max: 255, message: '邮编长度不能超过255', trigger: 'blur' }],
  spell: [{ max: 255, message: '拼音长度不能超过255', trigger: 'blur' }],
  initial: [{ max: 255, message: '首字母长度不能超过255', trigger: 'blur' }],
  logogram: [{ max: 255, message: '简拼长度不能超过255', trigger: 'blur' }],
  englishName: [{ max: 255, message: '英文长度不能超过255', trigger: 'blur' }],
  hasChild: [{ required: true, message: '包含子集不能为空', trigger: 'blur' }]
})
const formRef = ref() // 表单 Ref

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = `${AreaDistrictApi.entity.name}${t('action.' + type)}`
  formType.value = type
  resetForm()
  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      formData.value = await AreaDistrictApi.detail(id)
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
    const data = formData.value as unknown as AreaDistrictApi.AreaDistrictVO
    if (formType.value === 'create') {
      await AreaDistrictApi.create(data)
      message.success(t('common.createSuccess'))
    } else {
      await AreaDistrictApi.update(data)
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
    deep: undefined
  }
  formRef.value?.resetFields()
}
</script>
