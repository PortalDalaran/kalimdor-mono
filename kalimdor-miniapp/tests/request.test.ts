import { beforeEach, describe, expect, it } from 'vitest'
import { installWx, type WxHarness } from './wx'

let wxh: WxHarness

beforeEach(() => {
  wxh = installWx()
})

async function loadRequest() {
  return import('../utils/request')
}

describe('request', () => {
  it('带租户和令牌，并解开 code=0', async () => {
    wxh.storage.set('km_access_token', 'tok')
    wxh.calls.request.length = 0
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      wxh.calls.request.push(options)
      options.success?.({ statusCode: 200, data: { code: 0, data: { id: 1 } } })
    }
    const { request } = await loadRequest()

    await expect(request({ url: '/sample/item/get?id=1' })).resolves.toEqual({ id: 1 })

    const sent = wxh.calls.request[0]
    expect(sent.url).toBe('http://localhost:10101/miniapp-api/sample/item/get?id=1')
    expect(sent.header['tenant-id']).toBe('1')
    expect(sent.header.Authorization).toBe('Bearer tok')
    expect(sent.method).toBe('GET')
  })

  it('本地存了接口根地址时盖过环境地址', async () => {
    wxh.storage.set('km_api_base', 'https://example.test/miniapp-api')
    const { request } = await loadRequest()

    await request({ url: '/sample/item/list?limit=1' })

    expect(wxh.calls.request[0].url).toBe('https://example.test/miniapp-api/sample/item/list?limit=1')
  })

  it('没有令牌时不写 Authorization', async () => {
    const { request } = await loadRequest()
    await request({ url: '/ping' })
    expect(wxh.calls.request[0].header.Authorization).toBeUndefined()
  })

  it('HTTP 401 清令牌并去登录页', async () => {
    wxh.storage.set('km_access_token', 'tok')
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      options.success?.({ statusCode: 401, data: {} })
    }
    const { request, BusinessError } = await loadRequest()

    await expect(request({ url: '/mine' })).rejects.toBeInstanceOf(BusinessError)
    expect(wxh.storage.has('km_access_token')).toBe(false)
    expect(wxh.calls.navigateTo).toEqual([{ url: '/pages/auth/login/index' }])
  })

  it('已经在登录页时 401 不再跳转', async () => {
    wxh.pages.push({ route: 'pages/auth/login/index' })
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      options.success?.({ statusCode: 401, data: {} })
    }
    const { request } = await loadRequest()

    await expect(request({ url: '/mine' })).rejects.toMatchObject({ code: 401 })
    expect(wxh.calls.navigateTo).toEqual([])
  })

  it('skipAuthRetry 时业务 401 只清令牌', async () => {
    wxh.storage.set('km_access_token', 'tok')
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      options.success?.({ statusCode: 200, data: { code: 401, msg: '过期' } })
    }
    const { request } = await loadRequest()

    await expect(request({ url: '/member/auth/logout', skipAuthRetry: true })).rejects.toMatchObject({
      code: 401,
      message: '过期'
    })
    expect(wxh.storage.has('km_access_token')).toBe(false)
    expect(wxh.calls.navigateTo).toEqual([])
  })

  it('业务错误带上 data', async () => {
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      options.success?.({ statusCode: 200, data: { code: 100, msg: '不存在', data: { id: 9 } } })
    }
    const { request } = await loadRequest()

    await expect(request({ url: '/sample/item/get?id=9' })).rejects.toMatchObject({
      code: 100,
      message: '不存在',
      data: { id: 9 }
    })
  })

  it('没有 code 的响应原样返回', async () => {
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      options.success?.({ statusCode: 200, data: { raw: true } })
    }
    const { request } = await loadRequest()
    await expect(request({ url: '/raw' })).resolves.toEqual({ raw: true })
  })

  it('GET 的 HTTP 500 只重试一次', async () => {
    let times = 0
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      times += 1
      wxh.calls.request.push(options)
      if (times === 1) options.success?.({ statusCode: 500, data: {} })
      else options.success?.({ statusCode: 200, data: { code: 0, data: 'ok' } })
    }
    const { request } = await loadRequest()

    await expect(request({ url: '/sample/item/list?limit=1' })).resolves.toBe('ok')
    expect(times).toBe(2)
  })

  it('POST 失败不重试，retry=false 的 GET 也不重试', async () => {
    let times = 0
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      times += 1
      options.success?.({ statusCode: 502, data: {} })
    }
    const { request } = await loadRequest()

    await expect(request({ url: '/member/auth/login-sms', method: 'POST' })).rejects.toMatchObject({
      code: 502
    })
    await expect(request({ url: '/sample/item/list', retry: false })).rejects.toMatchObject({ code: 502 })
    expect(times).toBe(2)
  })

  it('GET 网络失败重试一次，POST 网络失败直接抛出', async () => {
    let gets = 0
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      gets += 1
      if (gets === 1) options.fail?.({ errMsg: 'timeout' })
      else options.success?.({ statusCode: 200, data: { code: 0, data: 'ok' } })
    }
    const { request } = await loadRequest()
    await expect(request({ url: '/sample/item/list' })).resolves.toBe('ok')

    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      options.fail?.({ errMsg: 'offline' })
    }
    await expect(request({ url: '/member/auth/logout', method: 'POST' })).rejects.toEqual({ errMsg: 'offline' })
  })
})
