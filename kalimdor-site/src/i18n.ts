import { inject, provide, type InjectionKey } from 'vue'
import { en } from './locales/en'
import { zh } from './locales/zh'

export type Locale = 'zh' | 'en'

type DeepWiden<T> = T extends string
  ? string
  : T extends number
    ? number
    : T extends boolean
      ? boolean
      : T extends readonly (infer U)[]
        ? readonly DeepWiden<U>[]
        : T extends object
          ? { [K in keyof T]: DeepWiden<T[K]> }
          : T

/** 中英文文案的共同形状。英文包缺字段时，这里的赋值会在类型检查里失败。 */
export type SiteCopy = DeepWiden<typeof zh>

const SITE_COPY: InjectionKey<SiteCopy> = Symbol('site-copy')

const COPIES: Record<Locale, SiteCopy> = { zh, en }

/**
 * 页面根组件调用：按语言把文案包提供给子组件。
 * 同一组件里的 inject 看不到自己的 provide，所以把文案包一并返回给本页模板。
 */
export function provideCopy(locale: Locale): SiteCopy {
  const copy = COPIES[locale]
  provide(SITE_COPY, copy)
  return copy
}

/** 子组件读取当前页的文案包。必须位于 provideCopy 的子树里。 */
export function useCopy(): SiteCopy {
  const copy = inject(SITE_COPY, null)
  if (!copy) {
    throw new Error('useCopy() 需要页面先调用 provideCopy()')
  }
  return copy
}

/** 浏览器入口：html lang 以 en 开头视为英文页。 */
export function localeFromDocument(): Locale {
  return document.documentElement.lang.toLowerCase().startsWith('en') ? 'en' : 'zh'
}
