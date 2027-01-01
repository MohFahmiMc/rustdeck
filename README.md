<div align="center">

<img src="docs/logo.svg" width="120" alt="RustDeck logo">

# RustDeck

**An orange little terminal with a Linux environment for Android. No root.**

[![Release](https://img.shields.io/github/v/release/MohFahmiMc/rustdeck)](https://github.com/MohFahmiMc/rustdeck/releases/latest)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)

[Download](https://github.com/MohFahmiMc/rustdeck/releases/latest) · [Changelog](CHANGELOG.md) · [Report a bug](https://github.com/MohFahmiMc/rustdeck/issues)

</div>

## What is RustDeck?
RustDeck is a terminal app for Android. The APK is small; the Linux base system (from Termux) is downloaded once on first launch, then `pkg` installs what you need.

## Features
### Terminal
- Multiple sessions, pinch to zoom
- Extra keys (CTRL, ALT, SHIFT, F1-F12 and more), fully customizable
- Themes: Rust, Classic, Matrix, Dracula
- Quick commands, and share or save terminal output

### Plugins
Search, install, edit, update and remove plugins: error finder, web preview, backup and restore, AI helper (needs your own paid API key), and setup helpers for Python, Node.js and Git.

### Comfort
- Updates download inside the app; your packages stay
- Notification with wake lock for background sessions
- Read-only browser for your original Termux home folder

## Install
1. Download `rustdeck.apk` from [Releases](https://github.com/MohFahmiMc/rustdeck/releases/latest).
2. Allow installation. Play Protect may warn because the app targets an older Android version, which is needed to run packages.
3. Open it with an internet connection.

Requires Android 8+ and a 64-bit ARM device.

## Quick start
```bash
pkg update && pkg upgrade
pkg install git python
rust-setup-storage
```

## Commands
| Command | What it does |
|---|---|
| `rust-help` | List commands |
| `rust-setup-storage` | Allow and link shared storage |
| `rust-update` | Check for updates |
| `rust-settings` | Open Settings |
| `rust-about` | About the app |
| `rust-toast TEXT` | Show a message |
| `connect-termux-origin` | Browse original Termux home |
| `deck info` | Device information |
| `deck size [DIR]` | Largest files and folders |

## Limitations
Packages run through `proot`, so they are slower than native. There is no real root, Docker or systemd, and Termux:API is not supported. Android may still stop background apps.

## Build
Run the **Release** workflow with the `KEY_B64` and `KEY_PASS` secrets.

## Credits and license
[Termux](https://github.com/termux) and [proot](https://github.com/termux/proot). Licensed under [GPL-3.0](LICENSE).
