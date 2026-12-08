import { beforeEach, describe, expect, it } from 'vitest'
import { installWx, type WxHarness } from './wx'

let wxh: WxHarness

beforeEach(() => {
  wxh = installWx()
})

describe('services', () => {
  it('发码默认登录场景，并且不重试、不跳登录', async () => {
    const { sendSmsCode, SMS_SCENE } = await import('../services/auth')
    await sendSmsCode('13800000000')
    const sent = wxh.calls.request[0]
    expect(sent.url).toContain('/member/auth/send-sms-code')
    expect(sent.method).toBe('POST')
    expect(sent.data).toEqual({ mobile: '13800000000', scene: SMS_SCENE.MINIAPP_LOGIN })
  })

  it('短信登录和登出打到会员认证', async () => {
    const { loginSms, logout } = await import('../services/auth')
    await loginSms('13800000000', '1234')
    await logout()
    expect(wxh.calls.request[0].url).toContain('/member/auth/login-sms')
    expect(wxh.calls.request[0].data).toEqual({ mobile: '13800000000', code: '1234' })
    expect(wxh.calls.request[1].url).toContain('/member/auth/logout')
    expect(wxh.calls.request[1].method).toBe('POST')
  })

  it('列表示例默认 20 条，详情带 id', async () => {
    const { getSampleItemList, getSampleItemDetail } = await import('../services/sample')
    await getSampleItemList()
    await getSampleItemList(5)
    await getSampleItemDetail(3)
    expect(wxh.calls.request[0].url).toContain('/sample/item/list?limit=20')
    expect(wxh.calls.request[1].url).toContain('/sample/item/list?limit=5')
    expect(wxh.calls.request[2].url).toContain('/sample/item/get?id=3')
  })
})
