const { getSampleItemDetail } = require('../../../services/sample');

Page({
  data: {
    loading: true,
    error: '',
    item: {} as any
  },
  onLoad(query: Record<string, string | undefined>) {
    const id = Number(query.id || 0);
    if (!id) {
      this.setData({ loading: false, error: '缺少 id' });
      return;
    }
    getSampleItemDetail(id)
      .then((item: any) => this.setData({ item, loading: false }))
      .catch((err: any) =>
        this.setData({ loading: false, error: (err && err.message) || '加载失败' })
      );
  }
});
