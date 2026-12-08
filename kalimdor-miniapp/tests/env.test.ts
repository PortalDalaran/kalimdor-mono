import { beforeEach, describe, expect, it, vi } from 'vitest'
import { installWx } from './wx'

beforeEach(() => {
  installWx()
  vi.resetModules()
})

async function loadEnv() {
  return import('../utils/env')
}

describe('env', () => {
  it('develop / trial / release 都指向本地 10101', async () => {
    for (const version of ['develop', 'trial', 'release']) {
      ;(globalThis as any).wx.getAccountInfoSync = () => ({ miniProgram: { envVersion: version } })
      vi.resetModules()
      const env = (await loadEnv()).default
      expect(env.name).toBe(version)
      expect(env.baseUrl).toBe('http://localhost:10101/miniapp-api')
    }
  })

  it('未知版本和读取失败都退回 develop', async () => {
    ;(globalThis as any).wx.getAccountInfoSync = () => ({ miniProgram: { envVersion: 'gray' } })
    let env = (await loadEnv()).default
    expect(env.name).toBe('develop')

    vi.resetModules()
    ;(globalThis as any).wx.getAccountInfoSync = () => {
      throw new Error('no account')
    }
    env = (await loadEnv()).default
    expect(env.name).toBe('develop')
    expect(env.tenantId).toBe(1)
  })
})
