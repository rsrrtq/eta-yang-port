# Eta × 阳家 3.3 精选移植 — 可选工具显示修复 + 第 06 层「功能自检」

## 更新（2027-01-01）：Flyme 设置页「辅助应用」显示「无」修复（应用内设置默认数字助理）
**问题**：在魅族 Note 8（Flyme 7 / Android 8.1）的「设置 → 辅助应用和语音输入」页里，辅助应用始终显示「无」，点击可选中 Eta，但返回摘要页仍显示「无」；「使用屏幕上的文字内容 / 使用屏幕截图 / 闪烁屏幕」三个开关切换后不写回任何系统设置。

**根因**：该页的 `com.android.settings.applications.assist.ManageAssist` 的 `buildPreferenceControllers` 返回空列表（APK 中没有 AOSP 8.1 的 `DefaultAssistPreferenceController` / `DefaultVoiceInputPreferenceController`），`manage_assist.xml` 的 `default_assist` 摘要只是静态字符串 `app_list_preference_none`（“无”）；`DefaultVoiceInputPicker` 的「语音输入」行也永远为空。设置页本身不可信；系统层其实已把 `assistant` / `voice_interaction_service` / `voice_recognition_service` 指向 Eta，`dumpsys voiceinteraction` 显示 `mComponent=Eta`、`mBound=true`，按助手键可唤起 Eta 浮窗。另外 `am force-stop io.github.mangi.eta` 会被 Flyme 把 `assistant`、`voice_interaction_service` 重置回 Google 并清空无障碍服务。

**修复**：新增 `agent/voice/DefaultAssistantRole.kt`（读取 `voice_interaction_service` → `assistant` 判定当前辅助应用；Android 10+ 用 `RoleManager.createRequestRoleIntent(ROLE_ASSISTANT)`，Android 8.1 且已授权 Root 时 `BoundedRootCommandExecutor` 写三项 secure 设置并读回校验）。设置页「数字助理应用」行新增真实状态摘要（已设为默认数字助理 / 当前默认数字助理：X / 未设置默认数字助理），点击打开确认对话框：未设置时「设为默认数字助理」，已设置时「打开系统设置」；页面 `ON_RESUME` 时刷新。新增三语文案与 `DefaultAssistantRoleTest`（6 项）。

**验证**：`compileDebugKotlin` / `:app:assembleDebug` 通过；`DefaultAssistantRoleTest` 6/6 通过。API 27 真机：Eta 设置 → 数字助理应用 显示「当前默认数字助理：Google」，点击 →「设为默认数字助理」→ secure 三项写为 Eta（读回一致），行摘要变为「已设为默认数字助理」，按助手键进入 `EtaAssistantOverlay`；`am force-stop` 后 Flyme 重置回 Google，再次在 Eta 内点「设为默认数字助理」可恢复。重新计算源码清单：1,164 个文件，SHA-256 `C69FDC579DB8A256720ED599FF9BE4BD2BF2E567F183D2131753374E8481730A`。证据见 `evidence/assistant-role-20270101/`。

---

## 更新（2027-01-01）：可选工具安装后不显示修复

**问题**：Linux 工具环境页的可选工具（Python / Node.js / SSH）安装成功后，界面始终不显示「已安装」。

**根因**：`LinuxPackageProfileInstaller` 与 `LinuxApkAnalysisInstaller` 在 chroot 内以 root 身份写出 `.eta-*-ready` 完成标记后未回标 SELinux 上下文，marker 停留在 `app_data_file:s0`（缺少 app 进程的 MCS 类别），app 进程读取被拒，就绪判定被静默误报为未安装。公共工具安装路径已有整体 `chcon` 回标，故不受影响。

**修复**：`LinuxEnvironmentPaths` 新增 `relabelFileForApp()`（CHROOT 写 marker 后按 app 数据上下文 `chcon`；PROOT 直接通过），两条 profile 安装路径在写 marker 成功后调用它，失败按安装失败处理（重装自愈）。

**验证**：`compileDebugKotlin` 通过；`AlpineEnvironmentInstallerTest` 10/11（唯一失败为 Windows 无 POSIX `sh` 的既有环境性问题）；`:app:assembleDebug` 成功；API 27 真机覆盖安装后可选工具区 Python / Node.js / SSH 显示「已安装」，未安装项正确显示「安装」。对应源码锁 1,162 个文件、清单 SHA-256 `F45853800FA5C35960CCEBC251436B6F2C84013AFF32ED278578FFE3AF036FD9`。

---

# 第 06 层「功能自检」

基于官方 Eta `v3.4.4`（commit `83a25e7`）的 fork 分支 `yang-port-3.4.4`。对应源码锁 1,162 个文件、清单 SHA-256 `4910ADBC238E01278E6F0C0527D2F27C230FF86418EDAC4ABE59B3847D457A47`。

## 本版内容

- 新增「设置 → 关于 → 功能自检」页面（COUI / MIUIX 双风格），20 项检查：权限与环境 7 项、数据与存储 4 项、已内置功能 9 项；支持重新检测、权限项跳转系统设置、Root 项跳转「系统增强」。
- 接入 `AppRoute.FeatureSelfCheck`、路由标题、设置入口与简体中文 / 繁体中文 / 英文三语文案。
- 包含前序的 API 27 低版本兼容修复与 Yang 其他精选移植层（04/05/08/09/17/19/22–23/26/27–29/30 子集）。
- 未改动 Room schema（26）与构建身份（`io.github.mangi.eta`，minSdk 27，targetSdk 37，versionCode `2026111302`）。

## 验证

- 定向主机测试 13/13 通过；集成契约测试 4/4 通过。
- `:app:assembleDebug` 成功：APK 35,492,990 字节，SHA-256 `1B89A3DE79821E869FB8E384D3E54D993BA6B7EDD78290E4AE34B9EC81C1898B`。
- API 27 真机（Meizu Note 8）覆盖安装并保留数据：自检页 20 项、2 项待处理（无障碍服务、后台运行），数据库 v26 / 13 会话 / 1,135 消息、2 份崩溃记录、`MEMORY.md` 5.6 KB；刷新、跳转与返回正常；logcat 无 Eta FATAL。

## 附件

- `Eta-v3.4.4-debug-selfcheck-20261230.apk` — Debug 构建（未签名发布），minSdk 27，arm64-v8a。SHA-256 同上。

完整变更、移植边界与证据见 [YANG_PORT/README.md](README.md)、[移植记录](YANG_PORT_ETA_3.4.4.md) 与 [验收证据](evidence/selfcheck-20261230/)。
