# 后端 TODO 列表（Spring Boot 2.7.18）

| 序号 | 模块 | 任务描述 | 优先级 | 依赖 | 验收标准 |
| --- | --- | --- | --- | --- | --- |
| B1 | 项目骨架 | 使用 Spring Initializr（Web, Security, JPA, Validation, Lombok）初始化项目结构，配置多环境 yml 并明确使用 MySQL 数据源（禁止 H2） | 高 | 无 | 应用可启动，`/actuator/health` 正常，能连接本地/测试 MySQL |
| B2 | 数据库设计 | 建表脚本：`users`、`roles`、`departments`、`reports`，包含唯一部门与预置管理员账号 | 高 | B1 | 执行脚本后数据表/索引齐全，存在管理员账号 |
| B3 | 安全配置 | 基于 Spring Security 实现账号+密码登录、JWT 颁发与校验、权限注解 | 高 | B2 | 登录成功返回 Token，受保护接口需要 `Authorization` |
| B4 | 通用响应 | 统一返回结构（code/message/data）、异常处理器、错误码定义 | 高 | B1 | 异常被捕获，前端收到统一格式 |
| B5 | 认证接口 | `/api/auth/login`、`/api/auth/logout`，实现 RememberMe/Token 过期逻辑（密码按甲方要求明文存储/比对） | 高 | B3 | 接口契约与前端设计一致，集成测试通过 |
| B6 | 用户查询接口 | `/api/users/me` 返回当前用户信息 | 高 | B5 | 登录后可获取用户信息，返回字段齐全 |
| B7 | 周报 CRUD | `GET /current`、`GET /last`、`POST /reports`、`GET /history`，包含周数校验、防重复提交 | 高 | B2 | 根据 ISO 周次规则校验，同一用户同周只能有一条记录 |
| B8 | 部门列表 | `GET /reports/department` 提供经理查看入口，支持成员+时间过滤 | 高 | B7 | 根据角色自动限制单部门数据 |
| B9 | 统计接口 | `GET /reports/statistics` 返回纯文字列表（成员、周次、概述 + 待交名单） | 中 | B7 | 与单元测试比对结果一致 |
| B10 | 后台用户管理 | `/api/admin/users` CRUD、角色校验、`is_ignored` 控制 | 高 | B5/B7 | 仅 MANAGER 可调用，操作会写审计日志 |
| B11 | 后台周报管理 | `/api/admin/reports` 查询与纯文本详情（含 HTML 清洗） | 中 | B10 | 页面展示内容与数据库一致，无导出功能 |
| B12 | 部门配置接口 | `/api/admin/settings/department` 查询/更新唯一部门名称 | 低 | B10 | 更新后缓存/数据库同步 |
| B13 | 数据初始化 | CommandLineRunner/SQL 脚本写入默认角色、部门、管理员账号 | 高 | B2 | 首次启动自动生成必要数据 |
| B14 | 日志与审计 | 记录关键操作（登录、周报提交、后台 CRUD），以便后期审计 | 中 | B5/B7/B10 | 日志包含操作者、时间、参数摘要 |
| B15 | 自动化测试 | 单元测试（Service/Repository）、集成测试（MockMvc），覆盖关键业务 | 中 | 所有功能 | 测试覆盖率 ≥70%，CI 通过 |
| B16 | 部署脚本 | 提供 Spring Profile、Dockerfile、启动脚本（可后续完成） | 低 | B1 | 预留，但当前阶段可不实现 |

> 优先级说明同前端。若甲方改变注册策略或导出格式，需及时同步调整接口定义。
