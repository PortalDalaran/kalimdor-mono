<template>
  <el-image
    v-if="isImage"
    v-bind="$attrs"
    :src="displayUrl"
    :preview-src-list="previewList"
    :fit="fit"
    preview-teleported
    @error="handleError"
  />
  <el-link
    v-else
    :href="displayUrl"
    :underline="false"
    target="_blank"
    type="primary"
    @click.prevent="openFile"
  >
    {{ linkText }}
  </el-link>
</template>

<script lang="ts" setup>
import { useFileUrl } from '@/components/UploadFile/src/useFileUrl'

defineOptions({ name: 'FileImage', inheritAttrs: false })

const props = defineProps({
  /** 稳定 url 或列表已现签地址（preferThumb 时传原图） */
  src: { type: String, default: '' },
  /** 预览大图（默认原图 src；已现签列表可传 mediaUrl） */
  previewSrc: { type: String, default: '' },
  /** 列表展示优先缩略图（fill-access 返回的 thumbAccessUrl） */
  preferThumb: { type: Boolean, default: false },
  /** 临时读地址，来自列表/详情 VO */
  accessUrl: { type: String, default: '' },
  /** HMAC 刷新票 */
  accessTicket: { type: String, default: '' },
  expireAt: { type: Number, default: undefined },
  contentType: { type: String, default: '' },
  fit: { type: String, default: 'cover' },
  preview: { type: Boolean, default: true },
  linkText: { type: String, default: '下载' }
})

const extras = computed(() => ({
  accessUrl: props.accessUrl,
  accessTicket: props.accessTicket,
  expireAt: props.expireAt
}))

/** 展示源：缩略图失败时切到 previewSrc（原图）一次 */
const displaySource = ref('')
watch(
  () => props.src,
  (src) => {
    displaySource.value = src || ''
  },
  { immediate: true }
)

const { displayUrl, onDisplayError } = useFileUrl(displaySource, extras, {
  preferThumb: computed(() => props.preferThumb && displaySource.value === props.src)
})

const handleError = () => {
  if (props.previewSrc && displaySource.value !== props.previewSrc) {
    displaySource.value = props.previewSrc
    return
  }
  onDisplayError()
}

/** 仅当预览地址与展示源不同才另开现签，避免列表每张图打两次 fill-access */
const needSeparatePreview = computed(() => {
  return props.preview && !!props.previewSrc && props.previewSrc !== props.src
})

const previewSource = computed(() => (needSeparatePreview.value ? props.previewSrc : ''))
const { displayUrl: previewDisplayUrl } = useFileUrl(previewSource, extras)

const previewList = computed(() => {
  if (!props.preview) {
    return undefined
  }
  const url = needSeparatePreview.value
    ? previewDisplayUrl.value || displayUrl.value
    : displayUrl.value
  return url ? [url] : undefined
})

/** 未传 contentType 时按图片展示（详情封面/头像不会带 MIME） */
const isImage = computed(() => {
  const type = (props.contentType || '').toLowerCase()
  return !type || type.includes('image')
})

/** 非图片用新窗口打开临时地址 */
const openFile = () => {
  if (displayUrl.value) {
    window.open(displayUrl.value, '_blank')
  }
}
</script>
