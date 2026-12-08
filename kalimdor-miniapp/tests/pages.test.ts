import { beforeEach, describe, expect, it, vi } from 'vitest'
import { asPage, installWx, type WxHarness } from './wx'

let wxh: WxHarness

beforeEach(() => {
  wxh = installWx()
  vi.resetModules()
})

async function loadPage(path: string) {
  let captured: any
  ;(globalThis as any).Page = (options: any) => {
    captured = asPage(options)
  }
  await import(path)
  return captured
}

describe('登录页', () => {
  it('手机号不合法时不发请求', async () => {
    const page = await loadPage('../pages/auth/login/index.ts')
    page.sendCode()
    expect(wxh.calls.toast[0].title).toBe('请输入手机号')
    expect(wxh.calls.request).toEqual([])
  })

  it('验证码发出后倒计时结束恢复可发送', async () => {
    vi.useFakeTimers()
    try {
      const page = await loadPage('../pages/auth/login/index.ts')
      page.setData({ mobile: '13800000000' })
      page.sendCode()
      await vi.advanceTimersByTimeAsync(60_000)
      expect(wxh.calls.request[0].url).toContain('/member/auth/send-sms-code')
      expect(wxh.calls.toast.some((item) => item.title === '已发送')).toBe(true)
      expect(page.data.sending).toBe(false)
      expect(page.data.countdown).toBe(60)
    } finally {
      vi.useRealTimers()
    }
  })

  it('缺验证码不登录，成功后写入令牌并返回', async () => {
    const page = await loadPage('../pages/auth/login/index.ts')
    page.doLogin()
    expect(wxh.calls.toast[0].title).toBe('请填写手机号和验证码')

    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      wxh.calls.request.push(options)
      options.success?.({
        statusCode: 200,
        data: { code: 0, data: { accessToken: 'tok', userId: 8 } }
      })
    }
    page.setData({ mobile: '13800000000', code: '1234' })
    page.doLogin()
    await vi.waitFor(() => expect(wxh.storage.get('km_access_token')).toBe('tok'))
    expect(wxh.storage.get('km_user_id')).toBe(8)
    await vi.waitFor(() => expect(wxh.calls.navigateBack).toHaveLength(1))
    expect(page.data.loading).toBe(false)
  })
})

describe('示例列表和详情', () => {
  it('列表失败时清空并显示错误', async () => {
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      options.success?.({ statusCode: 200, data: { code: 500, msg: '后端未就绪' } })
    }
    const page = await loadPage('../pages/sample/list/index.ts')
    const bar = { selected: -1, setData(patch: { selected: number }) { this.selected = patch.selected } }
    page.getTabBar = () => bar
    page.onShow()
    await vi.waitFor(() => expect(page.data.loading).toBe(false))
    expect(bar.selected).toBe(1)
    expect(page.data.error).toBe('后端未就绪')
    expect(page.data.list).toEqual([])
  })

  it('详情缺少 id 时不请求', async () => {
    const page = await loadPage('../pages/sample/detail/index.ts')
    page.onLoad({})
    expect(page.data.error).toBe('缺少 id')
    expect(wxh.calls.request).toEqual([])
  })

  it('详情请求失败时记下错误', async () => {
    ;(globalThis as any).wx.request = (options: Record<string, any>) => {
      options.fail?.({ errMsg: 'offline' })
    }
    const page = await loadPage('../pages/sample/detail/index.ts')
    page.onLoad({ id: '3' })
    await vi.waitFor(() => expect(page.data.loading).toBe(false))
    expect(page.data.error).toBeTruthy()
  })
})

describe('首页、我的和底栏', () => {
  it('首页切到示例', async () => {
    const page = await loadPage('../pages/index/index.ts')
    page.goSample()
    expect(wxh.calls.switchTab).toEqual([{ url: '/pages/sample/list/index' }])
  })

  it('我的页反映登录态，退出后清空', async () => {
    wxh.storage.set('km_access_token', 'tok')
    const page = await loadPage('../pages/mine/index.ts')
    const bar = { selected: -1, setData(patch: { selected: number }) { this.selected = patch.selected } }
    page.getTabBar = () => bar
    page.onShow()
    expect(page.data.loggedIn).toBe(true)
    expect(bar.selected).toBe(2)

    page.doLogout()
    expect(page.data.loggedIn).toBe(false)
    expect(wxh.storage.has('km_access_token')).toBe(false)
    expect(wxh.calls.toast[0].title).toBe('已退出')
  })

  it('底栏按索引切换', async () => {
    let component: any
    ;(globalThis as any).Component = (options: any) => {
      component = options
      component.setData = (patch: Record<string, unknown>) => Object.assign(component.data, patch)
    }
    await import('../custom-tab-bar/index.ts')
    component.methods.switchTab.call(component, {
      currentTarget: { dataset: { path: '/pages/mine/index', index: 2 } }
    })
    expect(wxh.calls.switchTab).toEqual([{ url: '/pages/mine/index' }])
    expect(component.data.selected).toBe(2)
  })
})
