import { afterAll, afterEach, beforeAll, describe, expect, it, vi } from 'vitest'
import { AES, ApiEncrypt, RSA, SM2, SM4 } from '@/utils/encrypt'

/**
 * P1：API 加解密。
 * - 用自造的 16 字节测试密钥，绝不引用 .env 里的真实密钥，也不写入仓库。
 * - AES-GCM 依赖 crypto.subtle，由 src/tests/setup.ts 补 Node WebCrypto。
 * - 失败分支都会 console.error，文件级静音以保持 CI 日志干净。
 */
const KEY = '0123456789abcdef'
const IV = 'abcdef0123456789'

beforeAll(() => {
  vi.spyOn(console, 'error').mockImplementation(() => {})
})
afterAll(() => {
  vi.restoreAllMocks()
})
afterEach(() => {
  vi.unstubAllEnvs()
  vi.resetModules()
})

describe('utils/encrypt AES-GCM', () => {
  it('should_round_trip_plaintext', async () => {
    const cipher = await AES.encrypt('hello 旅居', KEY)
    expect(cipher).toMatch(/^[0-9a-f]+$/)
    expect(cipher).not.toContain('hello')
    expect(await AES.decrypt(cipher, KEY)).toBe('hello 旅居')
  })

  it('should_reject_invalid_key_length', async () => {
    await expect(AES.encrypt('data', 'short-key')).rejects.toThrow(/16\/24\/32/)
  })

  it('should_reject_empty_key', async () => {
    await expect(AES.encrypt('data', '')).rejects.toThrow('AES 密钥不能为空')
  })

  it('should_reject_empty_ciphertext', async () => {
    await expect(AES.decrypt('', KEY)).rejects.toThrow('AES 解密数据不能为空')
  })

  it('should_reject_too_short_ciphertext', async () => {
    await expect(AES.decrypt('001122', KEY)).rejects.toThrow('AES-GCM 密文格式非法')
  })

  it('should_reject_wrong_key', async () => {
    const cipher = await AES.encrypt('secret', KEY)
    await expect(AES.decrypt(cipher, 'fedcba9876543210')).rejects.toThrow()
  })
})

describe('utils/encrypt SM4', () => {
  it('should_round_trip_in_ecb_mode', () => {
    const cipher = SM4.encrypt('旅居订单', KEY)
    expect(cipher).toBeTypeOf('string')
    expect(SM4.decrypt(cipher, KEY)).toBe('旅居订单')
  })

  it('should_round_trip_in_cbc_mode', () => {
    const mode = 'SM4/CBC/PKCS7Padding'
    const cipher = SM4.encrypt('{"id":1}', KEY, IV, mode)
    expect(SM4.decrypt(cipher, KEY, IV, mode)).toBe('{"id":1}')
  })

  it('should_reject_empty_key', () => {
    expect(() => SM4.encrypt('data', '')).toThrow('SM4 密钥不能为空')
    expect(() => SM4.decrypt('data', '')).toThrow('SM4 密钥不能为空')
  })

  it('should_reject_empty_ciphertext', () => {
    expect(() => SM4.decrypt('', KEY)).toThrow('SM4 解密数据不能为空')
  })

  it('should_reject_gcm_mode_as_unsupported', () => {
    expect(() => SM4.encrypt('data', KEY, IV, 'SM4/GCM/NoPadding')).toThrow(/不支持 SM4-GCM/)
  })

  it('should_reject_cbc_without_valid_iv', () => {
    expect(() => SM4.encrypt('data', KEY, '', 'SM4/CBC/PKCS7Padding')).toThrow(/IV 长度/)
  })
})

describe('utils/encrypt RSA / SM2 参数校验', () => {
  it('should_reject_rsa_without_public_key', () => {
    expect(() => RSA.encrypt('data', '')).toThrow('RSA 公钥不能为空')
  })

  it('should_reject_rsa_without_private_key_or_data', () => {
    expect(() => RSA.decrypt('data', '')).toThrow('RSA 私钥不能为空')
    expect(() => RSA.decrypt('', 'key')).toThrow('RSA 解密数据不能为空')
  })

  it('should_reject_sm2_without_public_key_parts', () => {
    expect(() => SM2.encrypt('data', '', 'y')).toThrow('SM2 公钥参数不能为空')
  })

  it('should_reject_sm2_without_private_key_or_data', () => {
    expect(() => SM2.decrypt('data', '')).toThrow('SM2 私钥不能为空')
    expect(() => SM2.decrypt('', 'key')).toThrow('SM2 解密数据不能为空')
  })
})

describe('utils/encrypt ApiEncrypt 开关', () => {
  it('should_expose_enable_flag_and_header_name', () => {
    expect(typeof ApiEncrypt.isEnabled()).toBe('boolean')
    expect(ApiEncrypt.getEncryptHeader()).toBeTypeOf('string')
    expect(ApiEncrypt.getEncryptHeader().length).toBeGreaterThan(0)
  })

  it('should_pass_through_when_disabled', async () => {
    vi.stubEnv('VITE_APP_API_ENCRYPT_ENABLE', 'false')
    vi.resetModules()
    const fresh = await import('@/utils/encrypt')
    expect(fresh.ApiEncrypt.isEnabled()).toBe(false)
    expect(await fresh.ApiEncrypt.encryptRequest({ a: 1 })).toEqual({ a: 1 })
    expect(await fresh.ApiEncrypt.decryptResponse('raw-text')).toBe('raw-text')
  })

  it('should_round_trip_json_with_sm4_when_enabled', async () => {
    vi.stubEnv('VITE_APP_API_ENCRYPT_ENABLE', 'true')
    vi.stubEnv('VITE_APP_API_ENCRYPT_ALGORITHM', 'SM4')
    vi.stubEnv('VITE_APP_API_ENCRYPT_SM4_KEY', KEY)
    vi.stubEnv('VITE_APP_API_ENCRYPT_SM4_IV', IV)
    vi.stubEnv('VITE_APP_API_ENCRYPT_SM4_MODE', 'SM4/CBC/PKCS7Padding')
    vi.resetModules()
    const fresh = await import('@/utils/encrypt')
    expect(fresh.ApiEncrypt.isEnabled()).toBe(true)

    const cipher = await fresh.ApiEncrypt.encryptRequest({ id: 7, name: '旅居' })
    expect(cipher).toBeTypeOf('string')
    expect(await fresh.ApiEncrypt.decryptResponse(cipher)).toEqual({ id: 7, name: '旅居' })
  })
})
