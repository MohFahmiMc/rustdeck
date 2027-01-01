#!/data/data/com.termux/files/usr/bin/bash
f=/storage/emulated/0/Download/rustdeck-backup.tar.gz
[ -f "$f" ] || { echo "No backup found"; exit 1; }
read -rp "Overwrite current files? [y/N] " a
[ "$a" = y ] || exit 0
tar -xzf "$f" --recursive-unlink -C /data/data/com.termux/files && echo "Done. Type exit, then reopen."
