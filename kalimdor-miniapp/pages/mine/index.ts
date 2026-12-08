const { isLoggedIn, clearSession } = require('../../utils/auth');

Page({
  data: { loggedIn: false },
  onShow() {
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 2 });
    }
    this.setData({ loggedIn: isLoggedIn() });
  },
  goLogin() {
    wx.navigateTo({ url: '/pages/auth/login/index' });
  },
  doLogout() {
    clearSession();
    this.setData({ loggedIn: false });
    wx.showToast({ title: '已退出', icon: 'none' });
  }
});
