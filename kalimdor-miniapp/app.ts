App({
  globalData: {
    userInfo: null as WechatMiniprogram.UserInfo | null
  },
  onLaunch() {
    // 联调：wx.setStorageSync('km_api_base', 'http://localhost:10101/miniapp-api')
  }
});
