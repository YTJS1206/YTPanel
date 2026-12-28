<div align="center">

<img src="./images/brand.svg" width="300"/>

<br>
<br>

[![CI](https://img.shields.io/github/actions/workflow/status/YTJS1206/YTPanel/ci.yml)](https://github.com/YTJS1206/YTPanel/actions/workflows/ci.yml)
[![LICENSE](https://img.shields.io/badge/license-GPL_3.0-blue.svg "LICENSE")](./LICENSE)
[![Discord](https://img.shields.io/discord/1498964171331604572?logo=discord&logoColor=fff&color=5865f2&label=discord)](https://discord.gg/agFxufTMqC)
[![Stars](https://img.shields.io/github/stars/YTJS1206/YTPanel.svg?label=Stars)](https://github.com/YTJS1206/YTPanel/stargazers)

> YTPanel

English | [中文](README-zh.md)

</div>

## Description

YTPanel is a management panel for Minecraft server administrators, and it comes as a server-side plugin that can be run on Paper, Leaves, Folia, Fabric, Forge, NeoForge and even Pumpkin servers. With the web panel, you can manage your server in a more reliable, intuitive and simple way!

### Features

The features of YTPanel include:

- Dashboard that provides a comprehensive overview of the server
- Multi-server management: add, import, and switch between servers running YTPanel from one hub panel (the hub must run on the Java side, and remote servers must allow access key login; OIDC-only servers are not supported yet)
- Saves manager that helps you easily upload, download, delete or enable your saves through a simple interface.
- Players manager that helps you manage players, banned players and whitelist, and perform actions like kick, ban or changing permissions.
- Gamerules editor that assists you to toggle gamerules without entering any command.
- Plugin manager that allows you to enable / disable plugins or mods and view detailed plugin information.
- Server terminal that can directly send messages or execute commands from the web panel.
- Builtin real-time map viewer.
- Server logs manager and viewer.
- MCP Server: You can use your AI agent (e.g. Claude Code, OpenClaw) to manage your server via [YTPanel MCP](https://github.com/YTJS1206/YTPanel-MCP).
- Open API: You can configure YTPanel Open API to show real-time server status and statistics on the official website of your server.

### Supported Languages

Chinese (including Simplified, Traditional, Cantonese), English, Japanese, French, German, Korean

## Usage

Read the [Quick Start](https://github.com/YTJS1206/YTPanel) to get started.

### Multi-server

Open the server switcher at the top of the sidebar of a Java-based YTPanel panel, then choose "Manage servers" and enter the address and access key of another server running YTPanel. You can also import a server configuration JSON (`{"servers":[{"name":"...","url":"http://...","accessKey":"..."}]}`, or the file produced by "Export configuration"); duplicate addresses are skipped. Imported and exported files contain access keys, so keep them safe. Remote servers must allow access key login; OIDC-only servers are not supported yet. When extension pages from a remote server are opened through the hub, their scripts run under the hub's origin, so only connect trusted servers and install extensions carefully.

## Screenshots

|||
|:---:|:---:|
|![Dashboard](./images/preview-dashboard.png)|![Monitor](./images/preview-monitor.png)|
|**Dashboard**|**Monitor**|
|![Map](./images/preview-map.png)|![Players Manager](./images/preview-players.png)|
|**Map**|**Players Manager**|
|![Inventory Editor](./images/preview-inventory.png)|![Item NBT Editor](./images/preview-inventory-nbt.png)|
|**Inventory Editor**|**Item NBT Editor**|
|![Terminal](./images/preview-terminal.png)|![Scheduled Tasks](./images/preview-tasks.png)|
|**Terminal**|**Scheduled Tasks**|
|![Plugin Manager](./images/preview-plugins.png)||
|**Plugin Manager**||

## Extensions

YTPanel extensions can extend YTPanel without modifying its core by adding custom backend APIs, panel pages, and event listeners. Read the [Extension Development Guide](https://github.com/YTJS1206/YTPanel/blob/main/.agents/skills/ytpanel-extension-dev/SKILL.md) to get started.

### Develop with AI Agents

If you want to use an AI agent to quickly develop an YTPanel extension, you can install the [Agent Skill](https://agentskills.io/home) provided by YTPanel.

```shell
npx skills add YTJS1206/YTPanel
```

## Contributing

See [Contributing Guidelines](https://github.com/YTJS1206/YTPanel/blob/main/CONTRIBUTING.md) for more information.

See [Building YTPanel](./BUILDING.md) for target-specific Gradle builds, frontend
environment variables, and standalone Pumpkin builds.

## Friend Links

[<img src="./images/friends/rainyun.png" width="300"/>](https://rainyun.com/ytpanel_)

## Attribution

This repository is based on the upstream [YTPanel](https://github.com/opanel-mc/ytpanel) project by the YTPanel Project, licensed under GPL-3.0. Original copyright and license notices are retained. Multi-server support and other changes in this fork are maintained here.

## License

[GPL-3.0](./LICENSE)

[Third Party Notices](./ThirdPartyNotices.txt)
