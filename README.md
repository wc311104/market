# AI智能购物商城系统

## 项目简介

本项目是一个基于Spring Boot + Vue 3的前后端分离AI智能购物商城系统，包含完整的商城业务功能、AI智能助手、后台管理系统。

## 技术栈

### 后端技术栈
| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.18 | 核心框架 |
| MyBatis Plus | 3.5.3.1 | ORM框架 |
| MySQL | 8.x | 数据库 |
| Redis | - | 缓存 |
| RabbitMQ | - | 消息队列（订单超时取消） |
| JWT | 0.11.5 | 身份认证 |
| Swagger2 + Knife4j | 2.9.2 / 2.0.9 | API文档 |
| WebSocket | - | 实时通信（在线客服） |
| Hutool | 5.8.22 | 工具库 |

### 前端技术栈
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.0 | 前端框架 |
| Vite | 5.0.8 | 构建工具 |
| Vue Router | 4.2.5 | 路由管理 |
| Pinia | 2.1.7 | 状态管理 |
| Element Plus | 2.4.4 | UI组件库 |
| Axios | 1.6.2 | HTTP请求 |
| ECharts | 5.4.3 | 数据可视化 |

## 项目结构

```
ai智能商城/
├── backend/                    # 后端Spring Boot项目
│   ├── src/main/java/com/example/mall/
│   │   ├── common/             # 通用类
│   │   ├── config/             # 配置类
│   │   ├── controller/         # 控制层
│   │   │   ├── api/            # 前台API
│   │   │   └── admin/          # 后台管理API
│   │   ├── service/            # 业务层
│   │   ├── mapper/             # 数据访问层
│   │   ├── entity/             # 实体类
│   │   ├── dto/                # 数据传输对象
│   │   ├── vo/                 # 视图对象
│   │   ├── utils/              # 工具类
│   │   ├── intercept/          # 拦截器
│   │   ├── aspect/             # AOP切面
│   │   ├── websocket/          # WebSocket
│   │   └── listener/           # 消息监听器
│   └── src/main/resources/
│       ├── application.yml     # 配置文件
│       └── mapper/             # MyBatis XML
├── frontend/                   # 前端Vue项目
│   ├── src/
│   │   ├── api/                # API接口
│   │   ├── router/             # 路由配置
│   │   ├── store/              # Pinia状态管理
│   │   ├── utils/              # 工具类
│   │   ├── views/              # 页面
│   │   │   ├── front/          # 前台页面
│   │   │   └── admin/          # 后台管理页面
│   │   ├── App.vue
│   │   └── main.js
│   ├── vite.config.js
│   └── package.json
├── sql/                        # 数据库脚本
│   ├── mall_schema.sql         # 建表语句
│   └── mall_data.sql           # 初始化数据
└── README.md
```

## 环境要求

- JDK 1.8+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+
- Redis 5.0+
- RabbitMQ 3.8+（可选，用于订单超时自动取消）

## 快速启动

### 1. 数据库初始化

```sql
-- 创建数据库
CREATE DATABASE ai_mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 执行建表脚本
source d:\程序问题解答\工程化项目训练\ai智能商城\sql\mall_schema.sql;

-- 执行数据初始化脚本
source d:\程序问题解答\工程化项目训练\ai智能商城\sql\mall_data.sql;
```

### 2. 后端启动

1. 修改配置文件 `backend/src/main/resources/application.yml`
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_mall?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root      # 修改为你的MySQL用户名
    password: root      # 修改为你的MySQL密码
  data:
    redis:
      host: localhost
      port: 6379
      password: ""      # 修改为你的Redis密码
  rabbitmq:
    host: localhost
    port: 5672
    username: guest     # 修改为你的RabbitMQ用户名
    password: guest     # 修改为你的RabbitMQ密码
```

2. 启动后端服务
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

或者直接运行 `MallApplication.java` 主类。

后端服务启动后访问：
- 接口地址：http://localhost:8080/api
- Swagger文档：http://localhost:8080/api/swagger-ui.html
- Knife4j文档：http://localhost:8080/api/doc.html
- WebSocket地址：ws://localhost:8080/api/ws/{token}

### 3. 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务启动后访问：http://localhost:3000

## 功能模块

### 前台用户系统（必做功能）
- ✅ 用户注册登录（验证码）
- ✅ 商城首页展示
- ✅ 商品列表分页查询
- ✅ 商品模糊搜索
- ✅ 商品详情浏览
- ✅ 购物车增删改查
- ✅ 订单结算
- ✅ 支付逻辑（支付宝沙箱模拟）
- ✅ 订单管理（创建、查看、取消）
- ✅ 售后申请
- ✅ 收货地址管理
- ✅ 商品评价
- ✅ 商品收藏
- ✅ 个人中心信息管理

### 后台管理系统（必做功能）
- ✅ 用户权限管理
- ✅ 用户信息增删改查
- ✅ 商品分类与商品管理
- ✅ 订单状态管理
- ✅ 系统基础配置
- ✅ 日志查看
- ✅ 权限角色分配

### AI智能集成功能（必做功能）
- ✅ 基础AI会话功能
- ✅ 用户在线智能咨询
- ✅ 商城问题智能答疑

### 拓展功能（已实现7项）
1. ✅ **AI流式输出** - SSE服务端推送，打字机效果
2. ✅ **多模型切换** - 支持GPT-3.5、GPT-4、Qwen-Turbo
3. ✅ **RAG知识库** - 商品参数、售后规则、购物须知
4. ✅ **ECharts数据可视化** - 销售趋势、分类占比、用户增长
5. ✅ **WebSocket在线客服** - 实时聊天、消息推送
6. ✅ **RabbitMQ订单超时取消** - 30分钟未支付自动取消
7. ✅ **商品SKU规格管理** - 颜色、尺寸、库存联动
8. ✅ **优惠券系统** - 满减券、折扣券、无门槛券
9. ✅ **商品智能推荐** - 基于销量、分类的推荐算法

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 普通用户 | user | 123456 |

## API接口列表

### 前台接口
| 模块 | 接口 | 说明 |
|------|------|------|
| 用户 | POST /user/login | 登录 |
| 用户 | POST /user/register | 注册 |
| 用户 | GET /user/info | 获取用户信息 |
| 商品 | GET /product/list | 商品列表 |
| 商品 | GET /product/{id} | 商品详情 |
| 商品 | GET /product/category/tree | 分类树 |
| 购物车 | GET /cart/list | 购物车列表 |
| 购物车 | POST /cart/add | 添加购物车 |
| 订单 | POST /order/create | 创建订单 |
| 订单 | GET /order/list | 订单列表 |
| AI | POST /ai/chat | AI对话 |
| AI | GET /ai/stream | AI流式输出 |

### 后台接口
| 模块 | 接口 | 说明 |
|------|------|------|
| 用户 | GET /admin/user/list | 用户列表 |
| 商品 | GET /admin/product/list | 商品列表 |
| 订单 | GET /admin/order/list | 订单列表 |
| 统计 | GET /admin/statistics/sales | 销售统计 |
| 统计 | GET /admin/statistics/chart | 图表数据 |

## 核心功能说明

### 1. JWT权限认证
- 登录成功后返回token
- 每次请求携带 `Authorization: Bearer {token}`
- 拦截器验证token有效性

### 2. 订单流程
```
待支付 → 待发货 → 待收货 → 已完成
   ↓
 已取消（用户取消/超时自动取消）
   ↓
 已完成 → 售后中
```

### 3. AI对话
- 支持普通对话和流式输出两种模式
- 支持多模型切换
- 会话历史持久化
- RAG知识库智能问答

### 4. WebSocket在线客服
- 实时双向通信
- 支持多用户同时在线
- 消息历史记录

## 开发规范

### 后端开发规范
- 统一返回结果：`Result<T>`
- 统一异常处理：`GlobalExceptionHandler`
- 操作日志记录：`@SysLog` 注解 + AOP切面
- MyBatis Plus 分页：`Page<T>`

### 前端开发规范
- API统一封装：`src/api/`
- 状态管理：Pinia
- 路由守卫：权限控制
- 组件规范：Vue 3 `<script setup>` 语法

## 项目亮点

1. **完整的商城业务闭环** - 从商品浏览到订单完成的全流程
2. **AI智能集成** - 流式输出、RAG、多模型等前沿技术
3. **工程化架构** - 前后端分离、统一异常、统一日志、接口文档
4. **中间件应用** - Redis缓存、RabbitMQ消息队列、WebSocket实时通信
5. **数据可视化** - ECharts多维度数据展示
6. **可扩展性强** - 模块化设计，易于功能扩展

## 常见问题

### 1. 启动报数据库连接错误
检查 `application.yml` 中的数据库配置是否正确，确保MySQL服务已启动。

### 2. Redis连接失败
确保Redis服务已启动，如不需要Redis功能，可暂时注释相关配置。

### 3. RabbitMQ连接失败
RabbitMQ为可选组件，主要用于订单超时自动取消功能。如未安装，可暂时注释相关配置，订单超时功能将不可用。

### 4. 前端跨域问题
Vite已配置代理，确保前端请求路径以 `/api` 开头。

## 许可证

MIT License
