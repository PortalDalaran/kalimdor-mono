import { CSSProperties, h } from 'vue'
import { VxeUpload } from 'vxe-pc-ui'
import { VxeUI } from 'vxe-table'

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

VxeUI.renderer.add('FileUpload', {
  renderTableDefault(renderOpts, params) {
    return renderUpload(renderOpts, params as RendererParams, { readonly: true })
  },
  renderTableCell(renderOpts, params) {
    return renderUpload(renderOpts, params as RendererParams, { readonly: true })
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
