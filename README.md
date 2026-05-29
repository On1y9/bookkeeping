# 记账系统 (Bookkeeping System)

一个前后端分离的个人记账管理系统，包含 **Web 管理后台**和**微信小程序**两个前端，共享同一后端 API。

## 技术栈

| 层级 | Web 端 | 小程序端 |
|---|---|---|
| 前端框架 | Vue 3 + Vite | uni-app (Vue 3) |
| UI 组件 | Element Plus | 原生组件 |
| 图表 | ECharts | CSS 条形图 |
| 路由 | Vue Router 4 | pages.json |
| HTTP 请求 | Axios | uni.request |
| 后端 | Spring Boot 3 | 同上（复用） |
| ORM | MyBatis | — |
| 认证 | JWT | JWT |
| 数据库 | MySQL 8.0 | 同上（复用） |

## 功能模块

- **用户认证** — 注册 / 登录 / JWT 令牌 / 路由守卫 / 修改密码
- **仪表盘** — 月度收支概览、预算进度条、超支提醒
- **账单管理** — 增删改查、分页、类型 / 分类 / 日期范围筛选、表单校验
- **统计报表** — Web 端饼图 + 柱状图；小程序端分类条形图
- **备忘录** — 待办提醒，支持完成 / 撤销（Web 端）
- **管理员** — 用户列表、删除用户、角色切换（admin 专属）
- **深色模式** — Web 端一键切换浅色 / 深色主题

## 项目结构

```
first-cc/
├── frontend/                    # Web 前端 (Vue3)
│   ├── src/views/               # 页面组件
│   │   ├── Login.vue            # 登录 / 注册
│   │   ├── Home.vue             # 主布局（侧边栏 + 内容区）
│   │   ├── Dashboard.vue        # 仪表盘
│   │   ├── BillList.vue         # 账单管理
│   │   ├── Stats.vue            # 统计报表（ECharts）
│   │   ├── ReminderList.vue     # 备忘录
│   │   └── AdminUsers.vue       # 用户管理
│   ├── router/index.js          # 路由 + 守卫
│   └── main.js                  # 入口
│
├── miniprogram/                 # 小程序前端 (uni-app)
│   ├── pages/                   # 页面
│   │   ├── login/               # 登录 / 注册
│   │   ├── dashboard/           # 仪表盘 + 预算
│   │   ├── bills/               # 账单列表 + 筛选
│   │   ├── bill-form/           # 新增 / 编辑账单
│   │   ├── stats/               # 统计报表
│   │   ├── mine/                # 我的（改密码 / 退出）
│   │   ├── admin-users/         # 用户管理
│   │   └── change-pwd/          # 修改密码
│   ├── utils/request.js         # API 封装
│   └── pages.json               # 路由 + TabBar 配置
│
└── backend/                     # Spring Boot 后端（两个前端共用）
    └── src/main/java/com/bookkeeping/
        ├── controller/          # 接口层
        ├── service/             # 业务层
        ├── mapper/              # MyBatis 数据访问层
        ├── entity/              # 实体类
        └── util/JwtUtil.java    # JWT 工具
```

## 数据库

MySQL 8.0，数据库名 `bookkeeping`，4 张表：

| 表 | 说明 |
|---|---|
| user | 用户（id, username, password, role） |
| bill | 账单（id, user_id, type, category, amount, date, note） |
| budget | 预算（id, user_id, month, amount） |
| reminder | 提醒（id, user_id, title, content, remind_date, done） |

## 本地运行

### 环境要求

- Node.js ≥ 18
- JDK ≥ 17
- MySQL 8.0
- 微信开发者工具（小程序端需要）
- HBuilder X（小程序端需要）


## 页面截图

### Web 端

![登录页](screenshots/web-login.png)

![仪表盘](screenshots/web-home.png)

![账单管理](screenshots/web-use.png)

![统计报表](screenshots/web-picture.png)

![用户管理](screenshots/web-admin.png)

### 小程序端

![仪表盘](screenshots/mini-home.png)

![账单管理](screenshots/mini-use.png)

![用户管理](screenshots/mini-admin.png)


## License

MIT
