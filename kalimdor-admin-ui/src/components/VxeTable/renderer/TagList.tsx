import { CSSProperties, h } from 'vue'
import { ElTag } from 'element-plus'
import { VxeUI } from 'vxe-table'

type RendererParams = {
  row: Record<string, any>
  column: {
    field?: string
    property?: string
    align?: 'left' | 'center' | 'right' | null
  }
}

const DISPLAY_COUNT = 3

const getField = (params: RendererParams) => params.column.field || params.column.property || ''

const getTags = (value: unknown): string[] => {
  if (Array.isArray(value)) {
    return value.map((item) => String(item).trim()).filter(Boolean)
  }
  if (typeof value === 'string') {
    return value
      .split(/[，,]/)
      .map((item) => item.trim())
      .filter(Boolean)
  }
  return []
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
    flexWrap: 'wrap',
    gap: '4px',
    alignItems: 'center',
    justifyContent: justifyContentMap[params.column.align || 'left']
  }
}

const renderTag = (label: string, key: string) =>
  h(
    ElTag,
    {
      key,
      type: 'primary',
      round: true
    },
    {
      default: () => label
    }
  )

const renderTagList = (params: RendererParams) => {
  const field = getField(params)
  const tags = getTags(field ? params.row?.[field] : undefined)

  if (!tags.length) {
    return h('span', '--')
  }

  const visibleTags = tags.slice(0, DISPLAY_COUNT)
  const hiddenCount = tags.length - visibleTags.length
  const children = visibleTags.map((tag, index) => renderTag(tag, `${tag}-${index}`))

  if (hiddenCount > 0) {
    children.push(renderTag(`+${hiddenCount}`, 'more'))
  }

  return h(
    'div',
    {
      style: getWrapperStyle(params)
    },
    children
  )
}

VxeUI.renderer.add('TagList', {
  renderTableDefault(_renderOpts, params) {
    return renderTagList(params as RendererParams)
  },
  renderTableCell(_renderOpts, params) {
    return renderTagList(params as RendererParams)
  }
})
