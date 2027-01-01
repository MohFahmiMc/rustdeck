#!/data/data/com.termux/files/usr/bin/bash
f=/storage/emulated/0/Download/rustdeck-backup.tar.gz
cd /data/data/com.termux/files || exit 1
tar -czf "$f.part" --exclude=home/.cache --exclude=home/.config/rustdeck home usr
s=$?
[ $s -le 1 ] && mv "$f.part" "$f" && echo "Saved: $f" || echo "Backup failed. Run termux-setup-storage first."
