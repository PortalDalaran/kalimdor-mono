import { VxeTablePropTypes, VxeTableDefines } from 'vxe-table'

export interface CustomEditRules<D = any> extends VxeTablePropTypes.EditRules<D> {
  [field: string]: CustomValidatorRule<D>[]
}
export interface CustomValidatorRule<D = any> extends VxeTableDefines.ValidatorRule<D> {
  precision?: number
  scale?: number
}
