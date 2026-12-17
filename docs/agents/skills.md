# Workspace Skills

本仓库的 agent skills 位于 `.agents/skills/`；从外部安装的技能由 `skills-lock.json` 记录来源与版本，仓库自有的技能也放在 `.agents/skills/`。

## 安装与更新

- 在仓库根目录使用 `vpx`，只安装到当前 workspace 时显式加 `--project`，不要使用 `-g`：

  ```bash
  vpx skills add <source> --skill <name> --agent universal --project --yes --no-gitignore
  ```

- 安装或更新后核对 `skills-lock.json` 与 `.agents/skills/<name>/SKILL.md`。由 CLI 管理的技能不要手工修改，以免与锁文件失配。

## Agent 目录

- `.agents/skills/` 是 workspace 内唯一的真实副本，支持 universal 目录的 agent 直接读取。
- `skills-lock.json` 中记录的技能同时以相对软链接出现在 `.claude/skills/<name>`，供 Claude Code 读取：

  ```bash
  ln -s ../../.agents/skills/<name> .claude/skills/<name>
  ```

  新增或更新 CLI 安装的技能后补齐对应软链接。
