import { FormItemRule } from 'element-plus'
import * as RegexUtils from './regexUtils'

const { t } = useI18n()

// 必填项
export const required = {
  required: true,
  message: t('common.required')
}

export interface XFormItemRule extends FormItemRule {
  precision?: number //当验证类型为validateDecimal时，需要设置精度和长度
  scale?: number
}

/**
 * precision 长度
 * scale 精度
 * 长度和精度必须设置，对应数据库，比如 decimal(8,2) precision=8 scale=2
 * @param rule  precision
 * @param value
 * @param callback
 */
export const validateDecimal = (rule: any, value: any, callback: any) => {
  if (value === undefined || value === null || value === '') {
    callback()
  } else {
    const reg = new RegExp(
      `^[1-9]\\d{0,${rule.precision - rule.scale - 1}}(\\.\\d{1,${rule.scale}})?$|^0(\\.\\d{1,${rule.scale}})?$`
    )
    if (reg.test(value)) {
      callback()
    } else {
      callback(new Error(rule.message))
    }
  }
}

export const validateMobile = (rule: any, value: any, callback: any) => {
  if (value === undefined || value === null || value === '') {
    callback()
  } else {
    const reg = new RegExp(RegexUtils.MOBILE)
    if (reg.test(String(value).trim())) {
      callback()
    } else {
      callback(new Error(rule.message))
    }
  }
}

export const validateMobileOrTel = (rule: any, value: any, callback: any) => {
  if (value === undefined || value === null || value === '') {
    callback()
  } else {
    const val = String(value).trim()
    const mobileReg = new RegExp(RegexUtils.MOBILE)
    const telReg = new RegExp(RegexUtils.TEL)
    if (mobileReg.test(val) || telReg.test(val)) {
      callback()
    } else {
      callback(new Error(rule.message))
    }
  }
}

/**
 * 验证正整数
 * @param rule
 * @param value
 * @param callback
 */
export const validateInteger = (rule: any, value: any, callback: any) => {
  if (value === undefined || value === null || value === '') {
    callback()
  } else {
    //正数或者0
    // const reg = new RegExp(RegexUtils.Z_INDEX)
    const reg = /^(0|[1-9]\d*)$/
    console.log(value, reg.test(value))
    if (reg.test(value)) {
      callback()
    } else {
      callback(new Error(rule.message))
    }
  }
}
