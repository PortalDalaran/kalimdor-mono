import { beforeEach, describe, expect, it, vi } from 'vitest'

// dict.ts 顶层 useDictStoreWithOut() 依赖 Pinia / 网络字典接口，这里换成内存字典
const { dictData } = vi.hoisted(() => ({ dictData: {} as Record<string, any[]> }))
vi.mock('@/store/modules/dict', () => ({
  useDictStoreWithOut: () => ({
    getDictByType: (type: string) => dictData[type]
  })
}))

import {
  DICT_TYPE,
  getBoolDictOptions,
  getDictLabel,
  getDictObj,
  getDictOptions,
  getIntDictOptions,
  getStrDictOptions
} from '@/utils/dict'

beforeEach(() => {
  for (const key of Object.keys(dictData)) {
    delete dictData[key]
  }
  dictData['common_status'] = [
    { dictType: 'common_status', label: '开启', value: '1', colorType: 'success', cssClass: '' },
    { dictType: 'common_status', label: '关闭', value: '0', colorType: 'danger', cssClass: '' },
    { dictType: 'common_status', label: '为真', value: 'true', colorType: '', cssClass: '' }
  ]
})

describe('utils/dict getDictOptions', () => {
  it('should_return_options_for_known_type', () => {
    expect(getDictOptions('common_status')).toHaveLength(3)
    expect(getDictOptions('common_status')[0].label).toBe('开启')
  })

  it('should_return_empty_array_for_unknown_type', () => {
    expect(getDictOptions('not_exist')).toEqual([])
  })
})

describe('utils/dict 类型转换', () => {
  it('should_parse_value_to_int', () => {
    const options = getIntDictOptions('common_status')
    expect(options[0].value).toBe(1)
    expect(options[1].value).toBe(0)
    expect(options[0].label).toBe('开启')
  })

  it('should_convert_value_to_string', () => {
    const options = getStrDictOptions('common_status')
    expect(options[0].value).toBe('1')
    expect(typeof options[2].value).toBe('string')
  })

  it('should_convert_only_literal_true_to_boolean_true', () => {
    const options = getBoolDictOptions('common_status')
    expect(options[0].value).toBe(false)
    expect(options[2].value).toBe(true)
  })

  it('should_return_empty_arrays_for_unknown_type', () => {
    expect(getIntDictOptions('nope')).toEqual([])
    expect(getStrDictOptions('nope')).toEqual([])
    expect(getBoolDictOptions('nope')).toEqual([])
  })
})

describe('utils/dict 查询', () => {
  it('should_find_dict_obj_by_stringified_value', () => {
    expect(getDictObj('common_status', 1)?.label).toBe('开启')
    expect(getDictObj('common_status', 'true')?.label).toBe('为真')
  })

  it('should_return_undefined_when_value_not_found', () => {
    expect(getDictObj('common_status', 999)).toBeUndefined()
    expect(getDictObj('nope', 1)).toBeUndefined()
  })

  it('should_return_label_for_matching_value', () => {
    expect(getDictLabel('common_status', 0)).toBe('关闭')
  })

  it('should_return_empty_label_when_not_found', () => {
    expect(getDictLabel('common_status', 999)).toBe('')
    expect(getDictLabel('nope', 1)).toBe('')
  })
})

describe('utils/dict 枚举', () => {
  it('should_expose_stable_dict_type_keys', () => {
    expect(DICT_TYPE.USER_TYPE).toBe('user_type')
    expect(DICT_TYPE.COMMON_STATUS).toBe('common_status')
    expect(DICT_TYPE.SYSTEM_USER_SEX).toBe('system_user_sex')
  })
})
