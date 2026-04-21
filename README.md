# Spring 项目集合

本项目是一个包含多个 Spring 相关子项目的 Maven 多模块工程。

## 项目结构

```
spring/
├── seckill                 # 电商秒杀微服务系统
│   ├── seckill-common      # 公共模块
│   ├── seckill-gateway     # API 网关服务
│   ├── seckill-user        # 用户服务
│   ├── seckill-product     # 商品服务
│   ├── seckill-order       # 订单服务
│   └── seckill-seckill     # 秒杀服务
├── springboot-test1        # Spring Boot 测试项目
├── pom.xml                 # 父项目 Maven 配置
└── README.md               # 项目说明文档
```

## 子项目说明

### 1. Seckill 电商秒杀系统

基于 **Spring Cloud Alibaba** 的高并发电商秒杀系统，采用微服务架构设计。

**主要技术栈：**
- Spring Boot 3.2.4 + Spring Cloud 2023.0.0
- Spring Cloud Alibaba (Nacos, Sentinel, Gateway)
- MySQL 8.0 + Redis 7.x + Elasticsearch 7.17
- RocketMQ 5.x 消息队列
- MyBatis Plus 3.5.5
- XXL-Job 2.4.0 分布式任务调度
- Netty 4.1 (WebSocket)

**核心功能：**
- 用户注册/登录与 JWT 认证
- 商品管理与搜索
- 订单创建与查询
- 高并发秒杀下单（Redis 预减库存 + RocketMQ 异步）
- Sentinel 限流熔断保护

**服务端口规划：**
| 服务名 | 端口 | 说明 |
|--------|------|------|
| seckill-gateway | 9000 | API 网关 |
| seckill-user | 9001 | 用户服务 |
| seckill-product | 9002 | 商品服务 |
| seckill-order | 9003 | 订单服务 |
| seckill-seckill | 9004 | 秒杀服务 |

📖 **详细说明请查看:** [seckill/README.md](seckill/README.md)

### 2. Spring Boot Test1

一个简单的 Spring Boot 测试项目，用于学习和测试 Spring Boot 相关功能。

## 环境要求

- **JDK:** 17+
- **Maven:** 3.8+
- **MySQL:** 8.0+ (seckill 项目需要)
- **Redis:** 7.x (seckill 项目需要)
- **Nacos:** 2.x (seckill 项目需要)
- **RocketMQ:** 5.x (seckill 项目需要)

## 快速开始

### Seckill 项目启动

```bash
# 进入 seckill 目录
cd seckill

# 编译打包
mvn clean package -DskipTests

# 启动各个微服务（按顺序）
java -jar seckill-user/target/seckill-user-1.0-SNAPSHOT.jar
java -jar seckill-product/target/seckill-product-1.0-SNAPSHOT.jar
java -jar seckill-order/target/seckill-order-1.0-SNAPSHOT.jar
java -jar seckill-seckill/target/seckill-seckill-1.0-SNAPSHOT.jar
java -jar seckill-gateway/target/seckill-gateway-1.0-SNAPSHOT.jar
```

详细启动步骤请参考 [seckill/README.md](seckill/README.md)

## 监控平台

Seckill 项目提供以下监控和管理平台：

- **Nacos Console:** http://localhost:8848/nacos (服务注册与配置中心)
- **Sentinel Dashboard:** http://localhost:8080 (流量控制与熔断降级)
- **XXL-Job Admin:** http://localhost:8080/xxl-job-admin (任务调度平台)
- **RocketMQ Console:** http://localhost:9877 (消息队列控制台)

## 注意事项

1. 生产环境请修改默认密码和密钥
2. 根据实际情况调整 JVM 参数
3. 配置合理的数据库连接池参数
4. 开启慢查询日志
5. 配置日志轮转策略

## License

MIT License
