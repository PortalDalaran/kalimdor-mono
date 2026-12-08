import axios, { AxiosError, AxiosInstance, AxiosResponse, InternalAxiosRequestConfig } from 'axios'

import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import qs from 'qs'
import { config } from '@/config/axios/config'
import {
  getAccessToken,
  getRefreshToken,
  getTenantId,
  getVisitTenantId,
  removeToken,
  setToken
} from '@/utils/auth'
import errorCode from './errorCode'

import { resetRouter } from '@/router'
import { deleteUserCache } from '@/hooks/web/useCache'
import { useI18n } from '@/hooks/web/useI18n'
import { ApiEncrypt } from '@/utils/encrypt'

const tenantEnable = import.meta.env.VITE_APP_TENANT_ENABLE
const { result_code, base_url, request_timeout } = config

// 需要忽略的提示。忽略后，自动 Promise.reject('error')
const ignoreMsgs = [
  '无效的刷新令牌', // 刷新令牌被删除时，不用提示
  '刷新令牌已过期' // 使用刷新令牌，刷新获取新的访问令牌时，结果因为过期失败，此时需要忽略。否则，会导致继续 401，无法跳转到登出界面
]
// 是否显示重新登录
export const isRelogin = { show: false }
// Axios 无感知刷新令牌，参考 https://www.dashingdog.cn/article/11 与 https://segmentfault.com/a/1190000020210980 实现
/** 401 刷新期间挂起的请求：刷新成功则回放，刷新失败则 reject，避免 Promise 永久 pending */
interface PendingRequest {
  retry: () => void
  reject: (reason?: unknown) => void
}
let requestList: PendingRequest[] = []
// 是否正在刷新中
let isRefreshToken = false

/** 刷新失败时立即拒绝队列中的请求，防止路由守卫等 await 永久阻塞 */
const rejectRequestQueue = (reason: unknown) => {
  requestList.forEach(({ reject }) => reject(reason))
  requestList = []
}

/** 刷新成功后回放队列中的请求 */
const replayRequestQueue = () => {
  requestList.forEach(({ retry }) => retry())
  requestList = []
}
// 请求白名单，无须 token 的接口
const whiteList: string[] = ['/login', '/refresh-token']
// ApiEncrypt 统一例外名单（上传走 isUploadRequest，勿在此跳过响应解密）
const encryptExcludeList: string[] = [
  '/auth/login',
  '/auth/logout',
  '/auth/refresh-token',
  '/auth/large-token-login',
  '/auth/access-token-login',
  '/auth/captcha/get',
  '/auth/captcha/check',
  'auth/captcha/get',
  'auth/captcha/check',
  '/system/tenant/get-id-by-name',
  '/system/tenant/get-by-website'
]
const ENCRYPT_QUERY_PARAM = '_enc'
const ENCRYPTED_DATA_FIELD = 'encryptedData'
const ENCRYPT_TIMESTAMP_FIELD = 'timestamp'

const getContentType = (config: InternalAxiosRequestConfig): string => {
  return String(config.headers?.['Content-Type'] || config.headers?.['content-type'] || '')
}

const getRequestPath = (url?: string): string => {
  return (url || '').split('?')[0]
}

const matchExcludeUrl = (url?: string): boolean => {
  const path = getRequestPath(url)
  return encryptExcludeList.some((pattern) => {
    if (pattern.endsWith('/**')) {
      return path.startsWith(pattern.slice(0, -3))
    }
    return path === pattern || path.startsWith(pattern + '/')
  })
}

const isUploadRequest = (config: InternalAxiosRequestConfig): boolean => {
  const contentType = getContentType(config).toLowerCase()
  return (
    config.data instanceof FormData ||
    contentType.includes('multipart/form-data') ||
    contentType.includes('application/octet-stream')
  )
}

const isBinaryResponseRequest = (config: InternalAxiosRequestConfig): boolean => {
  return config.responseType === 'blob' || config.responseType === 'arraybuffer'
}

const parseUrlQuery = (url?: string): Record<string, any> => {
  const rawUrl = url || ''
  const [, rawQuery = ''] = rawUrl.split('?')
  return rawQuery ? qs.parse(rawQuery, { allowDots: true }) : {}
}

const stripUrlQuery = (url?: string): string | undefined => {
  return (url || '').split('?')[0]
}

/** 去掉空值。保留 0、false 和空字符串，只丢掉未填写的条件。 */
const compactQueryParams = (params: Record<string, any>): Record<string, any> => {
  return Object.fromEntries(
    Object.entries(params).filter(([, value]) => value !== undefined && value !== null)
  )
}

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: base_url, // api 的 base_url
  timeout: request_timeout, // 请求超时时间
  withCredentials: false, // 禁用 Cookie 等信息
  // 自定义参数序列化函数
  paramsSerializer: (params) => {
    return qs.stringify(params, { allowDots: true })
  }
})

// request拦截器
service.interceptors.request.use(
  async (config: InternalAxiosRequestConfig) => {
    // 是否需要设置 token
    let isToken = (config!.headers || {}).isToken === false
    whiteList.some((v) => {
      if (config.url && config.url.indexOf(v) > -1) {
        return (isToken = false)
      }
    })
    if (getAccessToken() && !isToken) {
      config.headers.Authorization = 'Bearer ' + getAccessToken() // 让每个请求携带自定义token
    }
    // 设置租户
    if (tenantEnable && tenantEnable === 'true') {
      const tenantId = getTenantId()
      if (tenantId) config.headers['tenant-id'] = tenantId
      // 只有登录时，才设置 visit-tenant-id 访问租户
      const visitTenantId = getVisitTenantId()
      if (config.headers.Authorization && visitTenantId) {
        config.headers['visit-tenant-id'] = visitTenantId
      }
    }
    const method = config.method?.toUpperCase()
    // 防止 GET 请求缓存
    if (method === 'GET') {
      config.headers['Cache-Control'] = 'no-cache'
      config.headers['Pragma'] = 'no-cache'
    }
    // 默认开启 API 加密，命中统一例外时跳过
    const shouldSkipEncrypt =
      !ApiEncrypt.isEnabled() || matchExcludeUrl(config.url) || isUploadRequest(config)
    if (!shouldSkipEncrypt) {
      try {
        if (method === 'GET' && config.url) {
          const queryParams = compactQueryParams({
            ...parseUrlQuery(config.url),
            ...((config.params as Record<string, any> | undefined) || {})
          })
          config.url = stripUrlQuery(config.url)
          config.params = undefined
          // 空条件不要包成 _enc。JSON.stringify 会丢掉 undefined，密文解开后是 {}，
          // 服务端若退回原始 query，会把 _enc 当成查询字段。
          if (Object.keys(queryParams).length > 0) {
            const encryptedData = await ApiEncrypt.encryptRequest(JSON.stringify(queryParams))
            config.params = { [ENCRYPT_QUERY_PARAM]: encryptedData }
            config.headers[ApiEncrypt.getEncryptHeader()] = 'true'
          }
        } else if (
          (method === 'POST' || method === 'PUT' || method === 'DELETE' || method === 'PATCH') &&
          config.data != null &&
          config.data !== ''
        ) {
          const contentType = getContentType(config).toLowerCase()
          if (!contentType || contentType.includes('application/json')) {
            const plaintext =
              typeof config.data === 'string' ? config.data : JSON.stringify(config.data)
            const encryptedData = await ApiEncrypt.encryptRequest(plaintext)
            config.data = {
              [ENCRYPTED_DATA_FIELD]: encryptedData,
              [ENCRYPT_TIMESTAMP_FIELD]: Date.now()
            }
            config.headers['Content-Type'] = 'application/json'
            config.headers['content-type'] = 'application/json'
            config.headers[ApiEncrypt.getEncryptHeader()] = 'true'
          }
        }
      } catch (error) {
        console.error('请求数据加密失败:', error)
        throw error
      }
    }
    return config
  },
  (error: AxiosError) => {
    // Do something with request error
    console.log(error) // for debug
    return Promise.reject(error)
  }
)

// response 拦截器
service.interceptors.response.use(
  async (response: AxiosResponse<any>) => {
    let { data } = response
    const config = response.config
    if (!data) {
      // 返回“[HTTP]请求没有返回值”;
      throw new Error()
    }

    // 检查是否需要解密响应数据
    // 上传：请求体已按 multipart 跳过加密，但若服务端仍返回密文，这里仍要解密
    const shouldSkipDecrypt =
      !ApiEncrypt.isEnabled() ||
      (matchExcludeUrl(config.url) && !isUploadRequest(config)) ||
      isBinaryResponseRequest(config) ||
      !!response.headers['content-disposition']

    if (!shouldSkipDecrypt && typeof data === 'string') {
      try {
        data = await ApiEncrypt.decryptResponse(data)
      } catch (error) {
        console.error('响应数据解密失败:', error)
        throw new Error('响应数据解密失败: ' + (error as Error).message)
      }
    }

    const { t } = useI18n()
    // 未设置状态码则默认成功状态
    // 二进制数据则直接返回，例如说 Excel 导出
    if (
      response.request.responseType === 'blob' ||
      response.request.responseType === 'arraybuffer'
    ) {
      // 注意：如果导出的响应为 json，说明可能失败了，不直接返回进行下载
      if (response.data.type !== 'application/json') {
        return response.data
      }
      data = await new Response(response.data).json()
    }
    const code = data.code || result_code
    // 获取错误信息
    const msg = data.msg || errorCode[code] || errorCode['default']
    if (ignoreMsgs.indexOf(msg) !== -1) {
      // 如果是忽略的错误码，直接返回 msg 异常
      return Promise.reject(msg)
    } else if (code === 401) {
      // 如果未认证，并且未进行刷新令牌，说明可能是访问令牌过期了
      if (!isRefreshToken) {
        isRefreshToken = true
        // 1. 如果获取不到刷新令牌，则只能执行登出操作
        if (!getRefreshToken()) {
          rejectRequestQueue('刷新令牌不存在')
          return handleAuthorized()
        }
        // 2. 进行刷新访问令牌
        try {
          const refreshTokenRes = await refreshToken()
          // 2.1 刷新成功，则回放队列的请求 + 当前请求
          setToken(refreshTokenRes.data.data)
          config.headers!.Authorization = 'Bearer ' + getAccessToken()
          replayRequestQueue()
          return service(config)
        } catch (e) {
          // 网络异常 / 请求超时：只提示，不当成登录过期
          if (isNetworkOrTimeoutError(e)) {
            rejectRequestQueue(e)
            showNetworkOrTimeoutError(e)
            return Promise.reject(e)
          }
          const refreshMsg = getErrorMessage(e)
          rejectRequestQueue(refreshMsg || e)
          // 刷新令牌无效或已过期（含打开站点自动登录）：直接回登录页
          if (
            ignoreMsgs.includes(refreshMsg) ||
            refreshMsg.includes('刷新令牌') ||
            (axios.isAxiosError(e) && e.response?.status === 401)
          ) {
            return handleAuthorized()
          }
          ElNotification.error({ title: refreshMsg || '刷新令牌失败' })
          return Promise.reject(e)
        } finally {
          isRefreshToken = false
        }
      } else {
        // 添加到队列，等待刷新获取到新的令牌
        return new Promise((resolve, reject) => {
          requestList.push({
            retry: () =>
              service(config).then((res) => {
                resolve(res)
                return res
              }),
            reject
          })
        })
      }
    } else if (code === 500) {
      ElMessage.error(t('sys.api.errMsg500'))
      return Promise.reject(new Error(msg))
    } else if (code === 901) {
      ElMessage.error({
        offset: 300,
        dangerouslyUseHTMLString: true,
        message: '<div>' + t('sys.api.errMsg901') + '</div>'
      })
      return Promise.reject(new Error(msg))
    } else if (code !== 200) {
      if (msg === '无效的刷新令牌') {
        // hard coding：忽略这个提示，直接登出
        console.log(msg)
        return handleAuthorized()
      } else {
        ElNotification.error({ title: msg })
      }
      return Promise.reject('error')
    } else {
      return data
    }
  },
  (error: AxiosError) => {
    console.log('err' + error) // for debug
    let { message } = error
    const { t } = useI18n()
    if (message === 'Network Error') {
      message = t('sys.api.errorMessage')
    } else if (message.includes('timeout')) {
      message = t('sys.api.apiTimeoutMessage')
    } else if (message.includes('Request failed with status code')) {
      message = t('sys.api.apiRequestFailed') + message.substr(message.length - 3)
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

const refreshToken = async () => {
  try {
    const res = await axios.post(
      base_url + '/auth/refresh-token?refreshToken=' + getRefreshToken(),
      null,
      {
        timeout: request_timeout,
        headers: { 'tenant-id': getTenantId() }
      }
    )
    const payload = res?.data
    // 后端可能 HTTP 200 但业务码 401（刷新令牌已过期 / 无效）
    if (!payload || payload.code !== 200 || !payload.data) {
      return Promise.reject(payload?.msg || '刷新令牌已过期')
    }
    return res
  } catch (error) {
    if (axios.isAxiosError(error) && error.response?.data?.msg) {
      return Promise.reject(error.response.data.msg)
    }
    return Promise.reject(error)
  }
}

const getErrorMessage = (error: unknown): string => {
  if (typeof error === 'string') {
    return error
  }
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as { msg?: string } | undefined
    return data?.msg || error.message || ''
  }
  if (error instanceof Error) {
    return error.message
  }
  return ''
}

const isNetworkOrTimeoutError = (error: unknown): boolean => {
  if (!axios.isAxiosError(error)) {
    return false
  }
  const message = error.message || ''
  return (
    error.code === 'ECONNABORTED' ||
    error.code === 'ERR_NETWORK' ||
    message === 'Network Error' ||
    message.includes('timeout') ||
    !error.response
  )
}

const showNetworkOrTimeoutError = (error: unknown) => {
  const { t } = useI18n()
  const message = getErrorMessage(error)
  const tip =
    message === 'Network Error' ||
    (axios.isAxiosError(error) && !error.response && !message.includes('timeout'))
      ? t('sys.api.errorMessage')
      : t('sys.api.apiTimeoutMessage')
  ElMessageBox.alert(tip, t('common.confirmTitle'), {
    confirmButtonText: t('common.ok'),
    type: 'warning'
  })
}

const handleAuthorized = () => {
  const { t } = useI18n()
  if (!window.location.href.includes('login')) {
    isRelogin.show = true
    resetRouter()
    deleteUserCache()
    removeToken()
    const base = String(import.meta.env.VITE_BASE_PATH || '/').replace(/\/$/, '')
    const redirect = encodeURIComponent(window.location.pathname + window.location.search)
    window.location.href = `${base}/login?redirect=${redirect}`
  }
  return Promise.reject(t('sys.api.timeoutMessage'))
}
export { service }
