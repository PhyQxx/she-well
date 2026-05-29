# SheWell（她好）

SheWell 是一个女性健康管理平台，围绕经期管理、备孕、孕期、宝宝成长、健康打卡、知识内容、社区问答、专家咨询、AI 健康助手和运营后台等场景构建。

## 项目组成

| 子项目 | 说明 | 技术栈 | 默认端口 |
| --- | --- | --- | --- |
| `she-well-backend` | REST API 后端 | Java 17、Spring Boot 3.2.5、MyBatis-Plus、MySQL、Redis | 8097 |
| `she-well-ui` | PC 端用户界面 | Vue 3、Vite、Element Plus、Pinia、ECharts | 8091 |
| `she-well-mobile` | 移动端 H5 / 小程序 / App | UniApp、Vue 3、Pinia | 由 UniApp 命令决定 |
| `she-well-admin` | 运营管理后台 | Vue 3、Vite、Element Plus、ECharts | 8013 |

各子项目独立构建，没有 monorepo 级构建工具。

## 核心功能

- 用户登录、验证码登录、用户资料和个人设置
- 经期记录、经期预测、基础体温、排卵记录、同房记录
- 备孕评估、安全期、易孕期和每日受孕概率
- 孕期记录、产检记录、孕期日记、宝宝成长
- 健康打卡、习惯管理、体征记录、健康报告
- 女性健康知识库、发现页、轮播图、热门文章、推荐文章
- 姐妹社区、帖子、评论、点赞、收藏、社区问答
- 专家列表、专家提问、专家回答、专家审核
- AI 健康咨询、每日健康建议、周期分析
- 管理后台：用户、内容、社区、专家、活动、系统配置和数据看板

## 本地运行

### 后端

```bash
cd she-well-backend
mvn spring-boot:run
```

后端依赖：

- Java 17
- MySQL：`127.0.0.1:3306/she_well`
- Redis：`127.0.0.1:6379`

启动后可访问 Knife4j / Swagger 文档：

```text
http://localhost:8097/doc.html
```

### PC 用户端

```bash
cd she-well-ui
npm install
npm run dev
```

默认访问：

```text
http://localhost:8091
```

### 移动端

```bash
cd she-well-mobile
npm install
npm run dev:h5
```

也可以构建微信小程序或 App：

```bash
npm run dev:mp-weixin
npm run dev:app
```

### 管理后台

```bash
cd she-well-admin
npm install
npm run dev
```

默认访问：

```text
http://localhost:8013
```

## 目录结构

```text
she-well/
├── she-well-backend/   # Spring Boot 后端
├── she-well-ui/        # PC 用户端
├── she-well-mobile/    # UniApp 移动端
├── she-well-admin/     # 管理后台
├── AGENTS.md           # Codex 工作说明
└── REDAME.md           # 项目介绍
```

## 本地验证

```bash
node scripts/smoke-check.js
```

数据库初始化脚本位于：

```text
she-well-backend/src/main/resources/db/schema.sql
she-well-backend/src/main/resources/db/data.sql
```
