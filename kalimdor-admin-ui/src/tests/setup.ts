import { webcrypto } from 'node:crypto'
import * as Vue from 'vue'
import {
  computed,
  defineAsyncComponent,
  defineComponent,
  getCurrentInstance,
  h,
  inject,
  isRef,
  markRaw,
  nextTick,
  onBeforeUnmount,
  onMounted,
  onUnmounted,
  provide,
  reactive,
  readonly,
  ref,
  shallowReactive,
  shallowRef,
  toRaw,
  toRef,
  toRefs,
  unref,
  useAttrs,
  useSlots,
  watch,
  watchEffect
} from 'vue'
import { beforeEach, vi } from 'vitest'

// 独立 vitest.config.ts 不加载 AutoImport 插件，以下全局量需显式补桩。
// 注意：src/utils/formRules.ts、src/utils/permission.ts 在「模块顶层」执行 useI18n()，
// 缺此桩时只要 import 就会 ReferenceError。
vi.stubGlobal('ElMessage', {
  success: vi.fn(),
  error: vi.fn(),
  warning: vi.fn(),
  info: vi.fn()
})
vi.stubGlobal('ElMessageBox', {
  confirm: vi.fn(),
  alert: vi.fn(),
  prompt: vi.fn()
})
vi.stubGlobal('useI18n', () => ({ t: (key: string) => key }))
// src/utils/dict.ts 的 getDictLabel 用到 AutoImport 的 ref
vi.stubGlobal('ref', ref)

// P2 组件用例：<script setup> / <script lang="tsx"> 里的响应式 API 由 AutoImport
// 在构建期注入，Vitest 独立配置没有该插件，改为运行时补全局桩（不改写构建产物）。
// 逐个显式列出，避免把整个 Vue 命名空间挂到 globalThis 造成隐式依赖。
const vueGlobals = {
  computed,
  defineAsyncComponent,
  defineComponent,
  getCurrentInstance,
  h,
  inject,
  isRef,
  markRaw,
  nextTick,
  onBeforeUnmount,
  onMounted,
  onUnmounted,
  provide,
  reactive,
  readonly,
  ref,
  shallowReactive,
  shallowRef,
  toRaw,
  toRef,
  toRefs,
  unref,
  useAttrs,
  useSlots,
  watch,
  watchEffect
}
for (const [name, value] of Object.entries(vueGlobals)) {
  vi.stubGlobal(name, value)
}
// 部分组件用 `Vue.xxx` 命名空间形式访问（非 AutoImport），兜底一个只读引用
vi.stubGlobal('Vue', Vue)

// jsdom 的 crypto 只有 getRandomValues，没有 subtle；
// src/utils/encrypt.ts 的 AES-GCM 依赖 crypto.subtle，这里补 Node 的 WebCrypto 实现。
if (!globalThis.crypto?.subtle) {
  Object.defineProperty(globalThis, 'crypto', {
    value: webcrypto,
    configurable: true,
    writable: true
  })
}

beforeEach(() => {
  window.localStorage.clear()
})
