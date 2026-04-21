# 电商秒杀系统

基于 Spring Cloud Alibaba 的高并发电商秒杀系统

## 技术栈

### 核心框架
- **Spring Boot 3.2.4** - 快速开发框架
- **Spring Cloud 2023.0.0** - 微服务框架
- **Spring Cloud Alibaba 2023.0.0.0-RC1** - 阿里巴巴微服务套件

### 服务治理
- **Nacos** - 服务注册与配置中心
- **Sentinel** - 流量控制、熔断降级
- **Gateway** - API 网关

### 数据存储
- **MySQL 8.0** - 关系型数据库
- **Redis 7.x** - 缓存、分布式锁
- **Elasticsearch 7.17** - 商品搜索

### 消息队列
- **RocketMQ 5.x** - 异步解耦、削峰填谷

### 持久层
- **MyBatis Plus 3.5.5** - ORM 框架

### 定时任务
- **XXL-Job 2.4.0** - 分布式任务调度

### 网络通信
- **Netty 4.1** - 高性能网络框架 (用于 WebSocket 推送)

### 其他工具
- **JWT** - 用户认证
- **Lombok** - 代码简化
- **Hutool** - Java 工具类库

## 项目结构

```
seckill/
├── seckill-common          # 公共模块 (常量、枚举、异常、工具类)
├── seckill-gateway         # 网关服务 (9000 端口)
├── seckill-user            # 用户服务 (9001 端口)
├── seckill-product         # 商品服务 (9002 端口)
├── seckill-order           # 订单服务 (9003 端口)
└── seckill-seckill         # 秒杀服务 (9004 端口)
```

## 服务端口规划

| 服务名 | 端口 | 说明 |
|--------|------|------|
| seckill-gateway | 9000 | API 网关 |
| seckill-user | 9001 | 用户服务 |
| seckill-product | 9002 | 商品服务 |
| seckill-order | 9003 | 订单服务 |
| seckill-seckill | 9004 | 秒杀服务 |

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7.x
- Nacos 2.x
- RocketMQ 5.x
- Elasticsearch 7.x (可选)
- XXL-Job 2.4.x (可选)

### 1. 初始化数据库

执行 `docs/sql/init.sql` 脚本创建数据库和表结构。

### 2. 启动中间件

```bash
# 启动 Nacos
./nacos/bin/startup.sh -m standalone

# 启动 Redis
redis-server

# 启动 RocketMQ
./mqnamesrv &
./mqbroker -n localhost:9876 autoCreateTopicEnable=true &

# 启动 XXL-Job (可选)
./xxl-job-admin/bin/xxl-job-admin.sh start

# 启动 Elasticsearch (可选)
./elasticsearch/bin/elasticsearch
```

### 3. 修改配置

根据实际环境修改各服务的 `application.yml` 配置文件中的：
- 数据库连接信息
- Redis 连接信息
- Nacos 地址
- RocketMQ 地址

### 4. 编译打包

```bash
cd seckill
mvn clean package -DskipTests
```

### 5. 启动服务

按以下顺序启动服务：

```bash
# 1. 启动用户服务
java -jar seckill-user/target/seckill-user-1.0-SNAPSHOT.jar

# 2. 启动商品服务
java -jar seckill-product/target/seckill-product-1.0-SNAPSHOT.jar

# 3. 启动订单服务
java -jar seckill-order/target/seckill-order-1.0-SNAPSHOT.jar

# 4. 启动秒杀服务
java -jar seckill-seckill/target/seckill-seckill-1.0-SNAPSHOT.jar

# 5. 启动网关
java -jar seckill-gateway/target/seckill-gateway-1.0-SNAPSHOT.jar
```

## 核心功能

### 用户服务
- 用户注册/登录
- JWT Token 认证
- 用户信息管理

### 商品服务
- 商品列表查询
- 商品详情查询
- 商品搜索 (Elasticsearch)

### 订单服务
- 订单创建
- 订单查询
- 订单取消 (超时未支付)

### 秒杀服务
- 秒杀活动管理
- 秒杀下单 (Redis 预减库存 + RocketMQ 异步)
- 防重设计 (数据库唯一索引 + Redis)
- 限流熔断 (Sentinel)

## 核心技术点

### 1. 高并发处理
- **Redis 缓存**: 商品信息、库存预热
- **Redis 分布式锁**: 防止超卖
- **RocketMQ 异步**: 削峰填谷，解耦下单流程
- **Sentinel 限流**: 保护系统不被打垮

### 2. 防超卖方案
```
1. Redis 预减库存 (Lua 脚本保证原子性)
2. 数据库乐观锁更新
3. 秒杀订单表唯一索引防重
```

### 3. 安全机制
- JWT Token 认证
- 图形验证码
- 接口限流
- SQL 注入防护

### 4. 分布式事务
- 最终一致性方案 (RocketMQ 事务消息)
- TCC 方案 (可选)

## API 接口

### 用户接口
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/captcha` - 获取验证码
- `POST /api/user/logout` - 退出登录

### 商品接口
- `GET /api/product/list` - 商品列表
- `GET /api/product/detail/{id}` - 商品详情

### 秒杀接口
- `GET /api/seckill/list` - 秒杀活动列表
- `GET /api/seckill/detail/{id}` - 秒杀活动详情
- `POST /api/seckill/execute` - 执行秒杀

### 订单接口
- `GET /api/order/list` - 订单列表
- `GET /api/order/detail/{id}` - 订单详情
- `POST /api/order/cancel/{id}` - 取消订单

## 监控与运维

- **Sentinel Dashboard**: http://localhost:8080
- **Nacos Console**: http://localhost:8848/nacos
- **XXL-Job Admin**: http://localhost:8080/xxl-job-admin
- **RocketMQ Console**: http://localhost:9877

## 注意事项

1. 生产环境请修改默认密码和密钥
2. 根据实际情况调整 JVM 参数
3. 配置合理的数据库连接池参数
4. 开启慢查询日志
5. 配置日志轮转策略

## License

MIT License
