import { reactive } from 'vue'
import { VxeUploadProps } from 'vxe-pc-ui'
import { VxeColumnPropTypes } from 'vxe-table'
import * as FileApi from '@/api/infra/file'
import { parseUploadResult } from '@/components/UploadFile/src/fileAccess'

type VxeImageRender = VxeColumnPropTypes.CellRender<any, VxeUploadProps> &
  VxeColumnPropTypes.EditRender<any, VxeUploadProps>

type VxeFileRender = VxeColumnPropTypes.CellRender<any, VxeUploadProps> &
  VxeColumnPropTypes.EditRender<any, VxeUploadProps>

const uploadMethod: VxeUploadProps['uploadMethod'] = async ({ file }) => {
  let fileUrl = ''
  await FileApi.updateFile({ file }).then((res) => {
    fileUrl = parseUploadResult(res.data).url
  })
  return { url: fileUrl }
}

const defaultImageCellRenderProps: VxeUploadProps = {
  mode: 'image',
  urlMode: true,
  singleMode: true,
  multiple: false,
  readonly: true,
  showButtonText: false,
  dragSort: true,
  autoHiddenButton: true,
  progressText: '{percent}%',
  moreConfig: {
    maxCount: 1,
    layout: 'horizontal'
  },
  imageConfig: {
    width: 40,
    height: 40
  },
  uploadMethod
}

const defaultFileCellRenderProps: VxeUploadProps = {
  urlMode: true,
  singleMode: true,
  multiple: false,
  readonly: true,
  showButtonText: false,
  autoHiddenButton: true,
  progressText: '{percent}%',
  showDownloadButton: true,
  moreConfig: {
    maxCount: 1,
    layout: 'horizontal'
  },
  uploadMethod
}

export const createImageCellRender = (props: Partial<VxeUploadProps> = {}): VxeImageRender =>
  reactive({
    // 通过自定义 renderer 同时处理默认显示和编辑显示，避免列上 cellRender / editRender 冲突。
    name: 'ImageUpload',
    props: {
      ...defaultImageCellRenderProps,
      ...props,
      moreConfig: {
        ...defaultImageCellRenderProps.moreConfig,
        ...props.moreConfig
      },
      imageConfig: {
        ...defaultImageCellRenderProps.imageConfig,
        ...props.imageConfig
      }
    }
  })

export const createFileCellRender = (props: Partial<VxeUploadProps> = {}): VxeFileRender =>
  reactive({
    name: 'FileUpload',
    props: {
      ...defaultFileCellRenderProps,
      ...props,
      moreConfig: {
        ...defaultFileCellRenderProps.moreConfig,
        ...props.moreConfig
      }
    }
  })

export const imageCellRender = createImageCellRender()
export const fileCellRender = createFileCellRender()
