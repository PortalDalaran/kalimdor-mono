const { sendSmsCode, loginSms, SMS_SCENE } = require('../../../services/auth');
const { saveToken } = require('../../../utils/auth');

Page({
  data: {
    mobile: '',
    code: '',
    loading: false,
    sending: false,
    countdown: 60
  },
  onMobile(e: WechatMiniprogram.Input) {
    this.setData({ mobile: e.detail.value });
  },
  onCode(e: WechatMiniprogram.Input) {
    this.setData({ code: e.detail.value });
  },
  /** 发送验证码 */
  sendCode() {
    const mobile = this.data.mobile;
    if (!/^1\d{10}$/.test(mobile)) {
      wx.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }
    this.setData({ sending: true, countdown: 60 });
    sendSmsCode(mobile, SMS_SCENE.MINIAPP_LOGIN)
      .then(() => wx.showToast({ title: '已发送', icon: 'none' }))
      .catch((err: any) => wx.showToast({ title: (err && err.message) || '发送失败', icon: 'none' }));
    const timer = setInterval(() => {
      const n = this.data.countdown - 1;
      if (n <= 0) {
        clearInterval(timer);
        this.setData({ sending: false, countdown: 60 });
      } else {
        this.setData({ countdown: n });
      }
    }, 1000);
  },
  /** 短信登录 */
  doLogin() {
    const { mobile, code } = this.data;
    if (!mobile || !code) {
      wx.showToast({ title: '请填写手机号和验证码', icon: 'none' });
      return;
    }
    this.setData({ loading: true });
    loginSms(mobile, code)
      .then((res: any) => {
        saveToken(res || {});
        wx.showToast({ title: '登录成功', icon: 'success' });
        setTimeout(() => wx.navigateBack({ fail: () => wx.switchTab({ url: '/pages/mine/index' }) }), 500);
      })
      .catch((err: any) => wx.showToast({ title: (err && err.message) || '登录失败', icon: 'none' }))
      .finally(() => this.setData({ loading: false }));
  }
});
