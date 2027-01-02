<div align="center">

<img src="docs/logo.svg" width="128" alt="RustDeck logo">

# RustDeck

### A small, orange Linux terminal for Android. No root needed.

[![Release](https://img.shields.io/github/v/release/MohFahmiMc/rustdeck?color=FF8700&style=for-the-badge)](https://github.com/MohFahmiMc/rustdeck/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/MohFahmiMc/rustdeck/total?color=FF8700&style=for-the-badge)](https://github.com/MohFahmiMc/rustdeck/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=for-the-badge)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20ARM64-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#requirements)

**[Download APK](https://github.com/MohFahmiMc/rustdeck/releases/latest)** · [Features](#features) · [Install](#installation) · [Commands](#commands) · [Plugins](#plugins) · [FAQ](#faq) · [Changelog](CHANGELOG.md)

</div>

---

## Table of contents

- [What is RustDeck?](#what-is-rustdeck)
- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Quick start](#quick-start)
- [Commands](#commands)
- [rustdeck-api](#rustdeck-api)
- [Plugins](#plugins)
- [Customization](#customization)
- [Updating](#updating)
- [How it works](#how-it-works)
- [Building](#building)
- [FAQ](#faq)
- [Privacy and terms](#privacy-and-terms)
- [Credits and license](#credits-and-license)

---

## What is RustDeck?

RustDeck is a terminal app for Android with a Linux environment inside it. The APK stays small: the Linux base system (the Termux bootstrap) is downloaded once on first launch. After that, `pkg` installs whatever you need.

The terminal screen and packages come from the [Termux](https://github.com/termux) project. RustDeck adds its own interface, menus, plugins, Android commands and a small helper tool written in Rust.

> RustDeck is a young personal project and is **not** affiliated with Termux.

---

## Features

### Terminal
- Multiple sessions; swipe a session left to delete it
- Pinch to zoom, and the size is remembered
- Custom extra keys: `CTRL`, `ALT`, `SHIFT`, `F1`–`F12`, arrows and your own text
- Quick commands you can run with one tap
- Share terminal output or save it to Download

### Look
- Themes: **Dark**, **Rust**, **Matrix**, **Dracula**
- 8 accent colors, orange by default
- Any system font, or your own `~/font.ttf`
- Small online/offline indicator above the keys (can be turned off)

### Convenience
- Settings page, plugin manager and achievements
- Export and import your settings
- Asks before downloading an app update
- Notification with wake lock for long-running sessions
- Read-only browser for your original Termux home folder

---

## Requirements

| Item | Requirement |
|---|---|
| Android | 8.0 or newer |
| CPU | 64-bit ARM (`aarch64`) |
| Internet | Required on first launch and for installing packages |
| Storage | About 90 MB after setup, more as you add packages |

---

## Installation

1. Download `rustdeck.apk` from the [latest release](https://github.com/MohFahmiMc/rustdeck/releases/latest).
2. Open it and allow **Install unknown apps** if asked.
3. Open RustDeck while online and wait for the one-time download and setup.

### About the Play Protect warning
Play Protect may warn you or block the install. RustDeck targets an older Android API level (`targetSdk 28`) so that installed packages are allowed to run from the app's private folder. Only install APKs from this repository, and read the code if you are unsure.

---

## Quick start

```bash
pkg update && pkg upgrade        # update packages
pkg install git python nano      # install some tools
rust-setup-storage               # allow shared storage
cd ~/storage/downloads           # go to your Download folder
```

If a mirror fails, `pkg` retries once with the official Termux mirror.

---

## Commands

| Command | What it does |
|---|---|
| `rust-help` | Show RustDeck commands |
| `rust-setup-storage` | Allow and link shared storage |
| `rust-settings` / `rust-setting` | Open Settings |
| `rust-update` | Check for an app update |
| `rust-about` | About RustDeck |
| `rust-toast TEXT` | Show a short message |
| `rustset` | Edit `~/.bashrc` |
| `rustreload` | Reload `~/.bashrc` |
| `connect-termux-origin` | Browse your original Termux home |
| `deck info` | Memory and CPU information |
| `deck size [DIR]` | Largest files and folders |

---

## rustdeck-api

Built into the app, so no extra APK is needed.

| Command | Action |
|---|---|
| `rustdeck-api toast TEXT` | Show a message |
| `rustdeck-api notify TEXT` | Send a notification |
| `rustdeck-api say TEXT` | Text to speech |
| `rustdeck-api share TEXT` | Share text |
| `rustdeck-api open URL` | Open a link (asks first) |
| `rustdeck-api vibrate` | Vibrate |
| `rustdeck-api torch on\|off` | Flashlight |
| `rustdeck-api clip-set TEXT` | Copy to clipboard |
| `rustdeck-api clip-get` | Read the clipboard |
| `rustdeck-api battery` | Battery level |
| `rustdeck-api device` | Device model and Android version |

Short forms also work, for example `rustdeck-torch on` and `rustdeck-battery`.

Camera, location and SMS are not supported.

---

## Plugins

Open the side menu and choose **Plugins** to search, install, edit, update or remove them. The code is shown before you install.

| Plugin | Command | Description |
|---|---|---|
| Error Finder | `rp-errors CMD` | Run a command and explain the first error |
| Python Setup | `rp-python` | Install Python |
| Node.js Setup | `rp-node` | Install Node.js and npm |
| Git Setup | `rp-git` | Install Git and set your name |
| Micro Editor | `rp-micro` | Install and open micro |
| Quick Upgrade | `rp-update` | Update all packages |
| System Info | `rp-info` | Device and disk usage |
| Web Preview | `rp-preview` | Serve the current folder and preview it |
| Backup | `rp-backup` | Save `home` and `usr` to Download |
| Restore | `rp-restore` | Restore the last backup |
| AI Helper | `rp-ai QUESTION` | Ask Claude using your own **paid** API key |

> Test that a restore works before you rely on a backup.

### Writing your own plugin
1. Add `plugins/yourid.sh`.
2. Add an entry to `plugins/index.json`:

```json
{"id": "yourid", "name": "My Plugin", "desc": "What it does", "run": "rp-yourid\n"}
```

The `id` may only contain `a-z`, `0-9` and `-`. No new APK is needed.

---

## Customization

- **Extra keys:** Settings → Customize keys. One line is one row, with a space between keys.
- **Font:** Settings → Font, or place `font.ttf` in your home folder.
- **Colors:** Settings → Theme and Accent color.
- **Move settings:** Export saves `rustdeck-settings.json` to Download; Import reads it back.
- **Background:** set RustDeck's battery mode to **Unrestricted** and turn on the wake lock from the notification.

---

## Updating

When a new release is found, RustDeck asks first. If you accept, the download progress appears in the terminal, then Android asks you to confirm **Install**. This confirmation cannot be skipped. Your files and packages stay, so do not uninstall first.

---

## How it works

```text
┌──────────────────────────────┐
│ RustDeck app (Java)          │  menus, settings, Android commands
├──────────────────────────────┤
│ Termux terminal-view         │  the terminal screen
├──────────────────────────────┤
│ proot                        │  maps the app folder to Termux paths
├──────────────────────────────┤
│ Termux bootstrap and pkg     │  bash, apt, nano and your packages
└──────────────────────────────┘
```

### Repository layout

```text
android/    Android app
plugins/    Plugin scripts and index.json
tool/       deck helper (Rust), shipped in the app
core/       Experimental Rust terminal core, not used by the app yet
docs/       Logo
boot.sh     Prepares proot, the bootstrap and deck during the build
apk.sh      Push, build on GitHub Actions and download the APK
```

---

## Building

1. Fork the repository.
2. In **Settings → Secrets and variables → Actions**, add `KEY_B64` (your signing keystore in Base64, PKCS12, alias `deck`) and `KEY_PASS`.
3. Run the **Release** workflow from the Actions tab.

The app has the repository address in its source code, so change it in a fork.

From Termux, with `gh` signed in:

```bash
bash apk.sh "your message"
```

Never commit your keystore or password.

---

## FAQ

**Is this the same as Termux?**
No. It uses Termux components and packages, but it is a separate app. Termux is more mature and faster.

**Why can packages be slower?**
They run through `proot`, which adds overhead.

**Do I have root?**
No. Docker, systemd and kernel modules do not work.

**Can RustDeck use packages installed in Termux?**
No. Android keeps app data private. `connect-termux-origin` only shows the Termux home folder, read-only.

**Why did my session stop in the background?**
Android or your phone's battery saver can still stop apps. See [Customization](#customization).

**`pkg` fails. What now?**
Check your connection, then run `pkg update` or `termux-change-repo`.

---

## Privacy and terms

RustDeck has no ads and no analytics. It contacts GitHub for updates and the first download, and package mirrors when you use `pkg`. The AI Helper sends your question to Anthropic using your key, which is stored in your private app folder.

The software is provided as is, without warranty. The full texts are in the app under Settings.

---

## Credits and license

- [Termux](https://github.com/termux): terminal view, bootstrap and packages
- [proot](https://github.com/termux/proot)
- AndroidX

Licensed under the [GNU GPL v3.0](LICENSE).

<div align="center">

© 2027 RustDeck

Found a bug? [Open an issue](https://github.com/MohFahmiMc/rustdeck/issues).

</div>
