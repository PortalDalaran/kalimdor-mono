import { describe, expect, it } from 'vitest'
import { decrypt, encrypt } from '@/utils/jsencrypt'

/**
 * P1：登录表单「记住我」用的 RSA 加解密。
 * 使用源码内置的那对示例密钥，不依赖环境变量、不依赖网络。
 */
describe('utils/jsencrypt RSA 加解密', () => {
  it('should_round_trip_ascii_plaintext', () => {
    const cipher = encrypt('hello-123')
    expect(cipher).toBeTypeOf('string')
    expect(cipher).not.toBe('hello-123')
    expect(decrypt(cipher as string)).toBe('hello-123')
  })

  it('should_round_trip_chinese_plaintext', () => {
    const cipher = encrypt('你好，旅居')
    expect(decrypt(cipher as string)).toBe('你好，旅居')
  })

  it('should_produce_different_ciphertext_for_same_plaintext', () => {
    // PKCS#1 v1.5 随机填充，两次密文不应相同
    expect(encrypt('same-text')).not.toBe(encrypt('same-text'))
  })

  it('should_return_no_result_when_ciphertext_is_invalid', () => {
    // JSEncrypt 3.x 解密失败实际返回 null（不是 false），这里固化真实契约
    expect(decrypt('not-a-valid-cipher')).toBeFalsy()
  })

  it('should_encrypt_empty_string', () => {
    const cipher = encrypt('')
    expect(cipher).toBeTypeOf('string')
    expect(decrypt(cipher as string)).toBe('')
  })
})
