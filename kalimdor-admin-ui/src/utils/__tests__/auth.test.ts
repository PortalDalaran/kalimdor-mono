import { beforeEach, describe, expect, it } from 'vitest'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import {
  formatToken,
  getAccessToken,
  getLoginForm,
  getRefreshToken,
  getTenantId,
  getVisitTenantId,
  removeLoginForm,
  removeToken,
  setLoginForm,
  setTenantId,
  setToken,
  setVisitTenantId
} from '@/utils/auth'

/**
 * P1：token / 登录表单 / 租户缓存。
 * 用真实的 useCache（jsdom localStorage），不 mock 存储实现，
 * 这样 setToken → getAccessToken 的落盘链路也被覆盖。
 */
const { wsCache } = useCache()

beforeEach(() => {
  wsCache.delete('ACCESS_TOKEN')
  wsCache.delete('REFRESH_TOKEN')
  wsCache.delete(CACHE_KEY.LoginForm)
  wsCache.delete(CACHE_KEY.TenantId)
  wsCache.delete(CACHE_KEY.VisitTenantId)
})

describe('utils/auth token', () => {
  it('should_store_and_read_access_and_refresh_token', () => {
    setToken({ accessToken: 'access-1', refreshToken: 'refresh-1' } as any)
    expect(getAccessToken()).toBe('access-1')
    expect(getRefreshToken()).toBe('refresh-1')
  })

  it('should_return_falsy_when_no_token', () => {
    expect(getAccessToken()).toBeFalsy()
    expect(getRefreshToken()).toBeFalsy()
  })

  it('should_remove_both_tokens', () => {
    setToken({ accessToken: 'a', refreshToken: 'r' } as any)
    removeToken()
    expect(getAccessToken()).toBeFalsy()
    expect(getRefreshToken()).toBeFalsy()
  })

  it('should_format_token_as_bearer', () => {
    expect(formatToken('abc')).toBe('Bearer abc')
    expect(formatToken('')).toBe('Bearer ')
  })
})

describe('utils/auth 登录表单', () => {
  it('should_round_trip_login_form_with_encrypted_password', () => {
    const form = {
      tenantName: 'demo',
      username: 'admin',
      password: 'p@ss123',
      rememberMe: true
    }
    setLoginForm(form)
    // setLoginForm 会把传入对象的 password 就地改成密文
    expect(wsCache.get(CACHE_KEY.LoginForm).password).not.toBe('p@ss123')
    expect(getLoginForm().password).toBe('p@ss123')
  })

  it('should_preserve_other_form_fields', () => {
    setLoginForm({
      tenantName: 'hiliving',
      username: 'xiaoli',
      password: '123456',
      rememberMe: false
    })
    const restored = getLoginForm()
    expect(restored.tenantName).toBe('hiliving')
    expect(restored.username).toBe('xiaoli')
    expect(restored.rememberMe).toBe(false)
  })

  it('should_return_falsy_when_no_login_form', () => {
    expect(getLoginForm()).toBeFalsy()
  })

  it('should_remove_login_form', () => {
    setLoginForm({ tenantName: 't', username: 'u', password: 'pw', rememberMe: true })
    removeLoginForm()
    expect(getLoginForm()).toBeFalsy()
  })
})

describe('utils/auth 租户', () => {
  it('should_store_and_read_tenant_id', () => {
    expect(getTenantId()).toBeFalsy()
    setTenantId(42)
    expect(getTenantId()).toBe(42)
  })

  it('should_store_and_read_visit_tenant_id', () => {
    expect(getVisitTenantId()).toBeFalsy()
    setVisitTenantId(7)
    expect(getVisitTenantId()).toBe(7)
  })

  it('should_keep_tenant_and_visit_tenant_independent', () => {
    setTenantId(1)
    setVisitTenantId(2)
    expect(getTenantId()).toBe(1)
    expect(getVisitTenantId()).toBe(2)
  })
})
