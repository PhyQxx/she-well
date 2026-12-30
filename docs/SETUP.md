# SheWell 部署与验收

[中文首页](../README.zh-CN.md) · [English](../README.md) · [功能手册](FEATURES.md)

## 本地准备

- JDK 17 / Maven；Node.js 与 npm（PC、管理端 Vite）；移动端 UniApp Vue 3，亦可使用 HBuilderX 5.39。
- 独立开发 MySQL 库、账号与 Redis 实例或 DB 编号；上传场景需配置 FTP 及文件访问前缀。
- 仓库未跟踪数据库迁移文件。不要连接正式库进行演示验收。

### 初始化数据库

在仓库根目录执行 `node scripts/generate-db-init.js`：根据当前实体类生成 `she-well-backend/src/main/resources/db/schema.sql` 和 `data.sql`，脚本本身不连接数据库。SQL 包含创建/使用 she_well 库、建表和系统配置 seed。**生成结果需人工校验字段类型、索引、权限与数据库版本，不是已验收迁移脚本。** 仅在专用空测试库审核后导入；seed 重复执行会更新配置值，不要直接对正式库执行。首次管理员账号的初始化流程尚未验证。

### 分端启动

| 端 | 目录 | 命令 | 默认访问 |
| --- | --- | --- | --- |
| 后端 | she-well-backend | `mvn spring-boot:run` | http://localhost:8097 |
| PC | she-well-ui | `npm install && npm run dev` | http://localhost:8091 |
| 管理端 | she-well-admin | `npm install && npm run dev` | http://localhost:8013 |
| 移动 H5 | she-well-mobile | `npm install && npm run dev:h5` | 编译器输出地址 |

PC/后台开发代理将 /api 指向 localhost:8097；移动端 `src/api/index.js` 的 BASE_URL 当前直接使用 localhost:8097。真机与正式环境须替换为实际可达且满足 HTTPS/平台域名要求的地址。开发时可访问 http://localhost:8097/doc.html（若启用 Swagger）。

## 构建与部署

- 后端：`mvn clean package`；单元测试 `mvn test`。
- PC 与后台各自 `npm run build`；部署各自 dist，SPA history 路由回退到 index.html，/api 反代后端。
- 移动端：仓库声明 `npm run build:h5`、`npm run build:mp-weixin`、`npm run build:app`。本次使用 HBuilderX 5.39 的 UniApp 编译器在隔离目录实际构建 H5 与微信小程序，未验证原生 App 打包签名。小程序须配置真实 AppID、域名校验与发布资质。
- GitHub Actions `.github/workflows/jpom-main-build.yml` 在 main 推送时向 Jpom 请求 backend、admin、frontend 三个构建队列（需对应 Secret），移动端不在该矩阵内；入队不代表部署成功。
- 当前管理 API 无独立角色校验，AI 后端存在 demo 实现。正式上线前必须完善角色/数据权限、验证码、隐私合规及真实 AI 服务验证；配置强 JWT、独立账号、关闭 Swagger、控制日志并限制公网访问。不要把健康信息或密钥写入源码/截图。

## SheWell 专属环境变量（OpenIDEA / Jpom）

后端配置文件：`she-well-backend/src/main/resources/application.yml`。所有显式环境变量统一使用 `SHE_WELL_`，不再通过旧通用占位符取值。启动时已对显式设置的专属环境变量提高优先级，防止同名 Spring 系统环境被其他项目覆盖。项目的本地默认端口为 8097；PC、管理端及移动端当前源码均指向 8097。

| 变量 | 用途／本地默认值 |
| --- | --- |
| SHE_WELL_SERVER_PORT | 后端端口，8097 |
| SHE_WELL_DB_URL | MySQL JDBC URL，127.0.0.1:3306/she_well |
| SHE_WELL_DB_USERNAME | 数据库账号 |
| SHE_WELL_DB_PASSWORD | 数据库密码 |
| SHE_WELL_REDIS_HOST | Redis 主机，127.0.0.1 |
| SHE_WELL_REDIS_PORT | Redis 端口，6379 |
| SHE_WELL_REDIS_PASSWORD | Redis 密码，默认空 |
| SHE_WELL_REDIS_DATABASE | Redis DB 编号，默认 0 |
| SHE_WELL_JWT_SECRET | 项目独立的强密钥，至少 32 字节，建议 64 位随机字符 |
| SHE_WELL_JWT_TTL | Token 有效期，86400000 毫秒 |
| SHE_WELL_FTP_HOST | FTP 主机，127.0.0.1 |
| SHE_WELL_FTP_PORT | FTP 端口，21 |
| SHE_WELL_FTP_USERNAME | FTP 账号 |
| SHE_WELL_FTP_PASSWORD | FTP 密码 |
| SHE_WELL_FTP_BASE_PATH | FTP 根目录，默认 /；部署时建议使用专用目录 |
| SHE_WELL_FTP_URL_PREFIX | 文件访问地址前缀，默认 http://127.0.0.1 |
| SHE_WELL_SWAGGER_ENABLED | Knife4j / OpenAPI 文档与 Swagger UI 开关，开发默认 true，正式建议 false |

OpenIDEA → 运行/调试配置 → Spring Boot → SheWell 后端启动类 → 环境变量，粘贴下面的分号分隔模板（替换实际账号、密钥和地址，而不是提交到项目文件）。

```text
SHE_WELL_SERVER_PORT=8097;SHE_WELL_DB_URL=jdbc:mysql://127.0.0.1:3306/she_well?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8;SHE_WELL_DB_USERNAME=<账号>;SHE_WELL_DB_PASSWORD=<数据库密码>;SHE_WELL_REDIS_HOST=127.0.0.1;SHE_WELL_REDIS_PORT=6379;SHE_WELL_REDIS_PASSWORD=;SHE_WELL_REDIS_DATABASE=0;SHE_WELL_JWT_SECRET=<独立32字节以上随机密钥>;SHE_WELL_JWT_TTL=86400000;SHE_WELL_FTP_HOST=127.0.0.1;SHE_WELL_FTP_PORT=21;SHE_WELL_FTP_USERNAME=<FTP账号>;SHE_WELL_FTP_PASSWORD=<FTP密码>;SHE_WELL_FTP_BASE_PATH=/;SHE_WELL_FTP_URL_PREFIX=http://127.0.0.1;SHE_WELL_SWAGGER_ENABLED=true
```

Jpom 使用相同变量名并替换为该项目的正式连接参数。Redis 使用独立实例或独立 DB（不同 Redis DB 不是安全隔离）；FTP 账号/目录、JWT 密钥及 MySQL 库独立。旧源码中的开发回退值保留，但默认 JWT 字符串不足 32 字节，必须显式设置有效密钥才能生成 Token。切换正式环境的 JWT 密钥会使旧 Token 失效，正式部署前应迁移原值而不是随意轮换。专属变量显式设置时优先于共享系统环境；多项目部署请完整配置专属变量，避免未配置项仍被 Spring Boot 的通用直接绑定影响。不要在全局注入 SERVER_PORT、SPRING_DATASOURCE_*、SPRING_DATA_REDIS_* 等通用属性。命令行参数、JVM 系统属性仍保持 Spring 本来的优先级。若修改后端端口，须同步更新三个前端的代理/API 地址。


## 本次验收边界（2026-12-30）

| 验证项 | 结果 |
| --- | --- |
| 后端 JDK 17 单元测试 | 7/7 通过（含环境变量优先级） |
| PC / 管理端 Vite，移动 H5 / 微信小程序编译 | 四项通过 |
| 隔离浏览器回归 | 39 页面 + 3 交互，42/42 通过，无 JS 异常 |
| 旧 P0 静态契约检查 | 9/16 通过；7 项失败（端口字面量、缺失历史分析文档和生成 SQL、移动 AI 模型调用字面量） |
| 真实数据库、短信、FTP 上传、在线 AI、真机和生产部署 | 未验收 |

旧检查可用 `node scripts/verify-p0-contracts.js` 或 `node scripts/smoke-check.js` 执行；其部分断言指向不在仓库的历史文件或旧配置，不代表上述构建通过即等于端到端业务验收。


## Jpom 正式部署配置补充（2026-12-30）

- 保持本地默认 8097/8091/8013；正式后端固定 18080，通过 Jpom 独立 JVM 参数与 `SHE_WELL_SERVER_PORT` 明确指定，避开共享 SERVER_PORT。
- Jpom 专属运行变量指定已存在的 she_well 库、仅本库 DML 权限的独立数据库账号、Redis DB 13、独立签名密钥及关闭 Swagger；实际密码仅存部署系统私密变量。
- main 推送或手动触发可分别请求后端、PC 和管理端构建；后端发布后自动重启，两个前端仍为静态文件发布。生产反代 /api 应指向正式后端端口。
- 不执行数据库初始化、不写测试业务数据；移动端不在本次自动发布范围内。
