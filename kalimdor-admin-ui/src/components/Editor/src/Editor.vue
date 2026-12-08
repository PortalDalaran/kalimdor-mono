<script lang="ts" setup>
import { PropType } from 'vue'
import { Editor, Toolbar } from '@wangeditor-next/editor-for-vue'
import { i18nChangeLanguage, IDomEditor, IEditorConfig } from '@wangeditor-next/editor'
import { propTypes } from '@/utils/propTypes'
import { isNumber } from '@/utils/is'
import { ElMessage } from 'element-plus'
import { useLocaleStore } from '@/store/modules/locale'
import { useUpload } from '@/components/UploadFile/src/useUpload'
import {
  hydrateEditorHtml,
  resolveEditorInsertUrl,
  toPersistEditorHtml
} from '@/components/Editor/src/editorMediaAccess'
import { useDesign } from '@/hooks/web/useDesign'
import merge from 'lodash-es/merge'

defineOptions({ name: 'Editor' })

const { getPrefixCls } = useDesign()
const prefixCls = getPrefixCls('editor')

type InsertFnType = (url: string, alt: string, href: string) => void

const localeStore = useLocaleStore()

const currentLocale = computed(() => localeStore.getCurrentLocale)

i18nChangeLanguage(unref(currentLocale).lang)

const props = defineProps({
  editorId: propTypes.string.def(''),
  height: propTypes.oneOfType([Number, String]).def('500px'),
  editorConfig: {
    type: Object as PropType<Partial<IEditorConfig>>,
    default: () => undefined
  },
  readonly: propTypes.bool.def(false),
  modelValue: propTypes.string.def(''),
  directory: propTypes.string.def('editor-default')
})

const emit = defineEmits(['change', 'update:modelValue'])

/** 同页多编辑器时避免共用默认 id 互相抢实例 */
const resolvedEditorId = props.editorId || `wangEditor-${Math.random().toString(36).slice(2, 10)}`

// 使用项目的上传方法，实现逐个文件上传
const { httpRequest: imageHttpRequest } = useUpload(`${props.directory}-image`)
const { httpRequest: videoHttpRequest } = useUpload(`${props.directory}-video`)

// 编辑器实例，必须用 shallowRef
const editorRef = shallowRef<IDomEditor>()

const valueHtml = ref('')
/** 避免 display/persist 互相同步时死循环 */
const syncingFromModel = ref(false)
/** 换签完成后再挂载编辑器，避免私有 url 先渲染后图片不重载 */
const editorReady = ref(false)
/** 防止异步 hydrate 乱序覆盖 */
let hydrateSeq = 0

watch(
  () => props.modelValue,
  async (val: string) => {
    const persist = toPersistEditorHtml(val || '')
    // 已是同一份内容且编辑器已就绪则跳过
    if (editorReady.value && toPersistEditorHtml(unref(valueHtml)) === persist) {
      return
    }
    const seq = ++hydrateSeq
    syncingFromModel.value = true
    // 先卸掉旧实例，避免带着失败图片节点
    editorReady.value = false
    const prev = editorRef.value
    editorRef.value = undefined
    try {
      prev?.destroy()
    } catch {
      // 已销毁实例忽略
    }
    await nextTick()
    try {
      const display = persist ? await hydrateEditorHtml(persist) : ''
      if (seq !== hydrateSeq) {
        return
      }
      valueHtml.value = display
      // 用已换签 HTML 再创建编辑器（修复 SPA 点进编辑页图片不显示、F5 却正常）
      editorReady.value = true
    } finally {
      if (seq === hydrateSeq) {
        await nextTick()
        syncingFromModel.value = false
      }
    }
  },
  {
    immediate: true
  }
)

// 写回父组件时只提交稳定 url，不把 accessUrl 入库
watch(
  () => valueHtml.value,
  (val: string) => {
    if (syncingFromModel.value) {
      return
    }
    emit('update:modelValue', toPersistEditorHtml(val))
  }
)
watch(
  () => props.readonly,
  async (val) => {
    // 特殊：等待 editorRef 渲染完成
    if (!editorRef.value) {
      await nextTick()
    }
    if (val) {
      editorRef.value?.disable()
    } else {
      editorRef.value?.enable()
    }
  }
)

const handleCreated = (editor: IDomEditor) => {
  editorRef.value = editor
}

/** 图片上传体积上限，与工具栏 uploadImage.maxFileSize 一致 */
const MAX_IMAGE_SIZE = 10 * 1024 * 1024

/**
 * 从剪贴板取出图片文件（截图、资源管理器复制）
 */
const collectClipboardImages = (event: ClipboardEvent): File[] => {
  const data = event.clipboardData
  if (!data) {
    return []
  }
  const files: File[] = []
  for (const file of Array.from(data.files || [])) {
    if (file.type.startsWith('image/')) {
      files.push(file)
    }
  }
  if (files.length > 0) {
    return files
  }
  for (const item of Array.from(data.items || [])) {
    if (item.kind === 'file' && item.type.startsWith('image/')) {
      const file = item.getAsFile()
      if (file) {
        files.push(file)
      }
    }
  }
  return files
}

/**
 * 上传剪贴板图片并插入编辑器（展示用临时地址，入库时还原稳定 url）
 */
const uploadAndInsertImage = async (editor: IDomEditor, file: File) => {
  if (file.size > MAX_IMAGE_SIZE) {
    ElMessage.error('图片不能超过 10MB')
    return
  }
  try {
    const res = await imageHttpRequest({
      file: file as any,
      onProgress: () => {},
      onSuccess: () => {},
      onError: () => {}
    } as any)
    const { displayUrl, stableUrl } = resolveEditorInsertUrl(
      (res as any).data?.data || (res as any).data
    )
    editor.restoreSelection()
    editor.dangerouslyInsertHtml(`<img src="${displayUrl}" alt="image" data-href="${stableUrl}">`)
  } catch (error: any) {
    ElMessage.error(error.msg || '图片上传失败')
    console.error('Paste upload error:', error)
  }
}

// 编辑器配置
const editorConfig = computed((): IEditorConfig => {
  return merge(
    {
      placeholder: '请输入内容...',
      readOnly: props.readonly,
      customAlert: (s: string, t: string) => {
        switch (t) {
          case 'success':
            ElMessage.success(s)
            break
          case 'info':
            ElMessage.info(s)
            break
          case 'warning':
            ElMessage.warning(s)
            break
          case 'error':
            ElMessage.error(s)
            break
          default:
            ElMessage.info(s)
            break
        }
      },
      autoFocus: false,
      scroll: true,
      EXTEND_CONF: {
        mentionConfig: {
          showModal: () => {},
          hideModal: () => {}
        }
      },
      MENU_CONF: {
        ['uploadImage']: {
          // 单个文件的最大体积限制，默认为 2M
          maxFileSize: 10 * 1024 * 1024,
          // 最多可上传几个文件，默认为 100
          maxNumberOfFiles: 100,
          // 选择文件时的类型限制，默认为 ['image/*'] 。如不想限制，则设置为 []
          allowedFileTypes: ['image/*'],

          // 使用 customUpload 实现逐个文件上传，复用项目的 httpRequest
          async customUpload(file: File, insertFn: InsertFnType) {
            try {
              const res = await imageHttpRequest({
                file: file as any,
                onProgress: () => {},
                onSuccess: () => {},
                onError: () => {}
              } as any)
              // 编辑器内插 accessUrl 预览；写回 v-model 时还原为稳定 url
              const { displayUrl, stableUrl } = resolveEditorInsertUrl(
                (res as any).data?.data || (res as any).data
              )
              insertFn(displayUrl, 'image', stableUrl)
            } catch (error: any) {
              ElMessage.error(error.msg || '图片上传失败')
              console.error('Upload error:', error)
            }
          }
        },
        ['uploadVideo']: {
          // 单个文件的最大体积限制，默认为 10M
          maxFileSize: 1024 * 1024 * 1024,
          // 最多可上传几个文件，默认为 100
          maxNumberOfFiles: 10,
          // 选择文件时的类型限制，默认为 ['video/*'] 。如不想限制，则设置为 []
          allowedFileTypes: ['video/*'],

          // 使用 customUpload 实现逐个文件上传，复用项目的 httpRequest
          async customUpload(file: File, insertFn: InsertFnType) {
            try {
              const res = await videoHttpRequest({
                file: file as any,
                onProgress: () => {},
                onSuccess: () => {},
                onError: () => {}
              } as any)
              const { displayUrl, stableUrl } = resolveEditorInsertUrl(
                (res as any).data?.data || (res as any).data
              )
              insertFn(displayUrl, 'mp4', stableUrl)
            } catch (error: any) {
              ElMessage.error(error.msg || '视频上传失败')
              console.error('Upload error:', error)
            }
          }
        }
      },
      /** Ctrl+V 粘贴图片：走项目上传，不插入 base64 */
      customPaste: (editor: IDomEditor, event: ClipboardEvent) => {
        const imageFiles = collectClipboardImages(event)
        if (imageFiles.length === 0) {
          return true
        }
        event.preventDefault()
        void (async () => {
          for (const file of imageFiles) {
            await uploadAndInsertImage(editor, file)
          }
        })()
        return false
      }
    },
    props.editorConfig || {}
  )
})

const editorStyle = computed(() => {
  return {
    height: isNumber(props.height) ? `${props.height}px` : props.height
  }
})

// 回调函数
const handleChange = (editor: IDomEditor) => {
  emit('change', editor)
}

// 组件销毁时，及时销毁编辑器
onBeforeUnmount(() => {
  const editor = unref(editorRef.value)

  // 销毁，并移除 editor
  editor?.destroy()
})

const getEditorRef = async (): Promise<IDomEditor> => {
  await nextTick()
  return unref(editorRef.value) as IDomEditor
}

defineExpose({
  getEditorRef
})
</script>

<template>
  <div
    :class="[
      prefixCls,
      'z-10 overflow-hidden border-1 border-solid border-[var(--el-border-color)] bg-[var(--el-bg-color)]'
    ]"
  >
    <template v-if="editorReady">
      <!-- 工具栏 -->
      <Toolbar
        :editor="editorRef"
        :editorId="resolvedEditorId"
        class="border-0 b-b-1 border-solid border-[var(--el-border-color)]"
      />
      <!-- 编辑器：仅在换签完成后挂载，确保首屏即为可访问图片地址 -->
      <Editor
        v-model="valueHtml"
        :defaultConfig="editorConfig"
        :editorId="resolvedEditorId"
        :style="editorStyle"
        @on-change="handleChange"
        @on-created="handleCreated"
      />
    </template>
    <div v-else class="editor-hydrate-placeholder" :style="editorStyle">内容加载中...</div>
  </div>
</template>

<style src="@wangeditor-next/editor/dist/css/style.css"></style>

<style lang="scss" scoped>
$prefix-cls: #{$namespace}-editor;

@mixin w-e-theme-vars {
  --w-e-textarea-bg-color: var(--el-bg-color);
  --w-e-textarea-color: var(--el-text-color-primary);
  --w-e-textarea-border-color: var(--el-border-color);
  --w-e-textarea-slight-border-color: var(--el-border-color-lighter);
  --w-e-textarea-slight-color: var(--el-text-color-placeholder);
  --w-e-textarea-slight-bg-color: var(--el-fill-color-light);
  --w-e-textarea-selected-border-color: var(--el-color-primary-light-5);
  --w-e-textarea-handler-bg-color: var(--el-color-primary);
  --w-e-toolbar-color: var(--el-text-color-regular);
  --w-e-toolbar-bg-color: var(--el-bg-color);
  --w-e-toolbar-active-color: var(--el-text-color-primary);
  --w-e-toolbar-active-bg-color: var(--el-fill-color);
  --w-e-toolbar-disabled-color: var(--el-text-color-disabled);
  --w-e-toolbar-border-color: var(--el-border-color-light);
  --w-e-modal-button-bg-color: var(--el-fill-color-light);
  --w-e-modal-button-border-color: var(--el-border-color);
}

.#{$prefix-cls} {
  @include w-e-theme-vars;

  :deep(.w-e-toolbar) {
    background-color: var(--w-e-toolbar-bg-color);
    border-color: var(--w-e-toolbar-border-color);
  }

  :deep(.w-e-text-container) {
    color: var(--w-e-textarea-color);
    background-color: var(--w-e-textarea-bg-color);
  }

  :deep(.w-e-text-placeholder) {
    color: var(--el-text-color-placeholder);
  }

  :deep(.w-e-bar-item button) {
    color: var(--w-e-toolbar-color);

    &:hover {
      color: var(--w-e-toolbar-active-color);
      background-color: var(--w-e-toolbar-active-bg-color);
    }
  }

  :deep(.w-e-text-container [data-slate-editor] pre > code) {
    text-shadow: none;
  }
}
</style>

<!-- 工具栏下拉/弹层挂载在 body，需全局同步主题变量 -->
<style lang="scss">
@mixin w-e-theme-vars-global {
  --w-e-textarea-bg-color: var(--el-bg-color);
  --w-e-textarea-color: var(--el-text-color-primary);
  --w-e-textarea-border-color: var(--el-border-color);
  --w-e-textarea-slight-border-color: var(--el-border-color-lighter);
  --w-e-textarea-slight-color: var(--el-text-color-placeholder);
  --w-e-textarea-slight-bg-color: var(--el-fill-color-light);
  --w-e-textarea-selected-border-color: var(--el-color-primary-light-5);
  --w-e-textarea-handler-bg-color: var(--el-color-primary);
  --w-e-toolbar-color: var(--el-text-color-regular);
  --w-e-toolbar-bg-color: var(--el-bg-color);
  --w-e-toolbar-active-color: var(--el-text-color-primary);
  --w-e-toolbar-active-bg-color: var(--el-fill-color);
  --w-e-toolbar-disabled-color: var(--el-text-color-disabled);
  --w-e-toolbar-border-color: var(--el-border-color-light);
  --w-e-modal-button-bg-color: var(--el-fill-color-light);
  --w-e-modal-button-border-color: var(--el-border-color);
}

.w-e-bar-item-menus-container,
.w-e-panel-container,
.w-e-drop-panel,
.w-e-modal,
.w-e-select-list {
  @include w-e-theme-vars-global;

  color: var(--el-text-color-primary);
  background-color: var(--el-bg-color);
  border-color: var(--el-border-color);
  box-shadow: var(--el-box-shadow-light);
}
</style>
