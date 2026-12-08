import { beforeEach, describe, expect, it } from 'vitest'
import { installWx, type WxHarness } from './wx'

let wxh: WxHarness

beforeEach(() => {
  wxh = installWx()
})

async function loadAuth() {
  return import('../utils/auth')
}

describe('auth', () => {
  it('没有令牌算未登录', async () => {
    const { isLoggedIn } = await loadAuth()
    expect(isLoggedIn()).toBe(false)
    wxh.storage.set('km_access_token', 'tok')
    expect(isLoggedIn()).toBe(true)
  })

  it('只写入出现的字段，用户编号 0 也写入', async () => {
    const { saveToken } = await loadAuth()
    saveToken({ accessToken: 'a' })
    expect(wxh.storage.get('km_access_token')).toBe('a')
    expect(wxh.storage.has('km_refresh_token')).toBe(false)

    saveToken({ refreshToken: 'r', userId: 0 })
    expect(wxh.storage.get('km_refresh_token')).toBe('r')
    expect(wxh.storage.get('km_user_id')).toBe(0)
  })

  it('清空三件登录态', async () => {
    wxh.storage.set('km_access_token', 'a')
    wxh.storage.set('km_refresh_token', 'r')
    wxh.storage.set('km_user_id', 1)
    const { clearSession } = await loadAuth()

    clearSession()

    expect(wxh.calls.remove).toEqual(['km_access_token', 'km_refresh_token', 'km_user_id'])
    expect(wxh.storage.size).toBe(0)
  })

  it('未登录去登录页，已登录直接通过', async () => {
    const { requireLogin } = await loadAuth()
    expect(requireLogin()).toBe(false)
    expect(wxh.calls.navigateTo).toEqual([{ url: '/pages/auth/login/index' }])

    wxh.storage.set('km_access_token', 'tok')
    expect(requireLogin()).toBe(true)
    expect(wxh.calls.navigateTo).toHaveLength(1)
  })
})
