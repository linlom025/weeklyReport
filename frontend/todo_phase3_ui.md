# 阶段 3：组件库与交互增强 TODO

## 1. Element Plus 按需引入与基础设施
- [x] 检查 `AutoImport` 与 `Components` 生成的 d.ts 并纳入版本控制。
- [x] 清理 `AppToast`、`useUiStore`，统一使用 `useFeedback`。
- [x] 在 TS 配置中增加按需导入类型，确保 CI 通过。

## 2. 高频页面组件替换
- [x] Dashboard：采用 `ElCard`/`ElStatistic`/`ElTimeline`，快捷入口/提醒改为 Element 卡片。
- [x] ManagerStats：使用 `ElCard` + `ElTimeline`/`ElTag`，含空状态。
- [x] AdminUsers / DepartmentSetting / Write 侧栏迁移至 `ElForm`、`ElInput`、`ElSelect`、`ElSwitch`。
- [x] 列表按钮和表头统一为 Element slots + `ElButton`。

## 3. 反馈与对话框统一化
- [x] 详情弹窗、确认对话框替换为 `ElDialog` / `feedback.confirm`。
- [x] 扩展 `useFeedback`（Message/Notification/Confirm），Axios 错误提示统一。
- [x] `DataStateWrapper` 引入 `ElSkeleton`、`ElResult`，统一 Loading/Empty。

## 4. 动画与交互细节
- [x] 接入 `tailwindcss-animate`，为卡片/对话框/按钮统一 `fade`、`slide` 动效。
- [x] 筛选表单（History/ManagerList/AdminReports/AuditLogs）使用 Element Plus `rules`，即时提示日期区间/成员 ID 校验。

## 5. 性能与构建
- [x] 在 `vite.config.ts` 使用 `manualChunks` 拆分 `vue`/`element-plus`/`vendor`，调高 `chunkSizeWarningLimit`。
- [x] 新增 `build:analyze`（`rollup-plugin-visualizer`）以持续监控 bundle，并对 Element Plus 组件分 chunk 处理。
