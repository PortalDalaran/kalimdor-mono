Component({
  data: {
    selected: 0,
    list: [
      { pagePath: '/pages/index/index', text: '首页' },
      { pagePath: '/pages/sample/list/index', text: '示例' },
      { pagePath: '/pages/mine/index', text: '我的' }
    ]
  },
  methods: {
    switchTab(e: WechatMiniprogram.TouchEvent) {
      const path = e.currentTarget.dataset.path as string;
      const index = e.currentTarget.dataset.index as number;
      wx.switchTab({ url: path });
      this.setData({ selected: index });
    }
  }
});
