import { describe, expect, it, vi } from 'vitest'
import {
  is,
  isDef,
  isUnDef,
  isObject,
  isEmpty,
  isDate,
  isNull,
  isNullAndUnDef,
  isNullOrUnDef,
  isNumber,
  isPromise,
  isString,
  isFunction,
  isBoolean,
  isRegExp,
  isArray,
  isWindow,
  isElement,
  isMap,
  isServer,
  isClient,
  isUrl,
  isDark,
  isImgPath,
  isEmptyVal
} from '@/utils/is'

describe('is / 基础 Object.prototype.toString 判定', () => {
  const toStringCases: Array<[unknown, string, boolean]> = [
    [1, 'Number', true],
    ['a', 'String', true],
    [null, 'Null', true],
    [[], 'Array', true],
    [new Date(), 'Date', true],
    [1, 'String', false]
  ]
  it.each(toStringCases)('should_resolve_%s_as_%s_to_%s', (val, type, expected) => {
    expect(is(val, type)).toBe(expected)
  })
})

describe('isDef / isUnDef / isNull 家族', () => {
  it('should_treat_only_undefined_as_undef', () => {
    expect(isDef(undefined)).toBe(false)
    expect(isDef(null)).toBe(true)
    expect(isDef(0)).toBe(true)
    expect(isUnDef(undefined)).toBe(true)
    expect(isUnDef(null)).toBe(false)
    expect(isNull(null)).toBe(true)
    expect(isNull(undefined)).toBe(false)
  })

  it('should_or_combine_null_and_undefined', () => {
    expect(isNullOrUnDef(null)).toBe(true)
    expect(isNullOrUnDef(undefined)).toBe(true)
    expect(isNullOrUnDef(0)).toBe(false)
  })

  // 修复后：原实现用 && 连接两个互斥条件恒为 false，现与 isNullOrUnDef 一致
  it('should_treat_null_and_undefined_as_empty_for_isNullAndUnDef', () => {
    expect(isNullAndUnDef(null)).toBe(true)
    expect(isNullAndUnDef(undefined)).toBe(true)
    expect(isNullAndUnDef(0)).toBe(false)
    expect(isNullAndUnDef('')).toBe(false)
  })
})

describe('isEmpty / isEmptyVal', () => {
  const isEmptyCases: Array<[unknown, boolean]> = [
    [null, true],
    [undefined, true],
    ['', true],
    [[], true],
    [{}, true],
    [new Map(), true],
    [new Set(), true],
    [new Map([['a', 1]]), false],
    [new Set([1]), false],
    [{ a: 1 }, false],
    [0, false],
    [false, false]
  ]
  it.each(isEmptyCases)('should_return_%s_for_isEmpty_%s', (val, expected) => {
    expect(isEmpty(val)).toBe(expected)
  })

  it('should_only_treat_empty_string_null_undefined_as_emptyVal', () => {
    expect(isEmptyVal('')).toBe(true)
    expect(isEmptyVal(null)).toBe(true)
    expect(isEmptyVal(undefined)).toBe(true)
    expect(isEmptyVal(0)).toBe(false)
    expect(isEmptyVal(false)).toBe(false)
  })
})

describe('类型判定函数', () => {
  it('should_recognize_primitive_and_builtin_types', () => {
    expect(isDate(new Date())).toBe(true)
    expect(isDate('2026-11-19')).toBe(false)
    expect(isNumber(1)).toBe(true)
    expect(isNumber('1')).toBe(false)
    expect(isString('a')).toBe(true)
    expect(isBoolean(false)).toBe(true)
    expect(isRegExp(/a/)).toBe(true)
    expect(isFunction(() => 1)).toBe(true)
    expect(isArray([])).toBe(true)
    expect(isArray({})).toBe(false)
    expect(isMap(new Map())).toBe(true)
    expect(isMap(new Set())).toBe(false)
    expect(isObject({})).toBe(true)
    expect(isObject([])).toBe(false)
    expect(isObject(null)).toBe(false)
  })

  // 修复后：移除 isObject 前置条件，原生 Promise 与 thenable 均可识别
  it('should_recognize_native_promise_and_thenable', () => {
    expect(isPromise(Promise.resolve(1))).toBe(true)
    expect(isPromise({ then: () => 1, catch: () => 1 })).toBe(true)
    expect(isPromise(null)).toBe(false)
    expect(isPromise({ then: () => 1 })).toBe(false)
  })

  // 修复后：真实 DOM 节点可识别，同时保留普通对象带 tagName 的历史行为
  it('should_recognize_real_dom_node_and_plain_object_with_tagName', () => {
    expect(isElement({ tagName: 'DIV' })).toBe(true)
    expect(isElement({})).toBe(false)
    expect(isElement(document.createElement('div'))).toBe(true)
  })

  it('should_reject_non_window_values', () => {
    expect(isWindow({})).toBe(false)
    expect(isWindow(undefined)).toBe(false)
  })

  it('should_report_client_side_under_jsdom', () => {
    expect(isServer).toBe(false)
    expect(isClient).toBe(true)
  })
})

describe('URL / 图片 / 深色模式', () => {
  it('should_accept_http_and_www_urls_and_reject_relative_paths', () => {
    expect(isUrl('https://example.com')).toBe(true)
    expect(isUrl('https://example.com/a/b')).toBe(true)
    expect(isUrl('www.example.com')).toBe(true)
    expect(isUrl('/admin-api/user')).toBe(false)
    expect(isUrl('ftp://example.com')).toBe(false)
  })

  it('should_match_image_extensions_case_insensitively', () => {
    expect(isImgPath('https://cdn.example.com/a.png')).toBe(true)
    expect(isImgPath('HTTP://cdn.example.com/A.PNG')).toBe(true)
    expect(isImgPath('https://cdn.example.com/a.pdf')).toBe(false)
    // 修复后：data:image/ base64 无扩展名，直接放行
    expect(isImgPath('data:image/png;base64,iVBORw0KGgo=')).toBe(true)
  })

  it('should_follow_matchMedia_prefers_color_scheme', () => {
    Object.defineProperty(window, 'matchMedia', {
      configurable: true,
      value: vi.fn().mockReturnValue({ matches: true })
    })
    expect(isDark()).toBe(true)
    Object.defineProperty(window, 'matchMedia', {
      configurable: true,
      value: vi.fn().mockReturnValue({ matches: false })
    })
    expect(isDark()).toBe(false)
  })
})
