cd "$HOME"
mkdir -p tmp lib
export TMPDIR="$HOME/tmp"
B=$HOME/tx
T=/data/data/com.termux/files
U=$B/files/usr
if [ ! -f .tx ]; then
  echo 'Installing...'
  mkdir -p $U $B/files/home/storage
  /system/bin/tar -xzf bootstrap.bin -C $U || exit 1
  mkdir -p $U/tmp
  echo "PS1='\[\e[1;32m\]\w \$\[\e[0m\] '" > $B/files/home/.bashrc
  ln -s /storage/emulated/0 $B/files/home/storage/shared
  ln -s /storage/emulated/0/Download $B/files/home/storage/downloads
  FIRST=1
  touch .tx
  rm bootstrap.bin
fi
echo 'Welcome to RustDeck! Type rust-help' > $U/etc/motd

H="#!$T/usr/bin/sh"
for c in storage settings update about; do
  printf '%s\nprintf "\\033]0;\\007\\033]0;rust:%s\\007"\n' "$H" "$c" > $U/bin/rust-$c
done
printf '%s\n' "$H" > $U/bin/rust-toast
cat >> $U/bin/rust-toast <<'P'
printf '\033]0;\007\033]0;rust:toast:%s\007' "$*"
P
printf '%s\necho "rust-storage  rust-settings  rust-update  rust-about  rust-toast TEXT"\n' "$H" > $U/bin/rust-help
chmod 700 $U/bin/rust-*

ln -sf $LIB/libtalloc.so lib/libtalloc.so.2
export PROOT_TMP_DIR=$HOME/tmp PROOT_LOADER=$LIB/libloader.so
export LD_LIBRARY_PATH=$HOME/lib:$LIB
run() {
  $LIB/libproot.so --link2symlink -b $B:/data/data/com.termux -w $T/home \
    /system/bin/env -i HOME=$T/home PREFIX=$T/usr TMPDIR=$T/usr/tmp \
    PATH=$T/usr/bin TERM=xterm-256color LANG=en_US.UTF-8 \
    ANDROID_ROOT=/system ANDROID_DATA=/data "$@"
}
if [ "$FIRST" = 1 ]; then
  s=$(cd $U && find etc -name '*second-stage.sh' | head -n 1)
  [ -n "$s" ] && run $T/usr/bin/bash $T/usr/$s
fi
run $T/usr/bin/login
