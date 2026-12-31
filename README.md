# 华利弗随身管家（Android）

《Crave Saga（华利弗 / 神绊的导师）》手机端辅助工具，原「华利弗的私人管家」。自建 WebView 外壳 + 页面内纯桥接脚本，不截图识别、不使用 9223/9224 端口、不修改游戏客户端，只读取页面节点状态并触发游戏按钮。

## 功能

- **服务器入口**：日服（DMM/FANZA）、台服 EROLABS、DMM 全年龄版本切换。
- **团体战支援**：玩家自行筛选（直接进房）或脚本筛选（全 BOSS、HELL/ULTRA）；进房人数上限可编辑 / 不限人数；自动喝 RP 药（默认只喝活动药，可选活动药 + 普通药，不使用神绊石）。
- **团体战自发**：极速模式（默认，走桥接口）/ 截图自发模式切换。
- **关卡连战 / 能力锻造 / 救援 / 催加载**：纯桥接自动操作。
- **队伍检视**：当前队伍面板数值、技能与统计（MVP / 准 MVP 等）。
- **游戏百科**：从游戏内官方 Master 只读读取魂友、神器、武器、道具；列表与详情名称、技能名优先套用台服官译词库，魂友简介与技能描述优先套用内置中文 Wiki 离线表，未命中的长描述按需联网机翻并缓存（独立线程池，不占头像下载队列）；支持「定位」当前游戏内打开的魂友/神器/武器详情；CRT 按百分比显示；图标懒加载并缓存到应用私有目录。
- **官译词库与离线中文表在线更新**：APP 启动时自动检查 `update/official_wiki_zh.js` 与 `update/wiki_zh_text.js`（通过 GitHub API contents 接口读取，raw 地址兜底，6 小时内最多检查一次），校验后缓存到本地；离线或拉取失败使用安装包内置数据。
- **设置**：日间 / 夜间模式、悬浮图标可拖动、脚本面板可收起、设置项持久化、日志上限与清空、**检测版本更新**（查询 GitHub 最新发行版，在应用内直接下载 APK 并调起系统安装器，不跳转浏览器；首次安装需允许「安装未知应用」）。

## 下载

前往 GitHub Releases 下载最新 APK：

https://github.com/flyk182/valefor-butler/releases

## 源码与构建

- 工程根：`ValeforButler`
- `app/src/main/java/com/mitelove/valefor/butler/MainActivity.java`：WebView 外壳、界面、桥接注入、游戏百科原生层与词库更新。
- `app/src/main/java/com/mitelove/valefor/butler/UpdateFileProvider.java`：内部升级包 URI 提供器，供系统安装器读取已下载的 APK。
- `app/src/main/assets/`：`hlf_hook.js`、`hlf_helpers.js`、`hlf_mobile_ext.js`、`team_inspect.js`、`game_wiki.js`、`hlf_orchestrator.js`、`official_wiki_zh.js`（内置官译兜底词库）、`wiki_zh_text.js`（内置魂友离线中文表）。
- `update/official_wiki_zh.js`：线上官译词库更新文件，格式 `window.__HLF_OFFICIAL_ZH__ = {...};`。
- `update/wiki_zh_text.js`：线上魂友离线中文表，由 `tools/gen_wiki_text_zh.py` 从 PC 端 `wiki_data` 生成，格式 `window.__HLF_WIKI_ZH_TEXT__ = {"c": {...}};`。
- `tools/build.ps1`：aapt2 + javac + d8 + zipalign + apksigner 直接打包（需要 JDK 17 与 Android SDK 34 build-tools）。
- 重新构建：在 PowerShell 运行 `ValeforButler\tools\build.ps1`。

## 词库更新维护

修改 `update/official_wiki_zh.js` 或重新生成 `update/wiki_zh_text.js` 并推送到 `main` 后，已安装的 APP 会在下次启动检查时（间隔满 6 小时）自动拉取并替换本地缓存，无需重新发版。

- 官译词库格式：`window.__HLF_OFFICIAL_ZH__ = { "日文原文": "中文译文", ... };`（至少 1000 条）
- 离线中文表格式：`window.__HLF_WIKI_ZH_TEXT__ = { "c": { "角色gameId": { "d": "简介", "n": "普通攻击", "s": { "技能名": "描述" }, "p": ["被动1", ...] } } };`（至少 50 个角色）

## 发布

```powershell
python tools/publish_github.py --version 0.10.21 --apk "华利弗随身管家-v0.10.21.apk" --notes "更新说明"
```

脚本会自动读取 `%USERPROFILE%\.config\hlf_secret_garden\github_token.txt` 中的 GitHub 令牌，创建发行版并上传 APK；加 `--dict` 可同时把本地 `update/official_wiki_zh.js` 与 `update/wiki_zh_text.js` 推送到仓库。

