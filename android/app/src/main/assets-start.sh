cd "$HOME"
mkdir -p "$HOME/tmp"
export TMPDIR="$HOME/tmp"
D=$HOME/alpine
if [ ! -f .ready2 ]; then
  echo 'Installing Linux...'
  mkdir -p $D && /system/bin/tar -xzf alpine.bin -C $D || exit 1
  printf 'nameserver 1.1.1.1\nnameserver 8.8.8.8\n' > $D/etc/resolv.conf
  mkdir -p $D/sdcard $D/root $D/usr/local/bin
  ln -sf /sdcard $D/root/storage
  cat > $D/etc/profile.d/deck.sh <<'P'
PS1='\[\e[1;32m\]\w $\[\e[0m\] '
alias ll='ls -la'
command -v nano >/dev/null || apk add -q -U nano
P
  cat > $D/usr/local/bin/pkg <<'P'
#!/bin/sh
c=$1; [ $# -gt 0 ] && shift
case $c in
  install) apk add -U "$@" ;;
  uninstall) apk del "$@" ;;
  update) apk update ;;
  upgrade) apk upgrade -U ;;
  search) apk search "$@" ;;
  list-installed) apk info ;;
  *) apk $c "$@" ;;
esac
P
  chmod 755 $D/usr/local/bin/pkg
  touch .ready2
fi
mkdir -p tmp lib
ln -sf $LIB/libtalloc.so lib/libtalloc.so.2
export PROOT_TMP_DIR=$HOME/tmp PROOT_LOADER=$LIB/libloader.so
export LD_LIBRARY_PATH=$HOME/lib:$LIB
exec $LIB/libproot.so --link2symlink -0 -r $D \
  -b /dev -b /proc -b /sys -b /storage/emulated/0:/sdcard -w /root \
  /usr/bin/env -i HOME=/root TERM=xterm-256color LANG=C.UTF-8 \
  PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin \
  /bin/sh -l
