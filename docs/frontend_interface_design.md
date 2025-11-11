# 前端接口设计文档（Vue 3）

## 1. 范围与目标
- 适用系统：单部门周报平台（Spring Boot 2.7.18 + Vue 3）。
- 覆盖内容：页面与路由、组件结构、状态管理、与后端的接口契约（请求/响应/错误码）、交互流程。
- 设计原则：
  - 仅支持账号+密码登录；管理员账号由数据库预置，普通成员无法自助注册。
  - 经理 = 系统管理员，可访问全部成员数据与后台。
  - 不包含邮件通知、催报、导出、图表或跨部门功能，一切统计以文本呈现。

## 2. 技术栈与基础框架
- Vue 3 + `<script setup>`，配合 Vite 构建。
- 路由：Vue Router 4，采用 history 模式。
- 状态管理：Pinia（`useAuthStore`、`useReportStore`、`useAdminStore`）。
- UI：Element Plus（或同类组件库），配合 Tiptap（@tiptap/vue-3）富文本编辑器。
- 网络：Axios 封装 `request` 实例，统一携带 Token、处理错误。

## 3. 页面 / 路由一览
| 路由 | 页面名称 | 角色 | 主要组件 | 关联接口 |
| --- | --- | --- | --- | --- |
| `/login` | 登录页 | 全部 | `LoginForm` | POST `/api/auth/login`
| `/dashboard` | 个人仪表盘 | 员工/经理 | `SummaryCards`、`PendingAlert` | GET `/api/reports/summary`
| `/write` | 本周周报 | 员工/经理 | `ReportEditor` | GET `/api/reports/current`、POST `/api/reports`
| `/write/last-week` | 上周计划复用 | 员工/经理 | `LastWeekView` | GET `/api/reports/last`
| `/history` | 个人历史 | 员工/经理 | `ReportTable` | GET `/api/reports/history`
| `/manager/list` | 成员周报列表 | 经理 | `FilterBar`、`ReportTable` | GET `/api/reports/department`
| `/manager/stats` | 部门统计 | 经理 | `StatsCards`、`TextReportList` | GET `/api/reports/statistics`
| `/admin/users` | 用户管理 | 经理 | `UserTable`、`UserForm` | GET/POST/PUT/DELETE `/api/admin/users`
| `/admin/reports` | 周报管理 | 经理 | `AdminReportTable` | GET `/api/admin/reports`
| `/admin/settings` | 系统设置 | 经理 | `DepartmentForm` | GET/PUT `/api/admin/settings`

> 说明：当前方案默认仅管理员可在后台开通账号，故无注册页与注册接口。

## 4. 组件与状态设计
### 4.1 认证相关
- `useAuthStore`
  - state：`token`、`currentUser { id, username, role, departmentName, ignored }`。
  - actions：`login(account, password)`、`logout()`、`fetchProfile()`。
  - getters：`isManager`、`isAuthenticated`。
- `LoginForm`
  - 字段：`account`、`password`、`rememberMe`。
  - 交互：提交后调用 `useAuthStore.login`，成功跳转 `/dashboard`。

### 4.2 周报编辑
- `ReportEditor`
  - props：`mode`（current / last_week）。
  - state：`form = { content, lastContent }`、`weekCount`、`year`。
  - 依赖组件：`RichTextEditor`（Tiptap 封装）、`SectionTemplate`。
  - 保存流程：
    1. 进入页面时 GET `/api/reports/current`（若存在草稿回显）。
    2. 提交 POST `/api/reports`，payload：`{ content, lastContent, weekCount, year }`。
    3. 成功后 toast + redirect `/history`。

### 4.3 列表与筛选
- `ReportTable`
  - columns：作者、周次、提交时间、操作（查看/编辑）。
  - props：`mode`（personal / department）。
  - filters：日期范围、成员（仅部门模式）。
  - pagination：`page`、`pageSize`、`total`。
  - 调用接口：
    - 个人：GET `/api/reports/history?page=&size=`。
    - 部门：GET `/api/reports/department?memberId=&start=&end=&page=&size=`。

### 4.4 统计模块
- `StatsCards`：展示 `submittedCount`、`pendingCount`。
- `TextReportList`：以表格/列表形式展示“成员-周次-提交概述”，支持按周次切换。
- 数据来源：GET `/api/reports/statistics?week=` -> `{ submitted: [], pending: [] }`。

### 4.5 后台模块
- `UserTable`
  - CRUD 接口：
    - GET `/api/admin/users?page=&size=&keyword=`
    - POST `/api/admin/users`
    - PUT `/api/admin/users/{id}`
    - DELETE `/api/admin/users/{id}`
  - 表单字段：账号、姓名、角色（下拉：EMPLOYEE / MANAGER）、是否统计、备注。
- `AdminReportTable`
  - 支持按周次、成员搜索与纯文本详情查看，不提供导出。
- `DepartmentForm`
  - GET `/api/admin/settings/department`
  - PUT `/api/admin/settings/department` -> `{ name }`

## 5. API 契约（前端侧约定）
> 统一使用 `Authorization: Bearer <token>`，后端返回 JSON，对所有接口提供 `code`、`message`、`data` 字段。

### 5.1 认证
- **登录** `POST /api/auth/login`
  - 请求：`{ account: string, password: string, rememberMe?: boolean }`
  - 响应：`{ code:0, data:{ token, user:{ id, username, role, departmentName } } }`
- **退出** `POST /api/auth/logout`
  - 请求：空
  - 响应：`{ code:0, message:"logout success" }`

### 5.2 用户 / 组织
- **获取当前用户** `GET /api/users/me`
  - 响应：`{ code:0, data:{ id, account, username, role, departmentName, ignored } }`

### 5.3 周报
- **获取本周草稿/记录** `GET /api/reports/current`
  - 响应：`{ code:0, data:{ content, lastContent, weekCount, year } }`
- **提交周报** `POST /api/reports`
  - 请求：`{ content, lastContent, weekCount, year }`
  - 响应：`{ code:0, data:{ reportId } }`
- **上周内容** `GET /api/reports/last`
  - 响应：`{ code:0, data:{ lastContent, weekCount, year } }`
- **个人历史** `GET /api/reports/history?page=&size=&start=&end=`
  - 响应：`{ code:0, data:{ list:[{id, weekCount, year, createdAt}], total } }`
- **部门列表** `GET /api/reports/department?memberId=&start=&end=&page=&size=`
  - 响应：`{ code:0, data:{ list:[{id, author:{id, username}, contentPreview, submittedAt}], total } }`
- **统计** `GET /api/reports/statistics?week=&year=`
  - 响应：`{ code:0, data:{ submitted:[{userId, username}], pending:[{userId, username}] } }`

### 5.4 后台管理
- **用户列表** `GET /api/admin/users`
- **创建用户** `POST /api/admin/users`
- **更新用户** `PUT /api/admin/users/{id}`
- **删除用户** `DELETE /api/admin/users/{id}`
- **周报管理** `GET /api/admin/reports`
- **部门配置** `GET /api/admin/settings/department` / `PUT /api/admin/settings/department`

所有后台接口需验证 `MANAGER` 角色，前端需拦截未授权状态（`401/403`）并跳转登录或提示。

## 6. 错误与状态处理
- 统一错误码：
  - `401` 未登录 -> 清理 token，跳转 `/login`。
  - `403` 权限不足 -> Toast + 返回上一页。
  - `409` 周报重复提交 -> 弹出确认框，提示已存在记录。
- Loading/Empty/Error 三态组件：
  - `DataStateWrapper` 统一处理接口结果。

## 7. 无障碍与性能
- 所有富文本内容在前端保存前进行长度与危险标签校验。
- 不支持图片或附件上传，编辑器需屏蔽图片/附件按钮。
- 列表分页默认 20 条，可切换 10/50。

## 8. 待确认事项（需甲方/后端答复）
目前无待确认事项，若后续甲方新增需求需另外评估。
