# 🦀 RustDeck

A lightweight Termux companion shell written in Rust, by [MohFahmiMc](https://github.com/MohFahmiMc).

## Features
- Real bash: pipes, history, Tab completion
- Colored prompt with git branch
- `deck` commands for phone features
- Built on GitHub Actions, no local Rust needed

## Requirements
Termux on a 64-bit (aarch64) phone. Phone features also need the Termux:API app and `pkg install termux-api`.

## Install
```bash
gh run download -R MohFahmiMc/rustdeck -n rustdeck -D ~/deck-dl
install -m 755 ~/deck-dl/rustdeck $PREFIX/bin/rustdeck
```

## Usage
Run `rustdeck`, then `deck help`.
