# Issue tracker: GitHub

仓库：`Qxy0happy/zhihu-plus-plus-next`（`zly2006/zhihu-plus-plus` 的 fork）。本仓库的 issue 与 spec 存放在 fork 的 GitHub Issues，所有操作使用 `gh` CLI。

## 约定

- **创建 issue**：`gh issue create --title "..." --body "..."`。多行正文使用 heredoc。
- **读取 issue**：`gh issue view <number> --json number,title,body,labels,comments`。
- **列出 issue**：`gh issue list --state open --json number,title,body,labels,comments --jq '[.[] | {number, title, body, labels: [.labels[].name], comments: [.comments[].body]}]'`，按需添加 `--label` 和 `--state` 过滤。
- **将 issue 设为父 issue 的子 issue**：`gh issue create --parent <parent> ...`，或事后执行 `gh issue edit <parent> --add-sub-issue <child>`（`gh` 2.94+）。旧版 `gh` 使用 `gh api --method POST repos/<owner>/<repo>/issues/<parent>/sub_issues -F sub_issue_id=<child-db-id>`（需要数据库 ID，见 **阻塞关系**）。若不支持 sub-issues，在子 issue 正文开头写 `Part of #<parent>`。
- **阻塞关系**：使用 GitHub 原生的 issue dependencies，这是规范且 UI 可见的表示。添加边：`gh issue create --blocked-by <n>,<n> ...` 或 `gh issue edit <child> --add-blocked-by <blocker>`（`gh` 2.94+）。旧版 `gh`：`gh api --method POST repos/<owner>/<repo>/issues/<child>/dependencies/blocked_by -F issue_id=<blocker-db-id>`，其中 `<blocker-db-id>` 是阻塞 issue 的数字数据库 ID（`gh api repos/<owner>/<repo>/issues/<n> --jq .id`，不是 `#number` 或 `node_id`）。若依赖功能不可用，在子 issue 正文开头写 `Blocked by: #<n>, #<n>`。当所有阻塞 issue 都关闭后，该 ticket 才算解除阻塞。
- **统计未关闭的阻塞 issue**：`gh api repos/<owner>/<repo>/issues/<n> --jq .issue_dependencies_summary.blocked_by`（只计未关闭的 blocker；0 表示可开始）。`gh issue view <n> --json blockedBy` 也会列出已关闭的 blocker，需要过滤：`--jq '[.blockedBy.nodes[] | select(.state == "OPEN")] | length'`。
- **评论 issue**：`gh issue comment <number> --body "..."`
- **添加或移除标签**：`gh issue edit <number> --add-label "..."` / `gh issue edit <number> --remove-label "..."`
- **关闭**：先发布说明 `gh issue comment <number> --body "..."`，再执行 `gh issue close <number>`。对已关闭的 issue，`gh issue close --comment` 会丢弃评论但仍以 0 退出。

从 `git remote -v` 推断仓库；在 clone 内运行时 `gh` 会自动这样做。

只向用户自己的仓库提交 issue。除非用户拥有 `mattpocock/skills`（这些 skills 的来源仓库），否则不要向该仓库提交。在 fork 中，`gh` 默认可能指向 upstream 父仓库，因此每次会话首次执行 `gh issue create` 前，先用 `gh repo view --json nameWithOwner` 检查目标；如果不是用户的仓库，先与用户确认。

## Pull request 作为 triage 入口

**PRs as a request surface: no.** _（如果本仓库把外部 PR 当作功能请求，改为 `yes`；`/triage` 会读取此标记。）_

当设置为 `yes` 时，PR 会经过与 issue 相同的标签和状态处理，使用对应的 `gh pr` 命令：

- **读取 PR**：`gh pr view <number>`，然后 `gh pr view <number> --comments`（非 TTY 下 `--comments` 只输出评论，不输出正文），以及 `gh pr diff <number>`。
- **列出待 triage 的外部 PR**：`gh api --paginate 'repos/{owner}/{repo}/pulls?state=open' --jq '.[] | select(.author_association | IN("OWNER","MEMBER","COLLABORATOR") | not) | {number, title, author: .user.login, author_association, labels: [.labels[].name]}'`
- **评论、加标签或关闭**：`gh pr comment`、`gh pr edit --add-label`/`--remove-label`、`gh pr close`。

GitHub 的 issue 与 PR 共用一个编号空间，因此单独的 `#42` 可能是 issue 也可能是 PR：先用 `gh pr view 42` 解析，失败后再回退到 `gh issue view 42`。

## 当 skill 要求“发布到 issue tracker”时

创建一个 GitHub issue。

## 当 skill 要求“获取相关 ticket”时

按上面的 **读取 issue** 读取。

## Wayfinding 操作

供 `/wayfinder` 使用。**map** 是一个 issue，**child** issue 是 ticket。

- **Map**：一个标记为 `wayfinder:map` 的 issue，正文包含 Notes / Decisions so far / Fog 三部分。`gh issue create --label wayfinder:map`。
- **Child ticket**：以 GitHub sub-issue 关联到 map（见前面的 sub-issue 操作）。不支持 sub-issues 时，把 child 加入 map 正文的任务列表，并在 child 正文开头写 `Part of #<map>`。标签使用 `wayfinder:<type>`（`research`/`prototype`/`grilling`/`task`）。领取后将 ticket 分配给负责的开发者。
- **阻塞关系**：见“约定”中的 **阻塞关系**。
- **Frontier 查询**：列出 map 下处于 open、无 assignee、无未关闭 blocker 的 sub-issue，按 map 顺序排列，取第一个：`gh api --paginate repos/{owner}/{repo}/issues/<map>/sub_issues --jq '.[] | select(.state == "open" and (.assignees | length) == 0 and .issue_dependencies_summary.blocked_by == 0) | "#\(.number) \(.title)"'`。没有 sub-issues 时，从 map 的任务列表读取 children，跳过已有 assignee 或在 `Blocked by` 行中有未关闭 issue 的项。
- **领取**：`gh issue edit <n> --add-assignee @me`，这是该会话的首次写操作。
- **解决**：先 `gh issue comment <n> --body "<answer>"`，再 `gh issue close <n>`，然后在 map 的 `## Decisions so far` 标题下添加 context pointer（gist + link）。
