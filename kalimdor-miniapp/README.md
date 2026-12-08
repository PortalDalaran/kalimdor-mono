# kalimdor-miniapp

Kalimdor 微信小程序壳：首页 / 示例列表详情 / 我的 / 登录。

## 快速开始

1. 微信开发者工具导入本目录
2. AppID 选测试号（`touristappid`）
3. `npm install` 后可选「构建 npm」（当前壳无原生依赖，可跳过）
4. 联调后端：Console 执行  
   `wx.setStorageSync('km_api_base', 'http://localhost:10101/miniapp-api')`

## 金样例

- `services/sample.ts` + `pages/sample/**` 对齐后端 `/miniapp-api/sample/item/**`
- 新功能照此抄，不要另起请求封装
