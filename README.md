<div align="center">

<img src="docs/logo.svg" width="120" alt="RustDeck logo">

# RustDeck

**A lightweight terminal and Linux environment for Android. No root needed.**

[![Release](https://img.shields.io/github/v/release/MohFahmiMc/rustdeck)](https://github.com/MohFahmiMc/rustdeck/releases/latest)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)

[Download](https://github.com/MohFahmiMc/rustdeck/releases/latest) · [Changelog](CHANGELOG.md) · [Issues](https://github.com/MohFahmiMc/rustdeck/issues)

</div>

## Features
- Termux bootstrap: `bash`, `pkg`, `apt`, `nano`
- Multiple sessions (long-press a session to close it)
- Extra keys row and pinch to zoom
- Settings page and update check
- Small Rust helper tool

## Requirements
Android 8 or newer on a 64-bit ARM device. Internet is needed to install packages.

## Installation
1. Download `rustdeck.apk` from [Releases](https://github.com/MohFahmiMc/rustdeck/releases/latest).
2. Open the file and allow installation.
3. Play Protect may warn because the app targets an older Android version, which is needed to run installed packages. Only install APKs from this repository.

## Quick start
```bash
pkg update && pkg upgrade
pkg install git python
termux-setup-storage
```

## Commands
| Command | Description |
|---|---|
| `deck info` | Device information |
| `deck size [DIR]` | Largest files and folders |
| `termux-setup-storage` | Link and allow shared storage |
| `rust-settings` | Open Settings |
| `rust-update` | Check for updates |
| `rust-toast TEXT` | Show a message |
| `rust-help` | List commands |

## Limitations
- Runs through `proot`, so some programs are slower
- No real root, Docker or systemd
- Termux:API commands are not supported

## Building
Run the **Release** workflow with the `KEY_B64` and `KEY_PASS` repository secrets.

## Credits
[Termux](https://github.com/termux) (terminal view, bootstrap, packages) and [proot](https://github.com/termux/proot).

## License
[GPL-3.0](LICENSE) © MohFahmiMc
