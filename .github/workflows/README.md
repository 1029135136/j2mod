# GitHub Actions 工作流说明

## Maven CI 工作流 (maven.yml)

这个工作流专为 j2mod 项目的 Java 模块系统支持而设计。

### 主要特性

1. **多版本 Java 支持**
   - 在 Java 11, 17, 21 上进行构建测试
   - 确保向前兼容性

2. **模块系统验证**
   - 检查 `module-info.java` 文件存在
   - 验证 JAR 文件包含模块信息
   - 显示模块描述符内容

3. **分支支持**
   - `development` 分支（主要开发分支）
   - `master` 分支（稳定版本分支）

4. **构建步骤**
   - Maven 配置验证
   - 模块化编译
   - 测试运行（如果可用）
   - 包构建
   - 构件上传

### 工作流触发条件

- 推送到 `development` 或 `master` 分支
- 针对这些分支的 Pull Request

### 构建输出

- 构建成功后，Java 17 版本会上传构建产物
- 构件保存 30 天
- 依赖关系图自动更新（仅 Java 17）

### 使用说明

1. 确保项目包含有效的 `module-info.java`
2. Maven 配置支持 Java 9+ 编译
3. 测试失败不会中断构建流程（continue-on-error）