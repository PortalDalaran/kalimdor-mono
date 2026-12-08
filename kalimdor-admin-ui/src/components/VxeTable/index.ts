import { VxeHandleCode, LOCKED_FIELDS } from './src/VxeTableConstants'
import { defaultGridOptions, assembleQueryParams } from './src/VxeTableConfig'
import type { CustomEditRules, CustomValidatorRule } from './src/Types'

// 全局注册自定义 renderer（如 FilterDict）
import './renderer'

export {
  VxeHandleCode,
  LOCKED_FIELDS,
  defaultGridOptions,
  assembleQueryParams,
  type CustomEditRules,
  type CustomValidatorRule
}
