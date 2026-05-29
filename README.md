# 中小学家委会任务管理系统

> 毕业设计项目 | Spring Boot 3.3 + Vue 3 + MyBatis + MySQL

一个面向中小学家委会的任务管理平台，支持**管理员、教师、家长**三种角色，覆盖任务发布、自动分配、接单提交、教师评审到归档的完整生命周期。

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.3.1 (Java 21) |
| ORM | MyBatis 3.0 + PageHelper 分页 |
| 数据库 | MySQL 8.0 |
| 缓存 | Spring Cache + Caffeine（本地）/ Redis（生产可切换） |
| 安全 | BCrypt 密码加密（spring-security-crypto） |
| AI | 通义千问 qwen-plus（OkHttp 直调，RAG 检索增强生成） |
| 工具库 | Hutool 5.8 |
| 前端框架 | Vue 3 (Composition API) |
| UI 组件 | Element Plus 2.8 |
| 构建工具 | Vite 4.4 |
| HTTP 客户端 | Axios |

---

## 系统架构

```
┌──────────────────────────────────────────────┐
│                   Vue 3 前端                    │
│  管理员端 (/manager)  教师端 (/teacherManager)   │
│              家长端 (/front)                    │
│     AIChat 智能助手浮窗（通义千问 RAG）            │
└─────────────────┬────────────────────────────┘
                  │ RESTful API (Axios)
┌─────────────────▼────────────────────────────┐
│              Spring Boot 后端                   │
│  Controller → Service → Mapper → MySQL        │
│  全局异常处理 | CORS 跨域 | Session 登录         │
│  Spring Cache (Caffeine ↔ Redis)               │
│  BCrypt 密码加密 | 定时任务 | RAG 检索            │
└─────────────────┬────────────────────────────┘
                  │ JDBC
┌─────────────────▼────────────────────────────┐
│              MySQL 数据库 (23 张表)              │
│  admin | teacher | parent | classroom          │
│  task | task_list | task_assign | task_submit   │
│  committee | orders | cart | submit | ...       │
└──────────────────────────────────────────────┘
```

---

## 核心功能

### 三角色权限体系

| 角色 | 核心功能 |
|------|---------|
| **管理员** | 系统首页仪表盘、用户管理（增删改查教师/家长/管理员）、班级管理、家委管理、技能标签管理、轮播图配置 |
| **教师** | 任务管理（创建/发布/编辑）、家委审核、订单审批、提交成果评审、班级任务进度统计、家委活跃度分析 |
| **家长** | 任务大厅浏览、任务接单（购物车→下单）、成果提交、家委申请/退出、我的收藏、个人技能管理 |

### 任务全生命周期

```
教师创建任务 → 自动发布分配（贪心均衡算法）
  → 家长加购物车 → 提交订单
    → 教师审核订单
      → 家长提交成果
        → 教师评审（评分+评语）
          → 清单自动完成 → 任务自动归档
```

### 亮点功能

#### 1. 贪心均衡任务分配算法

发布任务时，系统遍历任务清单，按技能要求匹配家长，从候选池中选择**当前累计工作量最小**的家长进行分配，实现负载均衡。

#### 2. RAG 智能助手

接入了通义千问大模型，根据不同角色实时检索 MySQL 上下文数据：
- **家长**：我的待完成任务、提交状态
- **教师**：班级任务进度、各清单完成情况
- **管理员**：系统概况统计

前端右下角浮窗按钮，点击即可对话。

#### 3. 班级邀请码机制

每个班级自动生成 6 位邀请码，家长注册时输入邀请码自动关联到对应班级，无需管理员手动分配。

#### 4. Spring Cache 缓存层

对首页轮播图、任务列表等高频查询接口添加 `@Cacheable` 注解。本地开发使用 Caffeine 嵌入式缓存，生产环境改一行配置即可切换到 Redis。

#### 5. BCrypt 密码加密

所有用户密码使用 BCrypt 算法加密存储，登录时通过 `matches()` 方法比对密文，防止数据库泄露后密码被破解。

#### 6. 年级自动升级

每年 6 月 1 日自动执行：1-5 年级升一级，6 年级标记为毕业班。

---

## 快速启动

### 环境要求

- JDK 21+
- MySQL 8.0+
- Maven 3.6+
- Node.js 18+
- Redis（可选，默认使用 Caffeine 嵌入式缓存）

### 1. 数据库初始化

```bash
mysql -u root -p < code2026.sql
```

数据库名：`school`，默认管理员账号：`admin` / `admin`

### 2. 启动后端

```bash
cd code2026/springboot
mvn spring-boot:run
# 或
mvn clean package -DskipTests && java -jar target/springboot-0.0.1-SNAPSHOT.jar
```

后端运行在 `http://localhost:9090`

### 3. 启动前端

```bash
cd code2026/vue
npm install
npm run dev
```

前端运行在 `http://localhost:5173`

### 4. 配置 AI 助手（可选）

注册 [DashScope](https://dashscope.aliyun.com) 获取 API Key，设置环境变量：

```bash
set DASHSCOPE_API_KEY=sk-xxxxxxxxxxxxx
```

或在 `application.yml` 中直接修改 `spring.ai.dashscope.api-key`。

---

## 默认测试账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | admin | admin |
| 教师 | chen | 111 |
| 家长 | 1 | 1 |

---

## 项目结构

```
code2026/
├── springboot/                 # 后端 Spring Boot
│   └── src/main/java/com/example/
│       ├── ai/                 # AI 智能助手模块
│       │   ├── AIChatService   # RAG 检索 + Prompt 工程 + LLM 调用
│       │   ├── AIController    # POST /ai/chat
│       │   └── AIChatRequest   # 请求 DTO
│       ├── common/             # 公共类（Result、CorsConfig）
│       ├── config/             # 配置（Cache、Redis、BCrypt）
│       ├── controller/         # 28 个 REST 控制器
│       ├── entity/             # 24 个实体类
│       ├── exception/          # 全局异常处理
│       ├── mapper/             # 24 个 MyBatis Mapper 接口
│       ├── service/            # 22 个业务服务类
│       ├── task/               # 定时任务（年级升级）
│       └── vo/                 # 视图对象
│   └── src/main/resources/
│       ├── application.yml     # 主配置
│       └── mapper/             # 24 个 MyBatis XML 映射文件
├── vue/                        # 前端 Vue 3
│   └── src/
│       ├── components/         # 公共组件（AIChat、Footer）
│       ├── router/             # 路由配置
│       ├── utils/              # Axios 封装
│       └── views/              # 40+ 页面组件
│           ├── manager/        # 管理员端
│           ├── teacherManager/ # 教师端
│           └── front/          # 家长端
└── code2026.sql               # 数据库初始化脚本
```

---

## 数据库表（23 张）

`admin` `teacher` `parent` `classroom` `committee` `task` `task_list` `task_assign` `task_skill` `task_submit` `orders` `order_detail` `cart` `submit` `cancel_apply` `collect` `comment` `carousel` `skill` `parent_skill` `parent_committee_apply` `teacher_classroom` `system_config`

---

## 待改进项（面试时主动提到）

- 密码存储：已使用 BCrypt 加密
- 认证方式：当前 Session，了解 JWT 改造方案
- 并发安全：订单创建等场景建议增加分布式锁或数据库唯一约束
- 单元测试：计划对核心算法补充 JUnit 5 + Mockito
- API 文档：可引入 Knife4j / Swagger

---

## License

MIT
