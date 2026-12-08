export const VxeHandleCode = {
  TABLE_EDIT: 'CODE_TABLE_EDIT', // 未处理
  SEARCH: 'CODE_SEARCH', // 已处理
  IMPORT: 'CODE_IMPORT', // 已忽略
  EXPORT: 'CODE_EXPORT',
  PRINT: 'CODE_PRINT',
  REFRESH: 'CODE_REFRESH',
  ZOOM: 'CODE_ZOOM',
  CONFIG_COLUMN: 'CODE_CONFIG_COLUMN',
  DELETE: 'CODE_DELETE',
  CALC: 'CODE_CALC',
  PROCESS: 'CODE_PROCESS',
  REMOVE_ROW: 'REMOVE_ROW',
  TABLE_INSERT: 'CODE_TABLE_INSERT',
  TABLE_SAVE: 'TABLE_SAVE',
  POP_INSERT: 'CODE_POP_INSERT',
  POP_EDIT: 'POP_EDIT',
  POP_AUDIT: 'POP_AUDIT',
  POP_REVISE: 'POP_REVISE',
  POP_INFO: 'POP_INFO',
  PAGE_INSERT: 'CODE_PAGE_INSERT',
  PAGE_EDIT: 'PAGE_EDIT',
  PAGE_INFO: 'PAGE_INFO',
  PAGE_AUDIT: 'PAGE_AUDIT',
  PAGE_ITEM: 'PAGE_ITEM'
}

/**
 * vxe-grid 中不可被列设置/列拖拽改变的"辅助列"字段。
 * 这些列是由表格框架约定的（多选 / 序号 / 操作列），不能被用户自定义隐藏或拖动。
 */
export const LOCKED_FIELDS: string[] = ['op_checkbox', 'op_seq', 'op_operate']
