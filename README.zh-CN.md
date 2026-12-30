<div align="center">

<img src="she-well-ui/public/favicon.svg" width="72" alt="SheWell">

# SheWell 她好

女性健康生活方式管理 · 记录每一个日常

<a href="README.md">English</a> · <strong>简体中文</strong>

<img src="docs/badges/java.svg" alt="Java 17"> <img src="docs/badges/spring-boot.svg" alt="Spring Boot 3.2.5"> <img src="docs/badges/vue.svg" alt="Vue 3"> <img src="docs/badges/uniapp.svg" alt="UniApp H5 | MP">

<a href="docs/FEATURES.md">图文功能手册</a> · <a href="docs/SETUP.md">部署与环境变量</a> · <a href="docs/UI_GUIDELINES.md">UI 规范</a>

</div>

![健康工作台（隔离演示数据）](docs/screenshots/workspace.png)

## 项目概览

SheWell 将经期与生活记录、备孕及孕期记录、宝宝成长、健康打卡、知识内容、社区问答和 AI 助手集中在一个平台。暖杏花语统一三端视觉与原创图标。

## 功能亮点

- 健康工作台、周期日历、历史记录与自定义习惯。
- 周期趋势、基础体温及其他生活记录、备孕及孕期入口。
- 健康知识、姐妹社区、问答、提醒、成就与个人设置。
- 运营端数据概览、用户、内容、专家、社区审核、活动及 AI 配置。

周期预测、健康评分与 AI 内容仅供记录参考，不用于避孕或医学诊断。部分接口为演示模式，管理端尚无独立角色校验，不宜直接公网开放。

## 截图与文档

| 移动 H5 | 运营后台 |
| --- | --- |
| ![移动首页](docs/screenshots/mobile-index-index.png) | ![运营数据看板](docs/screenshots/admin-dashboard.png) |

[40 张实际运行截图及操作说明 →](docs/FEATURES.md)（2026-12-30，隔离演示夹具，无真实健康数据）。

## 技术栈与项目结构

| 目录 | 技术 | 本地端口 |
| --- | --- | --- |
| [she-well-backend](she-well-backend/) | Java 17、Spring Boot 3.2.5、MyBatis-Plus / MySQL / Redis | 8097 |
| [she-well-ui](she-well-ui/) | Vue 3、Vite、Element Plus、Pinia、ECharts | 8091 |
| [she-well-mobile](she-well-mobile/) | UniApp、Vue 3、Pinia | 由 H5 编译器分配 |
| [she-well-admin](she-well-admin/) | Vue 3、Vite、Element Plus、ECharts | 8013 |

## 从源码运行

1. 按[部署说明](docs/SETUP.md)准备 MySQL、Redis 与项目专属环境变量，审核生成的数据库初始化 SQL。
2. 在后端目录运行 `mvn spring-boot:run`（JDK 17）。
3. 分别在 PC 与管理端目录运行 `npm install`、`npm run dev`。
4. 移动端按[部署说明](docs/SETUP.md)配置 HBuilderX 或 UniApp CLI 后启动 H5。

## 许可

当前仓库没有声明开源许可证；第三方依赖遵循各自许可。未经权利人授权，不默认授予再分发许可。
