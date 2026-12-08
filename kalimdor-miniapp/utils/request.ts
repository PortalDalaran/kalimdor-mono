/**
 * 统一网络层：/miniapp-api 前缀、tenant-id、Bearer、CommonResult 解包
 */
const env = require('./env');
const { STORAGE_KEYS } = require('./constants');

export interface RequestOptions {
  url: string;
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE';
  data?: Record<string, unknown> | unknown[];
  header?: Record<string, string>;
  timeout?: number;
  retry?: boolean;
  skipAuthRetry?: boolean;
}

export class BusinessError extends Error {
  code: number;
  data: unknown;
  constructor(code: number, msg?: string, data?: unknown) {
    super(msg || '服务异常');
    this.code = code;
    this.data = data;
  }
}

function baseUrl(): string {
  const override = wx.getStorageSync(STORAGE_KEYS.API_BASE);
  return override || env.baseUrl;
}

function goLogin(): void {
  const pages = getCurrentPages();
  const cur = pages[pages.length - 1];
  const route = cur ? '/' + cur.route : '';
  if (route.indexOf('/pages/auth/login') >= 0) return;
  wx.navigateTo({ url: '/pages/auth/login/index' });
}

export function request<T = any>(options: RequestOptions): Promise<T> {
  const method = (options.method || 'GET').toUpperCase() as RequestOptions['method'];
  const token = wx.getStorageSync(STORAGE_KEYS.ACCESS_TOKEN);
  const header: Record<string, string> = Object.assign(
    {
      'Content-Type': 'application/json',
      'tenant-id': String(env.tenantId || 1)
    },
    options.header || {}
  );
  if (token) {
    header.Authorization = 'Bearer ' + token;
  }

  const doRequest = (retried: boolean): Promise<T> =>
    new Promise((resolve, reject) => {
      wx.request({
        url: baseUrl() + options.url,
        method: method as any,
        data: options.data,
        header,
        timeout: options.timeout || 15000,
        success(res) {
          if (res.statusCode === 401) {
            wx.removeStorageSync(STORAGE_KEYS.ACCESS_TOKEN);
            if (!options.skipAuthRetry) goLogin();
            reject(new BusinessError(401, '未登录'));
            return;
          }
          if (res.statusCode < 200 || res.statusCode >= 300) {
            if (method === 'GET' && options.retry !== false && !retried) {
              doRequest(true).then(resolve, reject);
              return;
            }
            reject(new BusinessError(res.statusCode, 'HTTP ' + res.statusCode));
            return;
          }
          const body = res.data as any;
          if (body && typeof body.code === 'number') {
            if (body.code === 0) {
              resolve(body.data as T);
              return;
            }
            if (body.code === 401) {
              wx.removeStorageSync(STORAGE_KEYS.ACCESS_TOKEN);
              if (!options.skipAuthRetry) goLogin();
            }
            reject(new BusinessError(body.code, body.msg || '业务错误', body.data));
            return;
          }
          resolve(body as T);
        },
        fail(err) {
          if (method === 'GET' && options.retry !== false && !retried) {
            doRequest(true).then(resolve, reject);
            return;
          }
          reject(err);
        }
      });
    });

  return doRequest(false);
}

module.exports = { request, BusinessError };
