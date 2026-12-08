<template>
  <div class="upload-box">
    <el-upload
      v-model:file-list="fileList"
      :accept="fileType.join(',')"
      :action="uploadUrl"
      :before-upload="beforeUpload"
      :class="['upload', drag ? 'no-border' : '']"
      :disabled="disabled"
      :drag="drag"
      :http-request="httpRequest"
      :limit="limit"
      :multiple="true"
      :on-error="uploadError"
      :on-exceed="handleExceed"
      :on-success="uploadSuccess"
      list-type="picture-card"
    >
      <div class="upload-empty">
        <slot name="empty">
          <Icon icon="ep:plus" />
          <!-- <span>请上传图片</span> -->
        </slot>
      </div>
      <template #file="{ file }">
        <img :src="file.url" class="upload-image" />
        <div class="upload-handle" @click.stop>
          <div
            class="handle-icon"
            @click="imagePreview(getCachedAccessUrl(getStableUrl(file as AccessUploadFile)))"
          >
            <Icon icon="ep:zoom-in" />
            <span>查看</span>
          </div>
          <div v-if="!disabled" class="handle-icon" @click="handleRemove(file)">
            <Icon icon="ep:delete" />
            <span>删除</span>
          </div>
        </div>
      </template>
    </el-upload>
    <div class="el-upload__tip">
      <slot name="tip"></slot>
    </div>
  </div>
</template>
<script lang="ts" setup>
import type { UploadFile, UploadProps, UploadUserFile } from 'element-plus'
import { ElNotification } from 'element-plus'
import { createImageViewer } from '@/components/ImageViewer'

import { propTypes } from '@/utils/propTypes'
import { useUpload } from '@/components/UploadFile/src/useUpload'
import { parseUploadResult, stripUrlQuery } from '@/components/UploadFile/src/fileAccess'
import {
  getCachedAccessUrl,
  getCachedFileAccess,
  hydrateFileAccess,
  putFileAccessCache
} from '@/components/UploadFile/src/useFileUrl'

defineOptions({ name: 'UploadImgs' })

const message = useMessage() // 消息弹窗
// 查看图片
const imagePreview = (imgUrl: string) => {
  createImageViewer({
    zIndex: 9999999,
    urlList: [imgUrl]
  })
}

type FileTypes =
  | 'image/apng'
  | 'image/bmp'
  | 'image/gif'
  | 'image/jpeg'
  | 'image/pjpeg'
  | 'image/png'
  | 'image/svg+xml'
  | 'image/tiff'
  | 'image/webp'
  | 'image/x-icon'

const props = defineProps({
  modelValue: propTypes.oneOfType<string | string[]>([String, Array<String>]).isRequired,
  drag: propTypes.bool.def(true), // 是否支持拖拽上传 ==> 非必传（默认为 true）
  disabled: propTypes.bool.def(false), // 是否禁用上传组件 ==> 非必传（默认为 false）
  limit: propTypes.number.def(5), // 最大图片上传数 ==> 非必传（默认为 5张）
  fileSize: propTypes.number.def(5), // 图片大小限制 ==> 非必传（默认为 5M）
  fileType: propTypes.array.def(['image/jpeg', 'image/png', 'image/gif']), // 图片类型限制 ==> 非必传（默认为 ["image/jpeg", "image/png", "image/gif"]）
  height: propTypes.string.def('150px'), // 组件高度 ==> 非必传（默认为 150px）
  width: propTypes.string.def('150px'), // 组件宽度 ==> 非必传（默认为 150px）
  borderradius: propTypes.string.def('8px'), // 组件边框圆角 ==> 非必传（默认为 8px）
  directory: propTypes.string.def(undefined) // 上传目录 ==> 非必传（默认为 undefined）
})

const { uploadUrl, httpRequest } = useUpload(props.directory)

const fileList = ref<UploadUserFile[]>([])
const uploadNumber = ref<number>(0)
/** 回显现签序号，避免并发 watch 覆盖较新结果 */
let hydrateSeq = 0
/**
 * @description 文件上传之前判断
 * @param rawFile 上传的文件
 * */
const beforeUpload: UploadProps['beforeUpload'] = (rawFile) => {
  const imgSize = rawFile.size / 1024 / 1024 < props.fileSize
  const imgType = props.fileType
  const isValidType = imgType.includes(rawFile.type as FileTypes)
  const isValidSize = imgSize

  if (!isValidType)
    ElNotification({
      title: '温馨提示',
      message: '上传图片不符合所需的格式！',
      type: 'warning'
    })
  if (!isValidSize)
    ElNotification({
      title: '温馨提示',
      message: `上传图片大小不能超过 ${props.fileSize}M！`,
      type: 'warning'
    })

  // 只有在验证通过后才增加计数器
  if (isValidType && isValidSize) {
    uploadNumber.value++
  }

  return isValidType && isValidSize
}

// 图片上传成功
interface UploadEmits {
  (e: 'update:modelValue', value: string[]): void
}

const emit = defineEmits<UploadEmits>()

/** 列表项上挂稳定 url / 缩略图 / 原始文件名，file.url 用于展示 */
type AccessUploadFile = UploadUserFile & {
  stableUrl?: string
  stableThumbUrl?: string
  originalName?: string
}

/** 批量建档用的已上传图片（稳定地址 + 缩略图 + 原始文件名） */
export type UploadedImageItem = {
  url: string
  thumbUrl?: string
  name: string
}

const getStableUrl = (file: AccessUploadFile) => file.stableUrl || stripUrlQuery(file.url || '')

/** 优先保留用户选择时的原始文件名，避免被 OSS 对象名覆盖 */
const resolveOriginalName = (file?: UploadFile, fallback?: string) => {
  const rawName = file?.name || file?.raw?.name || fallback || ''
  if (rawName && !rawName.startsWith('blob:') && !rawName.startsWith('data:')) {
    return rawName
  }
  return fallback || ''
}

/**
 * 上传成功：按 uid 原地替换 Element Plus 预置的 blob 预览，避免再 push 一张导致显示两张
 */
const uploadSuccess: UploadProps['onSuccess'] = (res: any, uploadFile: UploadFile): void => {
  message.success('上传成功')
  const parsed = parseUploadResult(res?.data ?? res)
  if (parsed.url) {
    putFileAccessCache(parsed)
  }
  const ossName = parsed.url ? parsed.url.substring(parsed.url.lastIndexOf('/') + 1) : ''
  const index = fileList.value.findIndex(
    (item) => item.uid === uploadFile?.uid || item.uid === uploadFile?.raw?.uid
  )
  if (index > -1) {
    const current = fileList.value[index] as AccessUploadFile
    const originalName = resolveOriginalName(uploadFile, current.originalName || current.name)
    current.url = parsed.thumbAccessUrl || parsed.accessUrl || parsed.url
    current.stableUrl = parsed.url
    current.stableThumbUrl = parsed.thumbUrl
    current.originalName = originalName || ossName
    current.status = 'success'
    current.name = current.originalName || ossName || current.name
  } else if (parsed.url) {
    const originalName = resolveOriginalName(uploadFile, ossName)
    fileList.value.push({
      name: originalName || ossName,
      originalName: originalName || ossName,
      url: parsed.thumbAccessUrl || parsed.accessUrl || parsed.url,
      stableUrl: parsed.url,
      stableThumbUrl: parsed.thumbUrl,
      uid: uploadFile?.uid,
      status: 'success'
    } as AccessUploadFile)
  }
  uploadNumber.value = Math.max(0, uploadNumber.value - 1)
  if (uploadNumber.value === 0) {
    emitUpdateModelValue()
  }
}

// 回显稳定 url：先现签，file.url 用临时读地址
watch(
  () => props.modelValue,
  async (val: string | string[]) => {
    const seq = ++hydrateSeq
    if (!val || (Array.isArray(val) && val.length === 0)) {
      fileList.value = []
      return
    }
    // 上传进行中不重建列表，避免把 blob 预览冲掉或叠一张
    const hasInFlight = fileList.value.some(
      (item) => item.status === 'uploading' || item.status === 'ready'
    )
    if (hasInFlight) {
      return
    }

    const urls = (Array.isArray(val) ? val : [val]).filter(Boolean)
    const currentStable = fileList.value
      .map((file) => getStableUrl(file as AccessUploadFile))
      .filter((url) => url && !url.startsWith('blob:') && !url.startsWith('data:'))
    if (
      urls.length === currentStable.length &&
      urls.every((url, i) => stripUrlQuery(url) === stripUrlQuery(currentStable[i]))
    ) {
      return
    }
    await hydrateFileAccess(urls)
    if (seq !== hydrateSeq) {
      return
    }
    fileList.value = urls.map((url) => ({
      name: url.substring(url.lastIndexOf('/') + 1),
      url: getCachedAccessUrl(url, true),
      stableUrl: stripUrlQuery(url)
    }))
  },
  { immediate: true, deep: true }
)
/** 回写稳定 url 列表，过滤 blob 预览地址并去重 */
const emitUpdateModelValue = () => {
  const result: string[] = [
    ...new Set(
      fileList.value
        .map((file) => getStableUrl(file as AccessUploadFile))
        .filter((url) => url && !url.startsWith('blob:') && !url.startsWith('data:'))
    )
  ]
  emit('update:modelValue', result)
}
// 删除图片
const handleRemove = (uploadFile: UploadFile) => {
  fileList.value = fileList.value.filter(
    (item) =>
      item.uid !== uploadFile.uid && (item.url !== uploadFile.url || item.name !== uploadFile.name)
  )
  emitUpdateModelValue()
}

// 图片上传错误提示
const uploadError = () => {
  ElNotification({
    title: '温馨提示',
    message: '图片上传失败，请您重新上传！',
    type: 'error'
  })
  // 上传失败时减少计数器，避免后续上传被阻塞
  uploadNumber.value = Math.max(0, uploadNumber.value - 1)
}

// 文件数超出提示
const handleExceed = () => {
  ElNotification({
    title: '温馨提示',
    message: `当前最多只能上传 ${props.limit} 张图片，请移除后上传！`,
    type: 'warning'
  })
}

/** 是否仍有文件排队或上传中，批量保存前需等待 */
const isUploading = () =>
  uploadNumber.value > 0 ||
  fileList.value.some((item) => item.status === 'uploading' || item.status === 'ready')

/** 已成功上传的图片列表（稳定 url / 缩略图 / 原始文件名） */
const getUploadedItems = (): UploadedImageItem[] => {
  const items: UploadedImageItem[] = []
  fileList.value.forEach((file) => {
    const item = file as AccessUploadFile
    const url = getStableUrl(item)
    if (!url || url.startsWith('blob:') || url.startsWith('data:')) {
      return
    }
    if (item.status && item.status !== 'success') {
      return
    }
    items.push({
      url,
      thumbUrl: item.stableThumbUrl || getCachedFileAccess(url)?.thumbUrl,
      name: item.originalName || item.name || ''
    })
  })
  return items
}

defineExpose({ isUploading, getUploadedItems })
</script>

<style lang="scss" scoped>
.is-error {
  .upload {
    :deep(.el-upload--picture-card),
    :deep(.el-upload-dragger) {
      border: 1px dashed var(--el-color-danger) !important;

      &:hover {
        border-color: var(--el-color-primary) !important;
      }
    }
  }
}

:deep(.disabled) {
  .el-upload--picture-card,
  .el-upload-dragger {
    cursor: not-allowed;
    background: var(--el-disabled-bg-color) !important;
    border: 1px dashed var(--el-border-color-darker);

    &:hover {
      border-color: var(--el-border-color-darker) !important;
    }
  }
}

.upload-box {
  .no-border {
    :deep(.el-upload--picture-card) {
      border: none !important;
    }
  }

  :deep(.upload) {
    .el-upload-dragger {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 100%;
      height: 100%;
      padding: 0;
      overflow: hidden;
      border: 1px dashed var(--el-border-color-darker);
      border-radius: v-bind(borderradius);

      &:hover {
        border: 1px dashed var(--el-color-primary);
      }
    }

    .el-upload-dragger.is-dragover {
      background-color: var(--el-color-primary-light-9);
      border: 2px dashed var(--el-color-primary) !important;
    }

    .el-upload-list__item,
    .el-upload--picture-card {
      width: v-bind(width);
      height: v-bind(height);
      background-color: transparent;
      border-radius: v-bind(borderradius);
    }

    .upload-image {
      width: 100%;
      height: 100%;
      object-fit: contain;
    }

    .upload-handle {
      position: absolute;
      top: 0;
      right: 0;
      display: flex;
      width: 100%;
      height: 100%;
      cursor: pointer;
      background: rgb(0 0 0 / 60%);
      opacity: 0;
      box-sizing: border-box;
      transition: var(--el-transition-duration-fast);
      align-items: center;
      justify-content: center;

      .handle-icon {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 0 6%;
        color: aliceblue;

        .el-icon {
          margin-bottom: 15%;
          font-size: 140%;
        }

        span {
          font-size: 100%;
        }
      }
    }

    .el-upload-list__item {
      &:hover {
        .upload-handle {
          opacity: 1;
        }
      }
    }

    .upload-empty {
      display: flex;
      flex-direction: column;
      align-items: center;
      font-size: 12px;
      line-height: 30px;
      color: var(--el-color-info);

      .el-icon {
        font-size: 28px;
        color: var(--el-text-color-secondary);
      }
    }
  }

  .el-upload__tip {
    line-height: 15px;
    text-align: center;
  }
}
</style>
