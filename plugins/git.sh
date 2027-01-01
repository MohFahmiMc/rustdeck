#!/data/data/com.termux/files/usr/bin/bash
pkg install -y git
read -rp 'Name: ' n; read -rp 'Email: ' e
git config --global user.name "$n"; git config --global user.email "$e"
