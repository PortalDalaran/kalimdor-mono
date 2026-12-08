const { STORAGE_KEYS } = require('./constants');

/** 是否已登录 */
export function isLoggedIn(): boolean {
  return !!wx.getStorageSync(STORAGE_KEYS.ACCESS_TOKEN);
}

/** 写入登录态 */
export function saveToken(data: {
  accessToken?: string;
  refreshToken?: string;
  userId?: number;
}): void {
  if (data.accessToken) wx.setStorageSync(STORAGE_KEYS.ACCESS_TOKEN, data.accessToken);
  if (data.refreshToken) wx.setStorageSync(STORAGE_KEYS.REFRESH_TOKEN, data.refreshToken);
  if (data.userId != null) wx.setStorageSync(STORAGE_KEYS.USER_ID, data.userId);
}

/** 清空登录态 */
export function clearSession(): void {
  wx.removeStorageSync(STORAGE_KEYS.ACCESS_TOKEN);
  wx.removeStorageSync(STORAGE_KEYS.REFRESH_TOKEN);
  wx.removeStorageSync(STORAGE_KEYS.USER_ID);
}

/** 未登录则跳转登录页 */
export function requireLogin(): boolean {
  if (isLoggedIn()) return true;
  wx.navigateTo({ url: '/pages/auth/login/index' });
  return false;
}

module.exports = { isLoggedIn, saveToken, clearSession, requireLogin };
