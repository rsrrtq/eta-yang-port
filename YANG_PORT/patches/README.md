# 补丁说明

`eta-3.4.4-yang-port.patch` 是「官方 Eta `v3.4.4`（tag，commit `83a25e7`）→ 本 fork 默认分支 `yang-port-3.4.4`」的源码差异（二进制安全），不含 `YANG_PORT/` 文档与证据目录。

补丁内容：

- 前序会话完成的 API 27 低版本兼容修复（minSdk 33 → 27、API 级别保护、调试验收组件等）；
- Yang 精选功能移植子集：04/08 崩溃记录、05 运行时重连回放与工具串行锁、**06 功能自检**、09 记忆自动精简开关、17 文本库只读元数据、19 损坏记录容错、22–23 草稿落盘、26 中断工具恢复、27–29 记忆冷热分区、30 运行时胶囊打开 Eta；
- 对应测试与三语字符串。

## 应用方式

在官方 Eta `v3.4.4` 源码根目录执行：

```bash
git apply --check /path/to/eta-3.4.4-yang-port.patch
git apply /path/to/eta-3.4.4-yang-port.patch
```

若目录不是 git 仓库，可先 `git init` 并提交基线后再应用；若存在换行差异，可尝试 `git apply --3way` 或 `patch -p1`。

补丁只含本分支相对上游的改动，不重放阳家的 31 层旧补丁，也不改变 Room schema 与构建身份。
