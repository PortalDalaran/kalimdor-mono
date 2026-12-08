import { JSEncrypt } from 'jsencrypt'
import { sm2, sm4 } from 'sm-crypto'

/**
 * API 加解密工具类
 * 支持 AES、RSA 和 SM4 加密算法
 */

// 从环境变量获取配置
const API_ENCRYPT_ENABLE = import.meta.env.VITE_APP_API_ENCRYPT_ENABLE === 'true'
const API_ENCRYPT_HEADER = import.meta.env.VITE_APP_API_ENCRYPT_HEADER || 'X-Api-Encrypt'
const API_ENCRYPT_ALGORITHM = import.meta.env.VITE_APP_API_ENCRYPT_ALGORITHM || 'AES'
const API_ENCRYPT_REQUEST_KEY = import.meta.env.VITE_APP_API_ENCRYPT_REQUEST_KEY || '' // AES密钥 或 RSA公钥
const API_ENCRYPT_RESPONSE_KEY = import.meta.env.VITE_APP_API_ENCRYPT_RESPONSE_KEY || '' // AES密钥 或 RSA私钥
const API_ENCRYPT_SM4_KEY = import.meta.env.VITE_APP_API_ENCRYPT_SM4_KEY || '' // SM4密钥
const API_ENCRYPT_SM4_IV = import.meta.env.VITE_APP_API_ENCRYPT_SM4_IV || '' // SM4 IV
const API_ENCRYPT_SM4_MODE = import.meta.env.VITE_APP_API_ENCRYPT_SM4_MODE || '' // SM4 Mode
const API_ENCRYPT_SM2_PUBLIC_KEY_X = import.meta.env.VITE_APP_API_ENCRYPT_SM2_PUBLIC_KEY_X || ''
const API_ENCRYPT_SM2_PUBLIC_KEY_Y = import.meta.env.VITE_APP_API_ENCRYPT_SM2_PUBLIC_KEY_Y || ''
const API_ENCRYPT_SM2_PRIVATE_KEY = import.meta.env.VITE_APP_API_ENCRYPT_SM2_PRIVATE_KEY || ''
const API_ENCRYPT_SM2_CIPHER_MODE = Number(
  import.meta.env.VITE_APP_API_ENCRYPT_SM2_CIPHER_MODE || '1'
)
const AES_GCM_IV_LENGTH = 12
const textEncoder = new TextEncoder()
const textDecoder = new TextDecoder()

const bytesToHex = (bytes: Uint8Array): string => {
  return Array.from(bytes, (byte) => byte.toString(16).padStart(2, '0')).join('')
}

const hexToBytes = (hex: string): Uint8Array => {
  if (!hex || hex.length % 2 !== 0 || !/^[0-9a-fA-F]+$/.test(hex)) {
    throw new Error('AES-GCM 密文格式非法')
  }
  const bytes = new Uint8Array(hex.length / 2)
  for (let i = 0; i < hex.length; i += 2) {
    bytes[i / 2] = Number.parseInt(hex.slice(i, i + 2), 16)
  }
  return bytes
}

const hexToBase64 = (hex: string): string => {
  const bytes = hexToBytes(hex)
  let binary = ''
  bytes.forEach((byte) => {
    binary += String.fromCharCode(byte)
  })
  return btoa(binary)
}

const importAesKey = async (key: string): Promise<CryptoKey> => {
  if (!key) {
    throw new Error('AES 密钥不能为空')
  }
  const keyBytes = textEncoder.encode(key)
  if (![16, 24, 32].includes(keyBytes.length)) {
    throw new Error(`AES-GCM 密钥长度必须为 16/24/32 字节，当前长度: ${keyBytes.length}`)
  }
  return crypto.subtle.importKey('raw', keyBytes, { name: 'AES-GCM' }, false, [
    'encrypt',
    'decrypt'
  ])
}

const base64ToHex = (str: string): string => {
  try {
    const raw = atob(str)
    if (raw.length === 16) {
      let hex = ''
      for (let i = 0; i < raw.length; i++) {
        hex += raw.charCodeAt(i).toString(16).padStart(2, '0')
      }
      return hex
    }
    const utf8Bytes = textEncoder.encode(str)
    if (utf8Bytes.length === 16) {
      return bytesToHex(utf8Bytes)
    }
    let hex = ''
    for (let i = 0; i < raw.length; i++) {
      hex += raw.charCodeAt(i).toString(16).padStart(2, '0')
    }
    return hex
  } catch {
    const bytes = textEncoder.encode(str)
    return bytesToHex(bytes)
  }
}
/**
 * AES 加密工具类
 */
export class AES {
  /**
   * AES 加密
   * @param data 要加密的数据
   * @param key 加密密钥
   * @returns 加密后的字符串
   */
  static async encrypt(data: string, key: string): Promise<string> {
    try {
      const cryptoKey = await importAesKey(key)
      const iv = crypto.getRandomValues(new Uint8Array(AES_GCM_IV_LENGTH))
      const encrypted = await crypto.subtle.encrypt(
        { name: 'AES-GCM', iv, tagLength: 128 },
        cryptoKey,
        textEncoder.encode(data)
      )
      const encryptedBytes = new Uint8Array(encrypted)
      const result = new Uint8Array(iv.length + encryptedBytes.length)
      result.set(iv, 0)
      result.set(encryptedBytes, iv.length)
      return bytesToHex(result)
    } catch (error) {
      console.error('AES 加密失败:', error)
      throw error
    }
  }

  /**
   * AES 解密
   * @param encryptedData 加密的数据
   * @param key 解密密钥
   * @returns 解密后的字符串
   */
  static async decrypt(encryptedData: string, key: string): Promise<string> {
    try {
      if (!encryptedData) {
        throw new Error('AES 解密数据不能为空')
      }
      const cryptoKey = await importAesKey(key)
      const encryptedBytes = hexToBytes(encryptedData)
      if (encryptedBytes.length <= AES_GCM_IV_LENGTH) {
        throw new Error('AES-GCM 密文格式非法')
      }
      const iv = encryptedBytes.slice(0, AES_GCM_IV_LENGTH)
      const cipherBytes = encryptedBytes.slice(AES_GCM_IV_LENGTH)
      const decrypted = await crypto.subtle.decrypt(
        { name: 'AES-GCM', iv, tagLength: 128 },
        cryptoKey,
        cipherBytes
      )
      const result = textDecoder.decode(decrypted)
      if (!result) {
        throw new Error('AES 解密结果为空，可能是密钥错误或数据损坏')
      }
      return result
    } catch (error) {
      console.error('AES 解密失败:', error)
      throw error
    }
  }
}

/**
 * RSA 加密工具类
 */
export class RSA {
  /**
   * RSA 加密
   * @param data 要加密的数据
   * @param publicKey 公钥（必需）
   * @returns 加密后的字符串
   */
  static encrypt(data: string, publicKey: string): string | false {
    try {
      if (!publicKey) {
        throw new Error('RSA 公钥不能为空')
      }

      const encryptor = new JSEncrypt()
      encryptor.setPublicKey(publicKey)
      const result = encryptor.encrypt(data)
      if (result === false) {
        throw new Error('RSA 加密失败，可能是公钥格式错误或数据过长')
      }
      return result
    } catch (error) {
      console.error('RSA 加密失败:', error)
      throw error
    }
  }

  /**
   * RSA 解密
   * @param encryptedData 加密的数据
   * @param privateKey 私钥（必需）
   * @returns 解密后的字符串
   */
  static decrypt(encryptedData: string, privateKey: string): string | false {
    try {
      if (!privateKey) {
        throw new Error('RSA 私钥不能为空')
      }
      if (!encryptedData) {
        throw new Error('RSA 解密数据不能为空')
      }

      const encryptor = new JSEncrypt()
      encryptor.setPrivateKey(privateKey)
      const result = encryptor.decrypt(encryptedData)
      if (result === false) {
        throw new Error('RSA 解密失败，可能是私钥错误或数据损坏')
      }
      return result
    } catch (error) {
      console.error('RSA 解密失败:', error)
      throw error
    }
  }
}

/**
 * SM4 加密工具类
 */
export class SM4 {
  /**
   * 将 Base64 字符串解码并格式化为 sm-crypto 需要的 16 进制字符串，同时支持普通字符串
   */

  private static resolveMode(mode?: string): {
    cipherMode: 'cbc' | 'ecb' | 'gcm'
    padding: string
  } {
    if (!mode) {
      return { cipherMode: 'ecb', padding: 'pkcs#7' }
    }
    const parts = mode.split('/')
    const cipherMode = (parts[1] || 'ecb').trim().toLowerCase()
    const paddingRaw = (parts[2] || 'PKCS7Padding').trim().toLowerCase()
    const padding =
      paddingRaw === 'nopadding' ? 'none' : paddingRaw === 'pkcs5padding' ? 'pkcs#5' : 'pkcs#7'
    if (cipherMode === 'cbc') {
      return { cipherMode: 'cbc', padding }
    }
    if (cipherMode === 'gcm') {
      return { cipherMode: 'gcm', padding }
    }
    return { cipherMode: 'ecb', padding }
  }
  private static normalizeCipherText(encryptedData: string): string {
    if (/^[0-9a-fA-F]+$/.test(encryptedData) && encryptedData.length % 2 === 0) {
      return encryptedData
    }
    try {
      const raw = atob(encryptedData)
      let hex = ''
      for (let i = 0; i < raw.length; i++) {
        hex += raw.charCodeAt(i).toString(16).padStart(2, '0')
      }
      return hex
    } catch {
      return encryptedData
    }
  }

  /**
   * SM4 加密
   * @param data 要加密的数据
   * @param key 加密密钥
   * @param iv 初始化向量
   * @param mode 加密模式
   * @returns 加密后的字符串
   */
  static encrypt(data: string, key: string, iv?: string, mode?: string): string {
    try {
      if (!key) {
        throw new Error('SM4 密钥不能为空')
      }
      const hexKey = base64ToHex(key)
      if (hexKey.length !== 32) {
        throw new Error('SM4 密钥长度必须为 16 字节')
      }
      const options: any = {}
      const { cipherMode, padding } = this.resolveMode(mode)
      if (cipherMode === 'gcm') {
        throw new Error(
          '当前 sm-crypto 不支持 SM4-GCM，请改为 SM4/CBC/PKCS7Padding 或更换前端加密库'
        )
      }
      if (cipherMode === 'cbc') {
        const hexIv = base64ToHex(iv || '')
        if (hexIv.length !== 32) {
          throw new Error('SM4 CBC 模式下 IV 长度必须为 16 字节')
        }
        options.mode = 'cbc'
        options.iv = hexIv
      }
      options.padding = padding
      const encryptedHex = sm4.encrypt(data, hexKey, options)
      return hexToBase64(encryptedHex)
    } catch (error) {
      console.error('SM4 加密失败:', error)
      throw error
    }
  }

  /**
   * SM4 解密
   * @param encryptedData 加密的数据
   * @param key 解密密钥
   * @param iv 初始化向量
   * @param mode 加密模式
   * @returns 解密后的字符串
   */
  static decrypt(encryptedData: string, key: string, iv?: string, mode?: string): string {
    try {
      if (!key) {
        throw new Error('SM4 密钥不能为空')
      }
      if (!encryptedData) {
        throw new Error('SM4 解密数据不能为空')
      }
      const hexKey = base64ToHex(key)
      if (hexKey.length !== 32) {
        throw new Error('SM4 密钥长度必须为 16 字节')
      }
      const options: any = {}
      const { cipherMode, padding } = this.resolveMode(mode)
      if (cipherMode === 'gcm') {
        throw new Error(
          '当前 sm-crypto 不支持 SM4-GCM，请改为 SM4/CBC/PKCS7Padding 或更换前端加密库'
        )
      }
      if (cipherMode === 'cbc') {
        const hexIv = base64ToHex(iv || '')
        if (hexIv.length !== 32) {
          throw new Error('SM4 CBC 模式下 IV 长度必须为 16 字节')
        }
        options.mode = 'cbc'
        options.iv = hexIv
      }
      const cipherText = this.normalizeCipherText(encryptedData)
      options.padding = padding
      try {
        return sm4.decrypt(cipherText, hexKey, options)
      } catch (error) {
        if (padding !== 'none') {
          options.padding = 'none'
          return sm4.decrypt(cipherText, hexKey, options)
        }
        throw error
      }
    } catch (error) {
      console.error('SM4 解密失败:', error)
      throw error
    }
  }
}

export class SM2 {
  private static normalizePrivateKey(privateKey: string): string {
    const hex = base64ToHex(privateKey)
    if (hex.length > 64) {
      return hex.slice(-64)
    }
    return hex.padStart(64, '0')
  }

  private static normalizeCipherText(encryptedData: string): string {
    const trimHexPrefix = (hex: string): string => {
      if (hex.startsWith('04') && hex.length > 130) {
        return hex.slice(2)
      }
      return hex
    }
    if (/^[0-9a-fA-F]+$/.test(encryptedData) && encryptedData.length % 2 === 0) {
      return trimHexPrefix(encryptedData)
    }
    try {
      const raw = atob(encryptedData)
      let hex = ''
      for (let i = 0; i < raw.length; i++) {
        hex += raw.charCodeAt(i).toString(16).padStart(2, '0')
      }
      return trimHexPrefix(hex)
    } catch {
      return encryptedData
    }
  }

  private static buildPublicKey(publicKeyX: string, publicKeyY: string): string {
    const xHex = base64ToHex(publicKeyX).padStart(64, '0').slice(-64)
    const yHex = base64ToHex(publicKeyY).padStart(64, '0').slice(-64)
    return `04${xHex}${yHex}`
  }

  static encrypt(data: string, publicKeyX: string, publicKeyY: string): string {
    try {
      if (!publicKeyX || !publicKeyY) {
        throw new Error('SM2 公钥参数不能为空')
      }
      const publicKey = this.buildPublicKey(publicKeyX, publicKeyY)
      return sm2.doEncrypt(data, publicKey, API_ENCRYPT_SM2_CIPHER_MODE)
    } catch (error) {
      console.error('SM2 加密失败:', error)
      throw error
    }
  }

  static decrypt(encryptedData: string, privateKey: string): string {
    try {
      if (!privateKey) {
        throw new Error('SM2 私钥不能为空')
      }
      if (!encryptedData) {
        throw new Error('SM2 解密数据不能为空')
      }
      const privateKeyHex = this.normalizePrivateKey(privateKey)
      const cipherText = this.normalizeCipherText(encryptedData)
      let result = sm2.doDecrypt(cipherText, privateKeyHex, API_ENCRYPT_SM2_CIPHER_MODE)
      if (!result) {
        const fallbackMode = API_ENCRYPT_SM2_CIPHER_MODE === 1 ? 0 : 1
        result = sm2.doDecrypt(cipherText, privateKeyHex, fallbackMode)
      }
      if (!result) {
        throw new Error('SM2 解密失败')
      }
      return result
    } catch (error) {
      console.error('SM2 解密失败:', error)
      throw error
    }
  }
}

/**
 * API 加解密主类
 */
export class ApiEncrypt {
  /**
   * 当前是否启用 ApiEncrypt
   */
  static isEnabled(): boolean {
    return API_ENCRYPT_ENABLE
  }

  /**
   * 获取加密头名称
   */
  static getEncryptHeader(): string {
    return API_ENCRYPT_HEADER
  }

  /**
   * 加密请求数据
   * @param data 要加密的数据
   * @returns 加密后的数据
   */
  static async encryptRequest(data: any): Promise<string> {
    if (!this.isEnabled()) {
      return data
    }

    try {
      const jsonData = typeof data === 'string' ? data : JSON.stringify(data)

      if (API_ENCRYPT_ALGORITHM.toUpperCase() === 'AES') {
        if (!API_ENCRYPT_REQUEST_KEY) {
          throw new Error('AES 请求加密密钥未配置')
        }
        return await AES.encrypt(jsonData, API_ENCRYPT_REQUEST_KEY)
      } else if (API_ENCRYPT_ALGORITHM.toUpperCase() === 'RSA') {
        if (!API_ENCRYPT_REQUEST_KEY) {
          throw new Error('RSA 公钥未配置')
        }
        const result = RSA.encrypt(jsonData, API_ENCRYPT_REQUEST_KEY)
        if (result === false) {
          throw new Error('RSA 加密失败')
        }
        return result
      } else if (API_ENCRYPT_ALGORITHM.toUpperCase() === 'SM4') {
        if (!API_ENCRYPT_SM4_KEY) {
          throw new Error('SM4 请求加密密钥未配置')
        }
        return SM4.encrypt(jsonData, API_ENCRYPT_SM4_KEY, API_ENCRYPT_SM4_IV, API_ENCRYPT_SM4_MODE)
      } else if (API_ENCRYPT_ALGORITHM.toUpperCase() === 'SM2') {
        if (!API_ENCRYPT_SM2_PUBLIC_KEY_X || !API_ENCRYPT_SM2_PUBLIC_KEY_Y) {
          throw new Error('SM2 公钥参数未配置')
        }
        return SM2.encrypt(jsonData, API_ENCRYPT_SM2_PUBLIC_KEY_X, API_ENCRYPT_SM2_PUBLIC_KEY_Y)
      } else {
        throw new Error(`不支持的加密算法: ${API_ENCRYPT_ALGORITHM}`)
      }
    } catch (error) {
      console.error('请求数据加密失败:', error)
      throw error
    }
  }

  /**
   * 解密响应数据
   * @param encryptedData 加密的响应数据
   * @returns 解密后的数据
   */
  static async decryptResponse(encryptedData: string): Promise<any> {
    if (!this.isEnabled()) {
      return encryptedData
    }

    try {
      let decryptedData: string | false = ''
      if (API_ENCRYPT_ALGORITHM.toUpperCase() === 'AES') {
        if (!API_ENCRYPT_RESPONSE_KEY) {
          throw new Error('AES 响应解密密钥未配置')
        }
        decryptedData = await AES.decrypt(encryptedData, API_ENCRYPT_RESPONSE_KEY)
      } else if (API_ENCRYPT_ALGORITHM.toUpperCase() === 'RSA') {
        if (!API_ENCRYPT_RESPONSE_KEY) {
          throw new Error('RSA 私钥未配置')
        }
        decryptedData = RSA.decrypt(encryptedData, API_ENCRYPT_RESPONSE_KEY)
        if (decryptedData === false) {
          throw new Error('RSA 解密失败')
        }
      } else if (API_ENCRYPT_ALGORITHM.toUpperCase() === 'SM4') {
        if (!API_ENCRYPT_SM4_KEY) {
          throw new Error('SM4 响应解密密钥未配置')
        }
        decryptedData = SM4.decrypt(
          encryptedData,
          API_ENCRYPT_SM4_KEY,
          API_ENCRYPT_SM4_IV,
          API_ENCRYPT_SM4_MODE
        )
      } else if (API_ENCRYPT_ALGORITHM.toUpperCase() === 'SM2') {
        if (!API_ENCRYPT_SM2_PRIVATE_KEY) {
          throw new Error('SM2 私钥未配置')
        }
        decryptedData = SM2.decrypt(encryptedData, API_ENCRYPT_SM2_PRIVATE_KEY)
      } else {
        throw new Error(`不支持的解密算法: ${API_ENCRYPT_ALGORITHM}`)
      }

      if (!decryptedData) {
        throw new Error('解密结果为空')
      }

      // 尝试解析为 JSON，如果失败则返回原字符串
      try {
        return JSON.parse(decryptedData)
      } catch {
        return decryptedData
      }
    } catch (error) {
      console.error('响应数据解密失败:', error)
      throw error
    }
  }
}
