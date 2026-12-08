import { UploadFile } from 'element-plus'

/** 导入模式联合类型 */
export type ImportMode = 'auto' | 'insert' | 'override'

export interface ImportExcelOptions {
  /** 允许上传的文件类型 */
  types?: string[]
  /** 可选的导入模式列表（为空则展示全部三种） */
  modes?: ImportMode[]
  /** 默认导入模式 */
  mode?: ImportMode
  /** 弹窗标题 */
  title?: string
}

export interface ImportExcelDataType {
  file?: UploadFile
  fileName?: string
  fileType?: string
  /** 导入模式 */
  mode?: ImportMode
}

export const defaultOptions: ImportExcelOptions = {
  /** 允许上传的文件类型 */
  types: ['xlsx', 'xls'],
  /** 默认插入模式 */
  mode: 'auto'
}

/** 默认弹窗标题国际化 key */
export const DEFAULT_TITLE_KEY = 'importExcel.defaultTitle'

/** 可选的导入模式列表（懒加载，避免在模块加载阶段读取 i18n） */
export const getImportModeOptions = (
  translate: (key: string) => string
): Array<{ label: string; value: ImportMode }> => [
  { label: translate('importExcel.mode.auto'), value: 'auto' },
  { label: translate('importExcel.mode.insert'), value: 'insert' },
  { label: translate('importExcel.mode.override'), value: 'override' }
]
