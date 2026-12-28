<div align="center">

<img src="./images/brand.svg" width="300"/>

<br>
<br>

[![CI](https://img.shields.io/github/actions/workflow/status/opanel-mc/ytpanel/ci.yml)](https://github.com/opanel-mc/ytpanel/actions/workflows/ci.yml)
[![LICENSE](https://img.shields.io/badge/license-GPL_3.0-blue.svg "LICENSE")](./LICENSE)
[![Discord](https://img.shields.io/discord/1498964171331604572?logo=discord&logoColor=fff&color=5865f2&label=discord)](https://discord.gg/agFxufTMqC)
[![Stars](https://img.shields.io/github/stars/opanel-mc/ytpanel.svg?label=Stars)](https://github.com/opanel-mc/ytpanel/stargazers)

> Minecraft 服务器管理面板

[English](README.md) | 中文

</div>

## 简介

YTPanel 是一个为 Minecraft 服务器管理员制作的管理面板，它以服务端插件的形式运行，支持 Paper、Leaves、Folia、Fabric、Forge、NeoForge 甚至是 Pumpkin 服务器。通过网页端面板，您可以以更可靠、直观和简便的方式管理您的服务器！

### 功能特性

YTPanel 的功能包括：

- 仪表盘：提供服务器的全面概览
- 多服务器管理：在一个主面板中添加、导入并切换多个已安装 YTPanel 的服务端（主面板需运行在 Java 端，远程服务端需使用访问密钥登录，暂不支持 OIDC 服务端）
- 存档管理：帮助您通过简单的界面轻松上传、下载、删除或启用世界存档
- 玩家管理：帮助您管理玩家、封禁玩家和白名单，并执行踢出、封禁或更改权限等操作
- 游戏规则编辑器：帮助您无需输入任何命令即可编辑游戏规则
- 插件管理器：帮助您启用 / 禁用插件或模组，或查看插件的详细信息
- 终端控制台：可以直接从 Web 面板发送消息或执行命令
- 内置实时地图查看器
- 服务器日志管理器和查看器
- MCP 服务器: 通过[YTPanel MCP](https://github.com/opanel-mc/opanel-mcp)，您可以使用AI智能体助手 (如 Claude Code, OpenClaw) 来管理您的服务器
- 开放 API: 您可以通过配置 YTPanel 的开放 API，在服务器官网展示实时服务器状态和数据

### 支持语言

中文（包括简体，繁体，粤语），英语，日语，法语，德语，韩语

## 用法

请阅读[快速开始](https://opanel.cn/docs/quick-start)。

### 多服务器

在 Java 端 YTPanel 的侧边栏顶部打开服务器切换器，选择“管理服务器”，填写其他已安装 YTPanel 的服务端地址和访问密钥即可添加。也可以导入服务器配置 JSON（`{"servers":[{"name":"...","url":"http://...","accessKey":"..."}]}`，或直接导入“导出配置”生成的文件），重复地址会被跳过。导入和导出的文件包含访问密钥，请妥善保管。远程服务端需要使用访问密钥登录，暂不支持仅启用 OIDC 的服务端。通过主面板访问远程扩展页面时，扩展脚本会运行在主面板来源下；请只接入可信服务端，并谨慎安装扩展。

### 使用 AI 智能体开发扩展

如果你想使用 AI 智能体来快速开发一个 YTPanel 扩展，也可以安装使用 YTPanel 提供的 [Agent Skill](https://agentskills.io/home)。

```shell
npx skills add opanel-mc/ytpanel
```

## 截图

|||
|:---:|:---:|
|![仪表盘](./images/preview-dashboard.png)|![监控](./images/preview-monitor.png)|
|**仪表盘**|**监控**|
|![地图](./images/preview-map.png)|![玩家管理](./images/preview-players.png)|
|**地图**|**玩家管理**|
|![背包编辑](./images/preview-inventory.png)|![物品 NBT 编辑](./images/preview-inventory-nbt.png)|
|**背包编辑**|**物品 NBT 编辑**|
|![后台](./images/preview-terminal.png)|![定时任务](./images/preview-tasks.png)|
|**后台**|**定时任务**|
|![插件管理](./images/preview-plugins.png)||
|**插件管理**||

## 扩展

YTPanel 扩展可以在不修改 YTPanel 本体的情况下添加自定义后端 API、面板页面和事件监听来延申 YTPanel 的功能。请阅读[扩展开发指南](https://opanel.cn/docs/extension)以开始开发。

## 贡献

查看[贡献指南](https://opanel.cn/docs/contributing)以了解更多信息。

按平台版本构建、前端环境变量配置及 Pumpkin 独立构建方式见[构建说明](./BUILDING.md)。

## 友情链接

[<img src="./images/friends/rainyun.png" width="300"/>](https://rainyun.com/ytpanel_)

## Star 历史曲线

[![Star History](https://api.star-history.com/chart?repos=opanel-mc/ytpanel&type=date&legend=top-left&sealed_token=WGOOH6Aj_imV2YyQlr8o89vo7neQvl34-NzvZO2xplwkkWLdJM1KCZ79qnoqaXUyXMg-WvSNA70ul2l63dObZdz7Vmp1oXnIe3AJlfjIHe30ioBRtOF0VxdDl61P0clf0I5Ij_YZ4YnYw_MGIIwz4crUiSnfL3c3Rk-3OL1uaMAJ45sfcGNCRolnkqU3)](https://www.star-history.com/?type=date&legend=top-left&repos=opanel-mc%2Fytpanel)

## 许可

[GPL-3.0](./LICENSE)

[Third Party Notices](./ThirdPartyNotices.txt)
