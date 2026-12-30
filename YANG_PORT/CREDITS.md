# 来源、引用与致谢 / Sources, References and Credits

## 1. 官方 Eta（上游基线）

- 仓库：<https://github.com/Mangi-11/Eta>
- 版本：`v3.4.4`（tag `v3.4.4`，commit `83a25e71eed1e5d8dadbd330362e3999b46595d9`，`versionCode 2026111302`，`versionName 3.4.4-debug`）
- 发布页：<https://github.com/Mangi-11/Eta/releases/tag/v3.4.4>
- 作者：蛮吉（Mangi-11）
- 许可：GNU General Public License v3.0（见根目录 [LICENSE](../LICENSE)）
- 本仓库为官方 Eta 的 fork（默认分支 `yang-port-3.4.4` 基于上述 tag）：保留上游 `LICENSE`、`README.md`、`README_EN.md` 与全部上游文件，仅在其上追加/修改低版本兼容修复与已移植功能相关文件。

## 2. 阳家修改版 3.3.0（功能来源）

- 名称：阳家修改版 3.3.0（补丁包），由「阳家」制作。
- 组成：31 层增量补丁（`01`–`31`）与 `feature-commits` 功能提交，内容为对 Eta 的功能增强；该补丁包的 `PORTING.md` 说明其功能集源自 Eta PR #142。
- 上游参考：Eta PR #142 <https://github.com/Mangi-11/Eta/pull/142>；原始功能基于 3.2.0（提交 `d840f06`）开发，先适配到 3.3.0（提交 `9de3a3f`）。
- 使用方式：本仓库**没有**整体重放这 31 层旧补丁，也没有替换源码快照；只把其中可适配的行为按 Eta 3.4.4 的 API 重新实现（见 [YANG_PORT_ETA_3.4.4.md](YANG_PORT_ETA_3.4.4.md) 与 [integration-inventory-20261219.json](integration-inventory-20261219.json)）。未纳入的功能与原因逐层记录在移植文档的「兼容性处置」表中。

## 3. 会话与过程记录

- DeepSeek Harness 会话 `session-79f8e294-60d5-4e9f-adc2-b6c73ab8daf8`（续接 `session-2d66e2c9-8058-4b98-bfe0-1dfd3628a6c2`），2026-12-30 完成第 06 层「功能自检」的核对、实现、测试、构建、设备验收与记录更新。
- 过程与结论沉淀在 [YANG_PORT_ETA_3.4.4.md](YANG_PORT_ETA_3.4.4.md)、[acceptance-status.md](acceptance-status.md)、[remaining-issues-20261219.md](remaining-issues-20261219.md)。

## 4. 上游参考项目（来自 Eta README）

- Pi Coding Agent — <https://github.com/earendil-works/pi>（Agent Runtime 的参考）
- OmniBot — <https://github.com/omnimind-ai/OmniBot>
- libxposed API — <https://github.com/libxposed/api>
- COUI-Kit — <https://github.com/itoseo/COUI-Kit>（UI 组件库）
- Miuix — <https://github.com/compose-miuix-ui/miuix>（UI 组件库）

## 5. 证据脱敏说明

- `YANG_PORT/evidence/` 与 `YANG_PORT/` 下的记录中，真机序列号已替换为 `<redacted-device-serial>`，本地绝对路径替换为 `<workspace>` / `<user>`；其余内容保持原样。
- 原始证据（未脱敏）保留在最初工作区的 `acceptance/` 目录，不在本仓库内。

## 6. 许可与合规

- 本仓库整体按 GPL-3.0 分发（根目录 [LICENSE](../LICENSE)）。任何再分发或衍生发布须保留该许可，并提供对应源码。
- 官方 Eta 与阳家修改版 3.3.0 的著作权归各自作者所有；本仓库的移植工作不主张对上游代码的所有权。
