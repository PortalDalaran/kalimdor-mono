export interface WxCalls {
  request: Array<Record<string, any>>
  navigateTo: Array<{ url: string }>
  navigateBack: Array<Record<string, any>>
  switchTab: Array<{ url: string }>
  toast: Array<{ title: string }>
  remove: string[]
}

export interface WxHarness {
  storage: Map<string, unknown>
  calls: WxCalls
  pages: Array<{ route: string }>
}

/**
 * 装一个只记调用的 wx。存储是 Map，请求默认立刻成功并解开 code=0。
 */
export function installWx(initial: Record<string, unknown> = {}): WxHarness {
  const storage = new Map<string, unknown>(Object.entries(initial))
  const calls: WxCalls = {
    request: [],
    navigateTo: [],
    navigateBack: [],
    switchTab: [],
    toast: [],
    remove: []
  }
  const pages: Array<{ route: string }> = []
  const wx = {
    getStorageSync: (key: string) => (storage.has(key) ? storage.get(key) : ''),
    setStorageSync: (key: string, value: unknown) => storage.set(key, value),
    removeStorageSync: (key: string) => {
      storage.delete(key)
      calls.remove.push(key)
    },
    request: (options: Record<string, any>) => {
      calls.request.push(options)
      options.success?.({ statusCode: 200, data: { code: 0, data: null } })
    },
    navigateTo: (options: { url: string }) => calls.navigateTo.push(options),
    navigateBack: (options: Record<string, any>) => calls.navigateBack.push(options),
    switchTab: (options: { url: string }) => calls.switchTab.push(options),
    showToast: (options: { title: string }) => calls.toast.push(options),
    getAccountInfoSync: () => ({ miniProgram: { envVersion: 'develop' } })
  }
  ;(globalThis as any).wx = wx
  ;(globalThis as any).getCurrentPages = () => pages
  return { storage, calls, pages }
}

/**
 * 页面配置没有运行时注入的 setData，测试里直接并进 data。
 */
export function asPage<T extends { data: Record<string, unknown> }>(options: T): T {
  ;(options as any).setData = (patch: Record<string, unknown>) => {
    Object.assign(options.data, patch)
  }
  return options
}
