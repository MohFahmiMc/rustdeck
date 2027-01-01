cd "$HOME"
mkdir -p tmp lib
export TMPDIR="$HOME/tmp"
B=$HOME/tx
T=/data/data/com.termux/files
if [ ! -f .tx ]; then
  echo 'Installing...'
  mkdir -p $B/files/usr $B/files/home/storage
  /system/bin/tar -xzf bootstrap.bin -C $B/files/usr || exit 1
  mkdir -p $B/files/usr/tmp
  echo 'Welcome to RustDeck!' > $B/files/usr/etc/motd
  echo "PS1='\[\e[1;32m\]\w \$\[\e[0m\] '" > $B/files/home/.bashrc
  ln -s /storage/emulated/0 $B/files/home/storage/shared
  ln -s /storage/emulated/0/Download $B/files/home/storage/downloads
  FIRST=1
  touch .tx
fi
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
  s=$(cd $B/files/usr && find etc -name '*second-stage.sh' | head -n 1)
  [ -n "$s" ] && run $T/usr/bin/bash $T/usr/$s
fi
run $T/usr/bin/login
