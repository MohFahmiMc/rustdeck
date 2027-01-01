<div align="center">

<img src="docs/logo.svg" width="120" alt="RustDeck logo">

# RustDeck

**An orange little terminal with a Linux environment for Android. No root.**

[![Release](https://img.shields.io/github/v/release/MohFahmiMc/rustdeck?color=FF8700&style=for-the-badge)](https://github.com/MohFahmiMc/rustdeck/releases/latest)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=for-the-badge)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(ARM64)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/MohFahmiMc/rustdeck/releases/latest)

[![Build CI](https://img.shields.io/github/actions/workflow/status/MohFahmiMc/rustdeck/ci.yml?label=Build&style=flat-square)](https://github.com/MohFahmiMc/rustdeck/actions/workflows/ci.yml)
[![Core CI](https://img.shields.io/github/actions/workflow/status/MohFahmiMc/rustdeck/core.yml?label=Core&style=flat-square)](https://github.com/MohFahmiMc/rustdeck/actions/workflows/core.yml)
![Rust](https://img.shields.io/badge/Rust-2021-DEA584?style=flat-square&logo=rust&logoColor=black)
![Bash](https://img.shields.io/badge/Bash-Plugins-4EAA25?style=flat-square&logo=gnubash&logoColor=white)
![Android NDK](https://img.shields.io/badge/Android-NDK%20%2F%20XML-3DDC84?style=flat-square&logo=android&logoColor=white)

[Download](https://github.com/MohFahmiMc/rustdeck/releases/latest) · [Features](#features) · [Plugins](#built-in-plugins) · [Commands](#commands) · [Architecture](#architecture) · [Changelog](CHANGELOG.md) · [Report a bug](https://github.com/MohFahmiMc/rustdeck/issues)

</div>

---

## Table of Contents

- [What is RustDeck?](#what-is-rustdeck)
- [Features](#features)
- [Built-in Plugins](#built-in-plugins)
- [Requirements & Installation](#requirements--installation)
- [Quick Start](#quick-start)
- [Commands](#commands)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Building & Development](#building--development)
- [Limitations & Troubleshooting](#limitations--troubleshooting)
- [Credits & License](#credits--license)

---

## What is RustDeck?

**RustDeck** is a lightweight, fast terminal app with a full Linux userland for Android — no root required.

The APK stays small by design: on first launch, RustDeck downloads the Termux Linux base system once, and from there you can install packages on demand using `pkg`. Under the hood, its core terminal emulation, native library, and `deck` CLI utilities are written in **Rust** and compiled with aggressive size optimizations (`opt-level = "z"`, LTO, stripped binaries) specifically for 64-bit ARM (`aarch64`) Android devices.

---

## Features

### Terminal
- **Multi-session support** — Open and switch between multiple terminal sessions seamlessly.
- **Pinch to zoom** — Adjust terminal font size smoothly on the fly.
- **Customizable extra keys** — Full row of hardware-like keys (`CTRL`, `ALT`, `SHIFT`, `F1–F12`, arrows, and more) tailored to your workflow.
- **Built-in themes** — Switch between **Rust**, **Classic**, **Matrix**, and **Dracula**.
- **Quick commands & output sharing** — Run frequent snippets quickly and share or save terminal output directly.

### Plugin Ecosystem
- **Built-in plugin manager** — Search, install, edit, update, and remove Bash plugins right from the app.
- **Ready-to-use developer helpers** — Includes one-tap installers for Python, Node.js, Git, and Micro, plus error diagnostics, local web preview, full backup/restore, and an AI CLI helper.

### Comfort & Integration
- **In-app updates** — Download and apply updates directly inside RustDeck without wiping your installed packages.
- **Background wake lock** — Persistent notification with wake lock to help keep long-running sessions alive.
- **Original Termux access** — Read-only browser for your original Termux home directory via `connect-termux-origin`.
- **Localhost web preview** — Built-in Android network security config permits local cleartext traffic (`localhost` and `127.0.0.1`) for instant web development previews.

---

## Built-in Plugins

All plugins live in [`plugins/`](plugins/) and can be managed directly through RustDeck:

| Plugin | Script | Description |
| :--- | :--- | :--- |
| **AI Helper** (`rp-ai`) | `ai.sh` | Ask questions from the terminal via the Anthropic API (`claude-haiku-5-5`). Requires your own paid API key, stored with `umask 077` at `~/.config/rustdeck/anthropic.key`. |
| **Web Preview** | `preview.sh` | Starts a local Python HTTP server on `127.0.0.1:8080` and emits the `rust:preview` OSC title signal. |
| **Error Finder** (`rp-errors`) | `errors.sh` | Runs a command, captures stderr/stdout, highlights the first error line, suggests Termux fixes (`pkg search`, `chmod +x`, storage setup), and generates a DuckDuckGo search link. |
| **Backup** | `backup.sh` | Compresses Termux `home` and `usr` (excluding `.cache` and `~/.config/rustdeck`) into `/storage/emulated/0/Download/rustdeck-backup.tar.gz`. |
| **Restore** | `restore.sh` | Restores `rustdeck-backup.tar.gz` from Downloads with an interactive overwrite confirmation prompt. |
| **System Info** | `info.sh` | Runs `deck info` and displays disk usage for `$PREFIX` and `$HOME`. |
| **Git Setup** | `git.sh` | Installs `git` and interactively configures global `user.name` and `user.email`. |
| **Python Setup** | `python.sh` | Installs `python` and prints the installed version. |
| **Node.js Setup** | `node.sh` | Installs `nodejs` and verifies both `node` and `npm` versions. |
| **Micro Editor** | `micro.sh` | Installs the `micro` terminal text editor if missing and launches it immediately. |
| **System Update** | `update.sh` | Runs `pkg update -y && pkg upgrade -y` in one step. |

---

## Requirements & Installation

### Requirements
- **Android 8.0 (Oreo)** or higher
- **64-bit ARM (`aarch64`)** device
- Active internet connection on first launch (to download the Linux base system)

### Steps
1. Download `rustdeck.apk` from [Releases](https://github.com/MohFahmiMc/rustdeck/releases/latest).
2. Enable **Install unknown apps** if prompted and install the APK.
   > **Note on Play Protect:** Google Play Protect may display a warning because RustDeck targets an older Android API level. This is intentional and required so Android allows executing binaries inside the app's private data directory.
3. Open RustDeck with an internet connection and wait for the one-time bootstrap to complete.

---

## Quick Start

After the first launch finishes, update your packages and set up shared storage:

```bash
pkg update && pkg upgrade
pkg install git python
rust-setup-storage
```

Check your device and storage breakdown:

```bash
deck info
deck size ~
```

Preview a local HTML project:

```bash
# Runs a local server at [http://127.0.0.1:8080](http://127.0.0.1:8080)
bash plugins/preview.sh
```

---

## Commands

| Command | What it does |
| :--- | :--- |
| `rust-help` | List all available RustDeck commands |
| `rust-setup-storage` | Grant storage permission and symlink shared Android storage |
| `rust-update` | Check for and download app updates |
| `rust-settings` | Open RustDeck settings |
| `rust-about` | Show app version and info |
| `rust-toast TEXT` | Display an Android toast notification from the shell |
| `connect-termux-origin` | Browse your original Termux home folder (read-only) |
| `deck info` | Display device and environment information |
| `deck size [DIR]` | Find the largest files and folders in a directory |

---

## Architecture

RustDeck is organized into modular Rust crates, an Android shell, and Bash plugins:

```text
rustdeck/
├── Cargo.toml                  # Root RustDeck binary crate (v0.4.0)
├── core/
│   └── Cargo.toml              # deck-core (v0.1.0) — VT100 terminal emulation & libc bindings
├── native/
│   └── Cargo.toml              # rustdeck (v0.2.0) — cdylib native bridge for Android
├── tool/
│   └── Cargo.toml              # deck (v1.0.0) — lightweight CLI utility (info, size)
├── android/
│   ├── gradle.properties       # AndroidX configuration
│   └── app/src/main/res/
│       ├── drawable/icon.xml   # Adaptive vector app icon
│       └── xml/net.xml         # Localhost cleartext network security config
├── plugins/                    # 11 built-in Termux Bash plugins
├── update.sh                   # Dev script: push, trigger ci.yml, install binary to $PREFIX/bin
├── apk.sh                      # Dev script: push, trigger apk.yml, download APK to Downloads
└── .github/workflows/
    ├── ci.yml                  # Cross-compile rustdeck (aarch64-linux-android, API 24)
    └── core.yml                # Run cargo test & build deck-core (aarch64-linux-android, API 26)
```

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Core & CLI** | Rust (Edition 2021), `vt100` (`0.15`), `libc` (`0.2`) |
| **Release Optimization** | `opt-level = "z"`, `lto = true`, `strip = true`, `panic = "abort"` |
| **Android Layer** | Android NDK (`aarch64-linux-android-clang`), AndroidX, XML Vector Drawables |
| **Plugins & Scripting** | Bash, `curl`, `jq`, `tar`, Python `http.server`, Termux `pkg` |
| **CI/CD & Tooling** | GitHub Actions, GitHub CLI (`gh`) |

---

## Building & Development

### Signed Release APK (GitHub Actions)
1. Fork this repository.
2. Add the following repository secrets in **Settings → Secrets and variables → Actions**:
   - `KEY_B64` — Base64-encoded Android signing keystore.
   - `KEY_PASS` — Keystore / key password.
3. Run the **Release** workflow manually from the **Actions** tab.

### CI Workflows
- **Build (`ci.yml`)** — Cross-compiles the root `rustdeck` binary for `aarch64-linux-android` (NDK API 24) and uploads it as an artifact.
- **Core (`core.yml`)** — Runs unit tests (`cargo test`) and cross-compiles `deck-core` for `aarch64-linux-android` (NDK API 26).

### Automated Dev Scripts (from Termux / RustDeck)
With `gh` authenticated (`gh auth login`), you can push, build on GitHub Actions, and pull the result in one command:

```bash
# Build & install the latest rustdeck binary to $PREFIX/bin/rustdeck
bash update.sh "your commit message"

# Build & download the latest rustdeck.apk to ~/storage/downloads/rustdeck.apk
bash apk.sh "release message"
```

### Local Core Tests
```bash
cargo test --manifest-path core/Cargo.toml
```

---

## Limitations & Troubleshooting

- **Performance (`proot`):** Packages run inside `proot`, which adds syscall overhead and is slower than native Linux execution.
- **No root / containers:** There is no real root access, no Docker, and no `systemd`.
- **No Termux:API:** `Termux:API` add-on commands are not supported.
- **Background process limits:** Even with wake lock enabled, aggressive OEM battery optimizers or Android's Phantom Process Killer may terminate background sessions. Exclude RustDeck from battery optimization in Android Settings for best results.
- **Backup fails:** Run `rust-setup-storage` first so RustDeck has permission to write to `/storage/emulated/0/Download/`.

---

## Credits & License

Built on top of the incredible work by [Termux](https://github.com/termux) and [proot](https://github.com/termux/proot).

Created by [MohFahmiMc](https://github.com/MohFahmiMc). Licensed under the **GNU General Public License v3.0** — see [LICENSE](LICENSE) for details.
