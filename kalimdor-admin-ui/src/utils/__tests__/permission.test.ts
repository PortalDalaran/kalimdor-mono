import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

// hasPermi.ts 顶层会 useUserStore()（需要 Pinia 实例），必须整体 mock
const { hasPermissionMock } = vi.hoisted(() => ({ hasPermissionMock: vi.fn() }))
vi.mock('@/directives/permission/hasPermi', () => ({
  hasPermission: hasPermissionMock,
  hasPermi: vi.fn()
}))

import { hasPermission } from '@/directives/permission/hasPermi'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import { checkPermi, checkRole } from '@/utils/permission'

const { wsCache } = useCache()

beforeEach(() => {
  vi.mocked(hasPermission).mockReset()
  wsCache.delete(CACHE_KEY.USER)
  vi.spyOn(console, 'error').mockImplementation(() => {})
})

afterEach(() => {
  vi.restoreAllMocks()
})

describe('utils/permission checkPermi', () => {
  it('should_delegate_to_hasPermission', () => {
    vi.mocked(hasPermission).mockReturnValue(true)
    expect(checkPermi(['system:user:query'])).toBe(true)
    expect(hasPermission).toHaveBeenCalledWith(['system:user:query'])
  })

  it('should_return_false_when_hasPermission_is_false', () => {
    vi.mocked(hasPermission).mockReturnValue(false)
    expect(checkPermi(['system:user:edit'])).toBe(false)
  })
})

describe('utils/permission checkRole', () => {
  it('should_reject_empty_or_non_array_value', () => {
    expect(checkRole([])).toBe(false)
    expect(checkRole(undefined as any)).toBe(false)
    expect(checkRole('admin' as any)).toBe(false)
    expect(console.error).toHaveBeenCalled()
  })

  it('should_accept_super_admin_regardless_of_requested_roles', () => {
    wsCache.set(CACHE_KEY.USER, { roles: ['super_admin'] })
    expect(checkRole(['system:user:edit'])).toBe(true)
  })

  it('should_accept_matching_role', () => {
    wsCache.set(CACHE_KEY.USER, { roles: ['operator', 'auditor'] })
    expect(checkRole(['auditor'])).toBe(true)
  })

  it('should_reject_when_no_role_matches', () => {
    wsCache.set(CACHE_KEY.USER, { roles: ['operator'] })
    expect(checkRole(['auditor'])).toBe(false)
  })

  it('should_reject_when_user_has_no_roles_field', () => {
    wsCache.set(CACHE_KEY.USER, { nickname: 'xiaoli' })
    expect(checkRole(['auditor'])).toBe(false)
  })

  it('should_reject_when_no_user_cached', () => {
    expect(checkRole(['auditor'])).toBe(false)
  })
})
