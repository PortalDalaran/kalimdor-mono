/** 环境：默认指向本地 launcher 10101 */
const PROFILES = {
  develop: {
    name: 'develop',
    baseUrl: 'http://localhost:10101/miniapp-api'
  },
  trial: {
    name: 'trial',
    baseUrl: 'http://localhost:10101/miniapp-api'
  },
  release: {
    name: 'release',
    baseUrl: 'http://localhost:10101/miniapp-api'
  }
};

function profile() {
  let envVersion = 'develop';
  try {
    const info = wx.getAccountInfoSync();
    envVersion = (info && info.miniProgram && info.miniProgram.envVersion) || 'develop';
  } catch (e) {}
  return PROFILES[envVersion] || PROFILES.develop;
}

module.exports = {
  get name() {
    return profile().name;
  },
  get baseUrl() {
    return profile().baseUrl;
  },
  tenantId: 1
};
