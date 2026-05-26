# dongdong-shop

电商平台微服务项目，基于 Spring Boot 3.3 + Spring Cloud 2023 + Spring Cloud Alibaba。

## 项目结构

```
dongdong-shop/
├── shop-common                公共工具包（Result、JWT、异常处理、AOP）
├── shop-api                   Feign 接口定义（服务间调用）
├── shop-gateway-service       后台网关（运营商/商家入口，端口 10010）
├── shop-front-gateway-service 前台网关（普通用户入口）
├── shop-sso-service           统一登录服务（SSO，端口 8084）
├── shop-goods-service         商品服务（品牌/规格/商品/分类，端口 8081）
├── shop-operator-service      运营商服务（管理员账号管理）
├── shop-seller-service        商家服务（商家注册/信息管理，端口 8083）
├── shop-user-service          用户服务（普通用户注册登录，端口 8087）
├── shop-oss-service           文件存储服务（图片上传，端口 8085）
├── shop-sms-service           短信服务（验证码，端口 8086）
├── shop-cart-service          购物车服务（用户购物车管理）
└── docs/                      学习文档（从零基础到独立开发）
```

## 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.3.4 | 核心框架 |
| Spring Cloud | 2023.0.3 | 微服务套件 |
| Spring Cloud Alibaba | 2023.0.3.2 | Nacos 等中间件 |
| Nacos | - | 注册中心 + 配置中心 |
| Spring Cloud Gateway | - | API 网关 |
| OpenFeign | - | 服务间调用 |
| Shiro + JWT | - | 认证授权 |
| MyBatis + PageHelper | - | ORM + 分页 |
| Druid | - | 数据库连接池 |
| Redis | - | 缓存 / 验证码 |
| MySQL | - | 数据库 |

## 三类用户角色

```
运营商（管理员）→ 管理整个平台，审核商家、审核商品
商家           → 注册后上架商品
普通用户       → 浏览商品、购买
```

## 快速启动

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Nacos 2.x

### 启动顺序

1. 启动 Nacos（端口 8848）
2. 启动 MySQL，导入数据库脚本
3. 启动 Redis
4. 依次启动服务：
   - shop-sso-service（登录服务）
   - shop-goods-service（商品服务）
   - shop-seller-service（商家服务）
   - shop-operator-service（运营商服务）
   - shop-user-service（用户服务）
   - shop-oss-service（文件服务）
   - shop-sms-service（短信服务）
   - shop-cart-service（购物车服务）
   - shop-gateway-service（后台网关）
   - shop-front-gateway-service（前台网关）

## 学习文档

详细文档见 [docs/](./docs/) 目录，按以下顺序阅读：

1. [项目总览与架构思维](docs/01-项目总览与架构思维.md)
2. [公共模块详解](docs/02-公共模块详解.md)
3. [认证授权全流程](docs/03-认证授权全流程.md)
4. [网关服务详解](docs/04-网关服务详解.md)
5. [业务服务详解](docs/05-业务服务详解.md)
6. [前端如何调用后端 API](docs/06-前端如何调用后端API.md)
7. [学习路线与阶段规划](docs/07-学习路线与阶段规划.md)
8. [数据库表结构详解](docs/08-数据库表结构详解.md)
9. [环境搭建手册](docs/09-环境搭建手册.md)
10. [Redis 验证码流程](docs/10-Redis验证码流程.md)
