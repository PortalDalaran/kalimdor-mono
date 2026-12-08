<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1000px">
    <el-descriptions
      v-loading="formLoading"
      :border="true"
      :column="2"
      size="large"
      direction="horizontal"
      class="custom_dialog_el_desc"
    >
      <el-descriptions-item
        label="父ID"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.parentId }}
      </el-descriptions-item>
      <el-descriptions-item
        label="简称"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.abbr }}
      </el-descriptions-item>
      <el-descriptions-item
        label="名称"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.name }}
      </el-descriptions-item>
      <el-descriptions-item
        label="编码"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.code }}
      </el-descriptions-item>
      <el-descriptions-item
        label="区号"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.zoneCode }}
      </el-descriptions-item>
      <el-descriptions-item
        label="统计用区划代码"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.statsCode }}
      </el-descriptions-item>
      <el-descriptions-item
        label="城乡分类代码"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.townCode }}
      </el-descriptions-item>
      <el-descriptions-item
        label="邮编"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.postcode }}
      </el-descriptions-item>
      <el-descriptions-item
        label="拼音"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.spell }}
      </el-descriptions-item>
      <el-descriptions-item
        label="首字母"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.initial }}
      </el-descriptions-item>
      <el-descriptions-item
        label="简拼"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.logogram }}
      </el-descriptions-item>
      <el-descriptions-item
        label="英文"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.englishName }}
      </el-descriptions-item>
      <el-descriptions-item
        label="纬度"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.latitude }}
      </el-descriptions-item>
      <el-descriptions-item
        label="经度"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.longitude }}
      </el-descriptions-item>
      <el-descriptions-item
        label="包含子集"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        <dict-tag
          :type="DICT_TYPE.INFRA_BOOLEAN_STRING"
          :value="formData.hasChild"
          v-if="formData.hasChild || formData.hasChild !== undefined"
        />
      </el-descriptions-item>
      <el-descriptions-item
        label="等级"
        label-align="right"
        align="left"
        label-class-name="custom_el_desc_label"
      >
        {{ formData.deep }}
      </el-descriptions-item>
    </el-descriptions>
    <template #footer>
      <el-button @click="dialogVisible = false">关 闭</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import { DICT_TYPE } from '@/utils/dict'
import * as AreaDistrictApi from '@/api/infra/area/district'

const { t } = useI18n() // 国际化

const dialogVisible = ref(false) // 弹窗的是否展示
const dialogTitle = ref('') // 弹窗的标题
const formLoading = ref(false) // 详情数据加载中
const createFormData = (): AreaDistrictApi.AreaDistrictVO => ({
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
const formData = ref<AreaDistrictApi.AreaDistrictVO>(createFormData())

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = `${AreaDistrictApi.entity.name}${t('action.' + type)}`
  formData.value = createFormData()
  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      formData.value = await AreaDistrictApi.detail(id)
      //todo 自定义值转换
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗
</script>
