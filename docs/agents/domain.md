# Domain Docs

工程 skills 在探索代码库时如何读取本仓库的领域文档。

## 探索前先读

- `GLOSSARY.md`：仓库根目录的领域术语表，包含产品行为、平台与协作中使用的术语。
- `docs/adr/`：读取涉及当前工作区域的 ADR。

如果这些文件不存在，静默略过。不要提示缺失，也不要主动建议创建；`/domain-modeling` skill（通过 `/grill-with-docs` 和 `/improve-codebase-architecture` 使用）会在术语或决策实际确定时按需创建。

## 文件布局

本仓库采用单上下文布局：

```text
/
├── GLOSSARY.md
└── docs/adr/
    └── NNNN-<slug>.md
```

具体 ADR 以 `docs/adr/` 目录内容为准；ADR 被替代时旧文件会被移除，不要在本文件维护具体 ADR 文件名清单。

## 使用 glossary 中的词汇

当输出中出现领域概念（issue 标题、重构提案、假设、测试名称等）时，使用 `GLOSSARY.md` 中定义的术语，不要改用 glossary 明确避免的同义词。

如果需要的概念尚未出现在 glossary 中，说明要么在引入项目并不使用的说法（重新考虑），要么存在真实缺口（记录给 `/domain-modeling`）。

## 标记 ADR 冲突

如果输出与现有 ADR 冲突，明确指出来源，不要静默覆盖：

> _与 ADR-XXXX（决策名称）冲突，但因为……值得重新讨论。_
