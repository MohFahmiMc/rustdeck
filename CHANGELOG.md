## Orange theme

- Rust orange is the default
- Themes now recolor the terminal, keys and menus

## Cleaner menu and auto update

- Sessions separated from menu, no emoji
- Setup and updates shown in the terminal
- `connect -termux-origin` over SSH
- Automatic cleanup, brighter prompt

## Termux browser

- `connect-termux-origin` opens a read-only Termux browser

## Plugins and in-app update

- Plugin manager: search, install, customize, uninstall
- Update RustDeck from inside the app

## Settings, Rust tools and polish

### Added
- Full Settings page with About, developer and repository links
- `deck info` and `deck size`, a small tool written in Rust
- `termux-setup-storage` command
- New first-run setup screen with progress steps
- Logo, README and GPL-3.0 license

### Changed
- Storage permission is no longer requested on first launch
- Termux-style welcome message
- Dark green prompt

## Earlier development
- Termux bootstrap with `pkg`, `apt` and `bash`
- Multiple sessions, extra keys, pinch to zoom
- Signed releases and in-app update check
