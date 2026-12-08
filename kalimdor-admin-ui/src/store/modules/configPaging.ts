import { defineStore } from 'pinia'
import { debounce } from 'lodash-es'
import { store } from '@/store'
import { useUserStoreWithOut } from '@/store/modules/user'
import * as ConfigPagingApi from '@/api/infra/config/paging'
import { ConfigPagingType } from '@/api/infra/config/paging'
import type { ConfigPagingData } from '@/api/infra/config/paging'
import { KalimdorEntityData } from '@/common/types'
import XEUtils from 'xe-utils'

/**
 * 默认值合并：避免覆盖已有字段。
 * 入参 override 为 Partial 以承接局部 patch。
 */
const buildDefaults = (override?: Partial<ConfigPagingData> | null): ConfigPagingData => ({
  showQueryForm: false,
  pageSize: 15,
  bottomOffset: 200,
  minHeight: 500,
  storeData: {},
  ...(override || {})
})

const SAVE_DEBOUNCE_MS = 500

export interface ConfigPagingStoreState {
  /** modelCode → 模板配置（type=1） */
  template: Record<string, ConfigPagingData>
  /**
   * modelCode → 用户自定义配置（type=2）。
   * - undefined：未查询
   * - null：已查询过但用户无自定义（负缓存，避免反复请求）
   * - object：已查询过且存在自定义
   */
  custom: Record<string, ConfigPagingData | null>
}

/**
 * 模块级私有状态：用于并发去重 / 防抖累积，且无需进入响应式系统。
 * 注意：这些状态在整个应用生命周期内共享。
 */
const _registry = {
  /** registerDefaults 的 promise 缓存，确保模板只拉取一次 */
  registerPromise: null as Promise<void> | null,
  /** modelCode → 进行中的 custom 拉取 promise，用于并发去重 */
  inflightCustom: new Map<string, Promise<ConfigPagingData>>(),
  /** modelCode → 防抖保存器 */
  saveDebouncers: new Map<string, ReturnType<typeof debounce>>(),
  /** modelCode → 累积待保存的 patch（多次调用会合并） */
  pendingPatches: new Map<string, Partial<ConfigPagingData>>()
}

export const useConfigPagingStore = defineStore('configPaging', {
  state: (): ConfigPagingStoreState => ({
    template: {},
    custom: {}
  }),
  actions: {
    /** 取当前用户 id（>0 才视为已登录），无登录态返回 undefined */
    _getCurrentUserId(): number | undefined {
      const userStore = useUserStoreWithOut()
      const id = userStore.user?.id
      return id && id > 0 ? id : undefined
    },

    /**
     * 启动时拉取所有系统模板（type=1）。
     * - 失败不抛错，避免阻塞登录流程
     * - 多次并发调用复用同一个 promise
     */
    registerDefaults(): Promise<void> {
      if (_registry.registerPromise) return _registry.registerPromise
      _registry.registerPromise = (async () => {
        try {
          const list = await ConfigPagingApi.list({ type: ConfigPagingType.Template })
          list.forEach((item) => {
            if (!item.modelCode) return
            try {
              this.template[item.modelCode] = JSON.parse(
                item.configData || '{}'
              ) as ConfigPagingData
            } catch (e) {
              console.warn(
                '[configPagingStore] parse template configData failed',
                item.modelCode,
                e
              )
            }
          })
        } catch (e) {
          console.warn('[configPagingStore] registerDefaults failed', e)
          // 失败时清掉缓存，下次调用可重试
          _registry.registerPromise = null
        }
      })()
      return _registry.registerPromise
    },

    /**
     * 同步返回模板（已合并默认值）。
     * 调用前请确保 `registerDefaults()` 已就绪（getter 内部已 await）。
     */
    getTemplateByModelCode(modelCode: string): ConfigPagingData {
      return buildDefaults(this.template[modelCode])
    },

    /**
     * 取用户自定义配置（type=2），不存在或失败时回退到模板。
     * - 走内存缓存（含负缓存）
     * - 并发去重（同 modelCode 复用进行中的请求）
     */
    async getCustomByModelCode(modelCode: string): Promise<ConfigPagingData> {
      // 1) 等模板就绪
      await this.registerDefaults()

      // 2) Fast path: hit cache
      const cached = this.custom[modelCode]
      if (cached !== undefined) {
        if (cached === null) {
          return this.getTemplateByModelCode(modelCode)
        }
        return buildDefaults(cached)
      }

      // 4) 并发去重
      const inflight = _registry.inflightCustom.get(modelCode)
      if (inflight) return inflight

      const userId = this._getCurrentUserId()
      if (!userId) {
        // 未登录：不发请求，直接走模板，并打负缓存
        this.custom[modelCode] = null
        return this.getTemplateByModelCode(modelCode)
      }

      const fetchPromise = (async (): Promise<ConfigPagingData> => {
        try {
          const list = await ConfigPagingApi.list({
            modelCode,
            type: ConfigPagingType.Custom,
            userId
          })
          const first = Array.isArray(list) && list.length > 0 ? list[0] : undefined
          if (first) {
            try {
              const data = JSON.parse(first.configData || '{}') as ConfigPagingData
              this.custom[modelCode] = data
              return buildDefaults(data)
            } catch (e) {
              console.warn('[configPagingStore] parse custom configData failed', modelCode, e)
            }
          }
          // 无数据：负缓存
          this.custom[modelCode] = null
          return this.getTemplateByModelCode(modelCode)
        } catch (e) {
          console.warn('[configPagingStore] fetch custom failed', modelCode, e)
          return this.getTemplateByModelCode(modelCode)
        } finally {
          _registry.inflightCustom.delete(modelCode)
        }
      })()
      _registry.inflightCustom.set(modelCode, fetchPromise)
      return fetchPromise
    },

    /**
     * 立即保存（不防抖）。主要用于关键时机或重置场景。
     * - patch 只是局部覆盖，未提供的字段不会被清空
     * - 服务端写入 = 模板默认值 + 已有 custom + patch（按顺序覆盖）
     * - 失败时不会污染内存缓存
     */
    async saveCustomImmediate(
      model: KalimdorEntityData,
      patch?: Partial<ConfigPagingData>
    ): Promise<void> {
      const userId = this._getCurrentUserId()
      if (!userId) {
        // 未登录态不持久化
        return
      }
      await this.registerDefaults()

      const userStore = useUserStoreWithOut()
      const userNickname = userStore.user?.nickname || undefined
      const tpl = this.getTemplateByModelCode(model.code)
      const prev = this.custom[model.code] || {}
      const merged: ConfigPagingData = XEUtils.merge({}, prev, tpl, patch || {})
      const payload: ConfigPagingApi.ConfigPagingVO = {
        userId,
        userNickname,
        modelCode: model.code,
        modelName: model.name || '',
        type: ConfigPagingType.Custom,
        configData: JSON.stringify(merged)
      }

      try {
        await ConfigPagingApi.saveCustom(payload)
        // 与服务端实际写入完全一致，避免下次 fast path 取到不完整对象
        this.custom[model.code] = merged
      } catch (e) {
        console.warn('[configPagingStore] save failed', model.code, e)
      }
    },

    /**
     * 防抖保存：常用于列宽/列拖拽/分页大小等高频变更场景。
     * - 多次调用会累积合并 patch，最终只发一次请求
     */
    saveCustom(model: KalimdorEntityData, patch?: Partial<ConfigPagingData>): void {
      const code = model.code
      const acc = _registry.pendingPatches.get(code) || {}
      _registry.pendingPatches.set(code, Object.assign(acc, patch || {}))

      let debouncer = _registry.saveDebouncers.get(code)
      if (!debouncer) {
        debouncer = debounce(() => {
          const merged = _registry.pendingPatches.get(code) || {}
          _registry.pendingPatches.delete(code)
          // fire-and-forget；saveCustomImmediate 内部已捕获异常
          void this.saveCustomImmediate(model, merged)
        }, SAVE_DEBOUNCE_MS)
        _registry.saveDebouncers.set(code, debouncer)
      }
      debouncer()
    },

    /**
     * 重置当前用户对该模型的自定义配置（恢复模板默认）。
     * 实现方式：用模板内容覆盖一次自定义记录，并清空内存缓存。
     */
    async resetCustom(model: KalimdorEntityData): Promise<void> {
      const code = model.code
      // 取消进行中的防抖保存，避免覆盖此次重置
      const debouncer = _registry.saveDebouncers.get(code)
      debouncer?.cancel?.()
      _registry.pendingPatches.delete(code)

      // 清空内存中的自定义状态，让 saveCustomImmediate 仅以模板写入服务端
      this.custom[code] = null

      await this.registerDefaults()
      const tpl = this.getTemplateByModelCode(code)
      await this.saveCustomImmediate(model, tpl)
      // 写入后 custom[code] 会被设为 merged（= tpl），符合"恢复默认"语义
    }
  }
})

export const useConfigPagingStoreWithOut = () => useConfigPagingStore(store)
