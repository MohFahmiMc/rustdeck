#!/data/data/com.termux/files/usr/bin/bash
command -v python >/dev/null || pkg install -y python
python -m http.server 8080 -b 127.0.0.1 &
sleep 1
printf '\033]0;\007\033]0;rust:preview\007'
echo "Press Ctrl+C to stop the server"
wait
