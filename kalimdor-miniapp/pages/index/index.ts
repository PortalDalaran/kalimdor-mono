Page({
  onShow() {
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 0 });
    }
  },
  goSample() {
    wx.switchTab({ url: '/pages/sample/list/index' });
  }
});
