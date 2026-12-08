# 1. 包规划


项目名称： kalimdor-server

分包原则：

- 先按功能划分
- 基础配置、公共部分放入 framework
    - 基础pojo,基本类等放 core
    - 工具类放 commons
    - 其它的根据实际情况，从core分离扩展性为单独的包
- 基础功能
    - 鉴权
    - 启动主项目
- 业务功能
    - 

| 包名           | 子包        | 说明                                          |                            |
|--------------|-----------|---------------------------------------------|----------------------------|
| dependencies |           | 基础 bom 文件，管理整个项目的依赖版本                       | kalimdor-dependencies      |
| framework    |           | 框架                                          | kalimdor-framework         |
|              | core      | 共性基础组件、定义pojo、基本类等                          | kalimdor-core              |
|              | commons   | 公共工具类包                                      | kalimdor-commons           |
|              | fio       | 文件操作拓展包，excel、word、pdf文件导入导出操作组件            | kalimdor-fio               |
|              | oss       | 对象存储拓展包，支持local、ftp、sftp、db、s3协议的云存储        | kalimdor-oss               |
| starters     |           | Spring Boot 集成层，包含所有 spring-boot-starter 模块 | kalimdor-starters          |
|              | crypt     | 加密拓展包，提供RSA、DES、AES MD5、SHA256、SM2、SM3、SM4等 | kalimdor-crypt-starter     |
|              | dp        | 数据权限拓展包                                     | kalimdor-dp-starter        |
|              | job       | 任务拓展包                                       | kalimdor-job-starter       |
|              | mq        | 消息队列拓展包，支持 Redis、RabbitMQ、Kafka             | kalimdor-mq-starter        |
|              | mybatis   | orm配置Mybatis拓展包                             | kalimdor-mybatis-starter   |
|              | redis     | Redis拓展包                                    | kalimdor-redis-starter     |
|              | security  | spring security拓展包                          | kalimdor-security-starter  |
|              | tenant    | 多租户拓展包                                      | kalimdor-tenant-starter    |
|              | web       | spring web 拓展包                              | kalimdor-web-starter       |
|              | websocket | WebSocket拓展包                                | kalimdor-websocket-starter |
| launcher     |           | 启动主项目                                       | kalimdor-launcher          |
| modules      |           | 业务模块层                                       | kalimdor-modules           |
|              | auth      | 鉴权模块，包括验证码、登录鉴权、OAuth                       | kalimdor-auth              |
|              | system    | 系统管理模块，包括：用户、RBAC对象、租户、                     | kalimdor-system            |
|              | infra     | 基础模块，包括：字典、文件                               | kalimdor-infra             |
|              | sample    | 金样例模块，新业务照此抄                                | kalimdor-sample            |

# 2.
