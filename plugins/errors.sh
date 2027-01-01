#!/data/data/com.termux/files/usr/bin/bash
[ $# -eq 0 ] && { echo "Usage: rp-errors COMMAND"; exit 1; }
log=$TMPDIR/rp-errors.log
"$@" 2>&1 | tee "$log"
line=$(grep -iE 'error|not found|denied|failed' "$log" | head -n 1)
[ -z "$line" ] && { echo "No errors found."; exit 0; }
echo; echo "Problem: $line"
case $line in
  *"not found"*) echo "Try: pkg search $1" ;;
  *[Dd]enied*) echo "Try: termux-setup-storage or chmod +x" ;;
esac
echo "Search: https://duckduckgo.com/?q=${line// /+}"
