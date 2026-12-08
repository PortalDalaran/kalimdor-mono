/**
 * 小程序会员认证 API（/member/auth）
 */
const { request } = require('../utils/request');

export const SMS_SCENE = {
  MINIAPP_LOGIN: 11,
  MINIAPP_REGISTER: 12,
  MINIAPP_BIND: 13,
  MINIAPP_RESET_PASSWORD: 14
};

/** 发送短信验证码 */
export function sendSmsCode(mobile: string, scene: number = SMS_SCENE.MINIAPP_LOGIN): Promise<void> {
  return request({
    url: '/member/auth/send-sms-code',
    method: 'POST',
    data: { mobile, scene },
    retry: false,
    skipAuthRetry: true
  });
}

/** 短信登录 */
export function loginSms(mobile: string, code: string): Promise<any> {
  return request({
    url: '/member/auth/login-sms',
    method: 'POST',
    data: { mobile, code },
    retry: false,
    skipAuthRetry: true
  });
}

/** 登出 */
export function logout(): Promise<void> {
  return request({ url: '/member/auth/logout', method: 'POST', retry: false });
}

module.exports = { SMS_SCENE, sendSmsCode, loginSms, logout };
