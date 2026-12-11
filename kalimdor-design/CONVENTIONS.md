# 文档规范与 AI 开发操作步骤

**版本**：v1.0  
**日期**：2026-09-11  
**适用范围**：`kalimdor-design` 与所有在本脚手架上使用 AI 的开发者

## 1. 事实源优先级

1. 运行代码  
2. `current/` 模块文档与 SQL  
3. `topics/` 专题方案  
4. `history/` / `archive/` 只读

冲突时改文档、不改代码（除非确认代码错误）。

## 2. 目录职责

| 路径 | 职责 |
|---|---|
| `current/00-overview.md` | 总设计 |
| `current/framework-utils.md` | 后端工具类索引（framework、starters、模块；场景、类、方法名） |
| `current/ui-visual.md` | 界面视觉索引（星光之地） |
| `current/ui-visual-miniapp.md` | 小程序令牌源 |
| `current/ui-visual-admin.md` | 管理端映射 classic 壳 |
| `current/modules/{module}.md` | 模块设计 |
| `current/sql/{module}.sql` | 建表脚本 |
| `topics/` | 方案草案 |
| `history/` | 全量整理留档，永不改 |

## 3. 模块文档模板

固定 §0–§8（阅读指引、职责、功能、领域模型、接口、端侧、字典错误码、缺口、变更记录）。  
§2 给人看；§3–§6 给 AI 写代码用。

## 4. 编号

- F：`F-{AUTH|SYS|INFRA|SAMPLE|MEMBER}-{三位}`  
- CH：`CH-{YYYYMMDD}-{两位}`

## 5. AI 操作

直接描述需求即可；改完自动回写。新功能先讨论再落文档再写代码。周期性说「更新整理文档」。

## 6. 硬约束

1. 改 DO 字段 → 同步 sql + §3  
2. 改接口 → 同步 §4 + §5  
3. 冲突以代码为准  
4. 旧决策标作废不删除
