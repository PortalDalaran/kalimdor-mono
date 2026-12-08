const { getSampleItemList } = require('../../../services/sample');

Page({
  data: {
    loading: true,
    error: '',
    list: [] as any[]
  },
  onShow() {
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 1 });
    }
    this.loadList();
  },
  /** 拉取已发布列表 */
  loadList() {
    this.setData({ loading: true, error: '' });
    getSampleItemList(20)
      .then((list: any[]) => {
        this.setData({ list: list || [], loading: false });
      })
      .catch((err: any) => {
        this.setData({
          loading: false,
          error: (err && err.message) || '加载失败（后端未就绪时可忽略）',
          list: []
        });
      });
  },
  goDetail(e: WechatMiniprogram.TouchEvent) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/sample/detail/index?id=' + id });
  }
});
