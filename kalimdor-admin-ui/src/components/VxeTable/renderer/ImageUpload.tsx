import { CSSProperties, h } from 'vue'
import { VxeUpload } from 'vxe-pc-ui'
import { VxeUI } from 'vxe-table'
import FileImage from '@/components/UploadFile/src/FileImage.vue'

type RendererParams = {
  row: Record<string, any>
  column: {
    field?: string
    property?: string
    align?: 'left' | 'center' | 'right' | null
  }
  $table?: {
    updateStatus?: (params: any) => void
  }
}

const getField = (params: RendererParams) => params.column.field || params.column.property || ''

const getUploadProps = (renderOpts: { props?: Record<string, any> }, params: RendererParams) => {
  const field = getField(params)
  return {
    ...(renderOpts.props || {}),
    modelValue: field ? params.row?.[field] : undefined
  }
}

const getWrapperStyle = (params: RendererParams): CSSProperties => {
  const justifyContentMap = {
    left: 'flex-start',
    center: 'center',
    right: 'flex-end'
  } as const

  return {
    width: '100%',
    display: 'flex',
    justifyContent: justifyContentMap[params.column.align || 'left']
  }
}

const renderUpload = (
  renderOpts: { props?: Record<string, any> },
  params: RendererParams,
  extraProps: Record<string, any> = {}
) =>
  h(
    'div',
    {
      style: getWrapperStyle(params)
    },
    [
      h(VxeUpload, {
        ...getUploadProps(renderOpts, params),
        ...extraProps
      })
    ]
  )

/** 列表只读：优先展示缩略图，点击预览原图 */
const renderThumbImage = (renderOpts: { props?: Record<string, any> }, params: RendererParams) => {
  const field = getField(params)
  const src = field ? String(params.row?.[field] || '') : ''
  const imageConfig = renderOpts.props?.imageConfig || {}
  const width = imageConfig.width || 40
  const height = imageConfig.height || 40

  return h('div', { style: getWrapperStyle(params) }, [
    h(FileImage, {
      src: String(params.row?.thumbUrl || src || ''),
      previewSrc: src,
      fit: 'cover',
      style: {
        width: `${width}px`,
        height: `${height}px`,
        borderRadius: '4px',
        overflow: 'hidden'
      }
    })
  ])
}

VxeUI.renderer.add('ImageUpload', {
  renderTableDefault(renderOpts, params) {
    return renderThumbImage(renderOpts, params as RendererParams)
  },
  renderTableCell(renderOpts, params) {
    return renderThumbImage(renderOpts, params as RendererParams)
  },
  renderTableEdit(renderOpts, params) {
    const rendererParams = params as RendererParams
    const field = getField(rendererParams)

    return renderUpload(renderOpts, rendererParams, {
      readonly: false,
      autoHiddenButton: false,
      'onUpdate:modelValue': (value: any) => {
        if (!field) return
        rendererParams.row[field] = value
        rendererParams.$table?.updateStatus?.(params)
      }
    })
  }
})
