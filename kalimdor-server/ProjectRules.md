# Kalimdor 后端开发规范（精简）

- 包名：`io.github.portaldalaran.kalimdor`
- 业务模块：`*-api` + `*-biz`；Service 继承 `TalonsServiceImpl`（与现有 system 模块一致）
- VO 命名：`XxxSaveReqVO` / `XxxPageReqVO` / `XxxRespVO`
- Mapper：禁止注解 SQL，复杂 SQL 写 `mapper/**/*.xml`
- 新功能：**只许抄** `kalimdor-sample` 金样例
- 端口：10101
- 设计文档：`../kalimdor-design/`
