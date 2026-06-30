# 图书管理系统（BMS-demo）

## 项目简介

本项目是一个基于 Spring Boot 框架开发的图书管理系统（Book Management System），实现了图书信息管理、用户管理、借阅记录管理等核心功能，并集成了系统监控、消息队列等高级特性。系统采用前后端分离架构，前端使用 Vue.js + Element UI 实现简洁的管理界面，后端提供 RESTful API 接口。

## 项目功能

### 1. 图书管理模块
- 图书信息的增删改查
- 分页查询图书列表
- 按书名、作者搜索图书
- 图书上架/下架管理
- 图书库存与可借数量管理

### 2. 用户管理模块
- 用户信息的增删改查
- 分页查询用户列表
- 按用户名搜索用户
- 用户状态管理（正常/禁用）

### 3. 借阅管理模块
- 图书借阅功能
- 图书归还功能
- 借阅记录分页查询
- 按用户ID、图书ID、借阅状态筛选
- 借阅期限管理
- 逾期罚款计算

### 4. 系统监控模块
- 请求总数统计（实时统计，排除监控接口）
- 平均响应时间统计
- HTTP 状态码分布统计
- RocketMQ Producer 监控（发送成功/失败次数、平均耗时）
- RocketMQ Consumer 监控（借阅/归还消费统计）
- 监控数据基于 Redis 存储

## 技术架构

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.18 | 应用开发框架 |
| MyBatis-Plus | 3.5.16 | ORM 框架，简化数据库操作 |
| MySQL | 9.7.0 | 关系型数据库 |
| Redis | - | 缓存数据库，用于监控数据存储 |
| RocketMQ | 5.5.0 | 分布式消息队列，处理借阅/归还消息 |
| Lombok | 1.18.46 | 简化 Java 代码，自动生成 getter/setter |
| Java | 1.8 | 开发语言版本 |

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue.js | 2.6.14 | 前端框架 |
| Element UI | 2.15.8 | UI 组件库 |
| Axios | 0.21.4 | HTTP 请求库 |

## 项目结构

```
BMS-demo/
└── demo/
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   │   └── com/
    │   │   │       └── example/
    │   │   │           └── demo/
    │   │   │               ├── common/              # 通用类
    │   │   │               │   └── Result.java      # 统一响应结果封装
    │   │   │               ├── config/              # 配置类
    │   │   │               │   ├── MybatisPlusConfig.java  # MyBatis-Plus配置
    │   │   │               │   ├── RedisConfig.java       # Redis配置
    │   │   │               │   ├── RedisUtil.java         # Redis工具类
    │   │   │               │   └── WebConfig.java         # Web配置（拦截器注册）
    │   │   │               ├── consumer/            # RocketMQ消费者
    │   │   │               │   ├── BorrowConsumer.java   # 借阅消息消费者
    │   │   │               │   └── ReturnConsumer.java   # 归还消息消费者
    │   │   │               ├── controller/         # 控制器层
    │   │   │               │   ├── BookController.java        # 图书接口
    │   │   │               │   ├── BorrowRecordController.java # 借阅接口
    │   │   │               │   ├── MonitorController.java     # 监控接口
    │   │   │               │   └── UserController.java        # 用户接口
    │   │   │               ├── entity/             # 实体类
    │   │   │               │   ├── Book.java              # 图书实体
    │   │   │               │   ├── BorrowRecord.java      # 借阅记录实体
    │   │   │               │   └── User.java              # 用户实体
    │   │   │               ├── handler/             # 处理器
    │   │   │               │   └── MyMetaObjectHandler.java # MyBatis字段自动填充
    │   │   │               ├── interceptor/         # 拦截器
    │   │   │               │   └── LogInterceptor.java    # 请求日志与监控拦截器
    │   │   │               ├── mapper/              # Mapper接口
    │   │   │               │   ├── BookMapper.java
    │   │   │               │   ├── BorrowRecordMapper.java
    │   │   │               │   └── UserMapper.java
    │   │   │               ├── producer/            # RocketMQ生产者
    │   │   │               │   └── BorrowProducer.java    # 借阅/归还消息生产者
    │   │   │               ├── service/             # 服务层
    │   │   │               │   ├── impl/            # 服务实现
    │   │   │               │   │   ├── BookServiceImpl.java
    │   │   │               │   │   ├── BorrowRecordServiceImpl.java
    │   │   │               │   │   └── UserServiceImpl.java
    │   │   │               │   ├── BookService.java
    │   │   │               │   ├── BorrowRecordService.java
    │   │   │               │   └── UserService.java
    │   │   │               ├── util/                # 工具类
    │   │   │               │   └── Redisutil.java   # Redis操作工具
    │   │   │               └── DemoApplication.java # 启动类
    │   │   ├── resources/
    │   │   │   ├── static/
    │   │   │   │   └── index.html  # 前端管理界面
    │   │   │   ├── application.yml      # 主配置文件
    │   │   │   └── application-dev.yml  # 开发环境配置
    │   │   └── test/
    │   │       └── java/
    │   │           └── com/
    │   │               └── example/
    │   │                   └── demo/
    │   │                       └── DemoApplicationTests.java
    │   └── pom.xml                       # Maven依赖配置
```

## 核心组件说明

### 1. 实体类（Entity）

#### Book（图书）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 图书ID |
| isbn | String | ISBN编号 |
| title | String | 书名 |
| author | String | 作者 |
| publisher | String | 出版社 |
| publishDate | LocalDate | 出版日期 |
| category | String | 分类 |
| price | BigDecimal | 价格 |
| stock | Integer | 库存数量 |
| available | Integer | 可借数量 |
| status | Integer | 状态（1上架/0下架） |
| description | String | 简介 |

#### User（用户）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 用户ID |
| username | String | 用户名 |
| password | String | 密码 |
| realName | String | 真实姓名 |
| email | String | 邮箱 |
| phone | String | 手机号 |
| status | Integer | 状态（1正常/0禁用） |
| createTime | LocalDateTime | 创建时间 |
| updateTime | LocalDateTime | 更新时间 |

#### BorrowRecord（借阅记录）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 记录ID |
| userId | Long | 用户ID |
| bookId | Long | 图书ID |
| borrowDate | LocalDateTime | 借阅日期 |
| dueDate | LocalDateTime | 应还日期 |
| returnDate | LocalDateTime | 实际归还日期 |
| status | Integer | 状态（0借阅中/1已归还） |
| fine | BigDecimal | 罚款金额 |

### 2. 拦截器（LogInterceptor）

拦截所有 HTTP 请求，实现以下功能：
- 记录请求开始/结束日志
- 统计请求总数（排除 `/monitor` 接口）
- 统计请求总耗时和平均响应时间
- 统计 HTTP 状态码分布
- 监控数据存入 Redis

### 3. 消息队列（RocketMQ）

#### Producer（BorrowProducer）
- 发送借阅消息到 `borrow-topic`
- 发送归还消息到 `return-topic`
- 统计发送成功/失败次数和耗时

#### Consumer
- **BorrowConsumer**: 消费 `borrow-topic`，处理借阅消息
- **ReturnConsumer**: 消费 `return-topic`，处理归还消息
- 统计消费成功/失败次数和耗时
- 失败消息存入死信队列

### 4. 统一响应封装（Result）

```java
{
  "code": 200,       // 状态码
  "msg": "success",  // 消息
  "data": {}         // 数据
}
```

## API 接口列表

### 图书接口
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/book/page` | GET | 分页查询图书 |
| `/api/book/{id}` | GET | 根据ID查询图书 |
| `/api/book` | POST | 新增图书 |
| `/api/book` | PUT | 更新图书 |
| `/api/book/{id}` | DELETE | 删除图书 |

### 用户接口
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/user/page` | GET | 分页查询用户 |
| `/api/user/{id}` | GET | 根据ID查询用户 |
| `/api/user` | POST | 新增用户 |
| `/api/user` | PUT | 更新用户 |
| `/api/user/{id}` | DELETE | 删除用户 |

### 借阅接口
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/borrow/page` | GET | 分页查询借阅记录 |
| `/api/borrow` | POST | 借阅图书 |
| `/api/borrow/return/{id}` | PUT | 归还图书 |

### 监控接口
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/monitor` | GET | 获取所有监控数据 |
| `/api/monitor/request` | GET | 获取请求监控数据 |
| `/api/monitor/producer` | GET | 获取 Producer 监控数据 |
| `/api/monitor/consumer` | GET | 获取 Consumer 监控数据 |

## 配置说明

### 数据库配置（application-dev.yml）
```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/bms-demo
    username: 
    password: 
```

### Redis 配置
```yaml
spring:
  data:
    redis:
      database: 0
      host: localhost
      port: 6379
      timeout: 1000ms
      lettuce:
        pool:
          max-active: 10
          max-idle: 10
          min-idle: 1
```

### RocketMQ 配置
```yaml
rocketmq:
  name-server: 127.0.0.1:9876
  producer:
    group: test-producer-group
    retry-times-when-send-failed: 2
    send-message-timeout: 3000
```

## 运行环境要求

| 环境 | 版本要求 |
|------|----------|
| JDK | 1.8+ |
| MySQL | 5.7+ / 8.0+ |
| Redis | 3.0+ |
| RocketMQ | 4.4+ |
| Maven | 3.6+ |



### 访问系统
- **前端界面**: http://localhost:8082/api/index.html
- **API接口**: http://localhost:8082/api/

## 前端界面功能

前端管理界面包含四个功能模块：

### 图书管理
- 图书列表展示（支持分页）
- 图书搜索（按书名、作者）
- 新增/编辑/删除图书

### 用户管理
- 用户列表展示（支持分页）
- 用户搜索（按用户名）
- 新增/编辑/删除用户

### 借阅管理
- 借阅记录列表展示（支持分页）
- 借阅筛选（按用户ID、图书ID、状态）
- 借阅图书/归还图书

### 系统监控
- 仪表盘展示（请求总数、平均响应时间、消息发送/消费总数）
- 请求监控详情
- 状态码分布可视化
- Producer 监控
- Consumer 监控

## 项目特色

1. **前后端分离架构**: 前端采用单页面应用，后端提供 RESTful API
2. **消息队列集成**: 借阅/归还操作通过 RocketMQ 异步处理，提高系统吞吐量
3. **系统监控**: 实时统计请求、消息队列性能，基于 Redis 存储
4. **分层架构**: 清晰的 Controller-Service-Mapper 分层结构
5. **统一响应封装**: 所有接口返回统一格式的响应结果
6. **MyBatis-Plus**: 简化数据库操作，自动分页、字段填充
7. **Lombok**: 减少样板代码，提高开发效率

## 开发说明

### 分层架构
- **Controller**: 接收 HTTP 请求，调用 Service 处理业务逻辑
- **Service**: 业务逻辑处理，调用 Mapper 操作数据库
- **Mapper**: 数据库操作接口，基于 MyBatis-Plus
- **Entity**: 数据实体类，映射数据库表结构

### 消息处理流程
1. 用户发起借阅/归还请求
2. Controller 接收请求，调用 Service 处理
3. Service 更新数据库，调用 Producer 发送消息
4. Producer 将消息发送到 RocketMQ Topic
5. Consumer 消费消息，执行后续处理
6. 监控数据实时统计并存入 Redis



## 许可证

本项目仅供本人学习和演示使用。

