<div align="center">

<img src="docs/logo.svg" width="120" alt="RustDeck logo">

# RustDeck

**A small download, a full Linux terminal for Android. No root.**

[![Release](https://img.shields.io/github/v/release/MohFahmiMc/rustdeck)](https://github.com/MohFahmiMc/rustdeck/releases/latest)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)

[Download](https://github.com/MohFahmiMc/rustdeck/releases/latest) · [Changelog](CHANGELOG.md) · [Report a bug](https://github.com/MohFahmiMc/rustdeck/issues)

</div>

## Why RustDeck
- **Tiny APK.** Linux is downloaded once on first launch.
- **Familiar.** `pkg`, `apt`, `bash` and `nano` from the Termux bootstrap.
- **Self-updating.** New releases download inside the terminal. Your packages stay.

## Features
| Area | What you get |
|---|---|
| Terminal | Multiple sessions, pinch to zoom, custom extra keys (F1-F12) |
| Look | Themes and fonts |
| Plugins | Error finder, web preview, backup and restore, AI helper |
| Tools | Quick commands, share or save output |
| Background | Ongoing notification and wake lock |

## Install
1. Download `rustdeck.apk` from [Releases](https://github.com/MohFahmiMc/rustdeck/releases/latest).
2. Allow installation. Play Protect may warn because the app targets an older Android version, which is needed to run packages.
3. Open it with an internet connection.

Requires Android 8+ and a 64-bit ARM device.

## Quick start
```bash
pkg update && pkg upgrade
pkg install git python
termux-setup-storage
```

## Reach your original Termux
In Termux: `pkg install openssh && passwd && sshd && termux-wake-lock`
In RustDeck: `connect -termux-origin`

Files stay in Termux. Termux must keep running in the background.

## Limitations
Runs through `proot` (slower than native), with no real root, Docker or systemd. Termux:API is not supported. Android may still stop background apps.

## Build
Run the **Release** workflow with the `KEY_B64` and `KEY_PASS` secrets.

## Credits and license
[Termux](https://github.com/termux) and [proot](https://github.com/termux/proot). Licensed under [GPL-3.0](LICENSE).
