# GovEase Dev Team Git 使用规范

本规范适用于 GovEase 项目的全体开发成员，用于保持良好的协作、提交、分支和合并流程。

---

## 分支策略（Branch Strategy）

采用轻量级功能分支开发流程，包含以下主分支：

- `main`：主分支，仅用于发布和展示，**禁止直接提交与开发**
- `dev`：开发主干分支，所有功能分支合并至此

---

## 功能分支命名规范

- 所有功能开发需从 `dev` 分支创建独立功能分支
- 分支命名统一采用以下格式：

```
feature/<功能模块名>
```

### 示例：

- `feature/login`
- `feature/ui-main`
- `feature/document-upload`
- `feature/search`
- `feature/message`

---

## 提交信息规范（Commit Message）

所有提交信息需遵循以下格式：

```
<类型>: <简要说明>
```

### 提交类型说明：

| 类型       | 说明             |
|------------|------------------|
| feat       | 新功能开发       |
| fix        | Bug 修复         |
| refactor   | 重构代码         |
| style      | UI 样式调整      |
| docs       | 文档修改         |
| test       | 添加/修改测试    |
| chore      | 构建/脚本/配置等 |

### 示例：

- `feat: 添加用户登录验证逻辑`
- `fix: 修复表单无法提交的错误`
- `style: 优化主界面图标样式`
- `docs: 更新模块分工说明文档`

---

## 合并规范（Merge）

- 所有功能开发完成后合并至 `dev` 分支
- **无需强制使用 Merge Request（MR）**，允许开发者自测后合并
- **禁止直接向 `main` 合并或开发**，所有最终发布版本从 `dev` 统一合并并 Tag
