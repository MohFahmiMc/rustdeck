cd "$HOME"
mkdir -p tmp lib
export TMPDIR="$HOME/tmp"
B=$HOME/tx
T=/data/data/com.termux/files
U=$B/files/usr
step() { printf '  \033[38;5;208m[%s/3]\033[0m %s\n' "$1" "$2"; }

if [ ! -f .tx ]; then
  printf '\n  Downloading Linux\n\n'
  while [ ! -f bootstrap.bin ]; do
    p=$(cat progress 2>/dev/null)
    if [ "$p" = fail ]; then
      printf '\nDownload failed. Check internet, then reopen.\n'; read x; exit 1
    fi
    bar=; i=0
    while [ $i -lt 20 ]; do
      if [ $i -lt $(( ${p:-0} / 5 )) ]; then bar="$bar█"; else bar="$bar░"; fi
      i=$((i+1))
    done
    printf '\r  \033[38;5;40m%s\033[0m %3s%% ' "$bar" "${p:-0}"
    sleep 0.5
  done
fi

if [ ! -f .tx ]; then
  printf '\033[2J\033[H\n\033[1;38;5;208m  RustDeck\033[0m\n  Setting up Linux, please wait...\n\n'
  mkdir -p $U $B/files/home
  step 1 'Extracting base system'
  /system/bin/tar -xzf bootstrap.bin -C $U &
  pid=$!
  while kill -0 $pid 2>/dev/null; do
    for c in '|' '/' '-' '\'; do printf '\r        %s ' "$c"; sleep 0.15; done
  done
  wait $pid || { echo 'Extract failed'; sleep 30; exit 1; }
  printf '\r'
  mkdir -p $U/tmp
  FIRST=1
  touch .tx
  rm bootstrap.bin
fi

grep -q '38;5;40' $B/files/home/.bashrc 2>/dev/null ||
  echo "PS1='\[\e[38;5;40m\]\w \$\[\e[0m\] '" >> $B/files/home/.bashrc

if [ "$(cat .ver 2>/dev/null)" != "$VER $LIB" ]; then
cat > $U/etc/motd <<'M'

[38;5;208m  ██▄
    ▀██▄
    ▄██▀
  ██▀   ▄▄▄▄▄▄
  R U S T D E C K[0m

Welcome to RustDeck!

Working with packages:

 - Search:   pkg search <query>
 - Install:  pkg install <package>
 - Upgrade:  pkg upgrade

Storage:  rust-setup-storage
Tools:    deck, rust-help

M

H="#!$T/usr/bin/sh"
for c in storage settings update about; do
  printf '%s\nprintf "\\033]0;\\007\\033]0;rust:%s\\007"\n' "$H" "$c" > $U/bin/rust-$c
done
printf '%s\n' "$H" > $U/bin/rust-toast
cat >> $U/bin/rust-toast <<'P'
printf '\033]0;\007\033]0;rust:toast:%s\007' "$*"
P
printf '%s\necho "rust-storage rust-settings rust-update rust-about rust-toast deck"\n' "$H" > $U/bin/rust-help
printf '%s\n' "$H" > $U/bin/rust-setup-storage
cat >> $U/bin/rust-setup-storage <<'P'
mkdir -p "$HOME/storage"
for l in shared: downloads:/Download dcim:/DCIM music:/Music; do
  ln -sfn "/storage/emulated/0${l#*:}" "$HOME/storage/${l%%:*}"
done
rust-storage
P
chmod 700 $U/bin/rust-* $U/bin/rust-setup-storage
ln -sf $LIB/libdeck.so $U/bin/deck

rm -f $U/bin/termux-setup-storage
echo "$VER $LIB" > .ver
fi

mkdir -p $B/cache/apt/archives/partial
grep -q rustreload $B/files/home/.bashrc 2>/dev/null || cat >> $B/files/home/.bashrc <<'R'
alias rustreload='source ~/.bashrc'
alias rustset='nano ~/.bashrc'
alias rust-setting='rust-settings'
R
rm -f $U/bin/termux-toast $U/bin/termux-vibrate $U/bin/termux-torch $U/bin/termux-clipboard-set
cat > $U/bin/rustdeck-api <<'API'
#!/data/data/com.termux/files/usr/bin/sh
o=@OUT@
c=$1; [ $# -gt 0 ] && shift
case $c in
  toast|vibrate|torch|clip-set|clip-get|battery|device|notify|share|open|say) ;;
  *) echo "rustdeck-api toast|notify|say|share|clip-set TEXT"
     echo "rustdeck-api torch on|off, open URL, vibrate, battery, device, clip-get"; exit 1 ;;
esac
rm -f "$o"
printf '\033]0;\007\033]0;rust:api:%s:%s\007' "$c" "$*"
case $c in battery|device|clip-get)
  i=0; while [ ! -f "$o" ] && [ $i -lt 30 ]; do sleep 0.1; i=$((i+1)); done
  cat "$o" 2>/dev/null ;;
esac
API
sed -i "s|@OUT@|$HOME/api.out|" $U/bin/rustdeck-api
chmod 700 $U/bin/rustdeck-api

for f in $U/bin/termux-*; do
  n=${f##*/}
  [ -e "$f" ] && ln -sf "$n" "$U/bin/rustdeck-${n#termux-}"
done

for n in toast vibrate torch clip-set clip-get battery device notify share open say; do
  printf '#!%s/usr/bin/sh\nexec rustdeck-api %s "$@"\n' "$T" "$n" > $U/bin/rustdeck-$n
  chmod 700 $U/bin/rustdeck-$n
done

cat > $U/bin/pkg <<'PKGW'
#!/data/data/com.termux/files/usr/bin/bash
real=/data/data/com.termux/files/usr/libexec/termux/pkg/pkg
out=$("$real" "$@" 2>&1); code=$?
printf '%s\n' "$out"
if [ $code -ne 0 ] && printf '%s' "$out" | grep -qiE "could not wait for server|not signed|unable to connect|Could not resolve"; then
  echo "Mirror bermasalah, mencoba mirror resmi Termux..."
  echo "deb https://packages.termux.dev/apt/termux-main stable main" > $PREFIX/etc/apt/sources.list
  apt-get update -q
  "$real" "$@"
else
  exit $code
fi
PKGW
chmod 700 $U/bin/pkg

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
  step 2 'Configuring packages'
  s=$(cd $U && find etc -name '*second-stage.sh' | head -n 1)
  [ -n "$s" ] && run $T/usr/bin/bash $T/usr/$s >$HOME/setup.log 2>&1
  step 3 'Done'
  sleep 1
  printf '\033[2J\033[H'
fi
rm -f $U/bin/connect
printf '%s\nprintf "\\033]0;\\007\\033]0;rust:termux\\007"\n' "$H" > $U/bin/connect-termux-origin
chmod 700 $U/bin/connect-termux-origin
(rm -rf $U/share/man $U/share/doc $U/share/info $U/var/cache/apt/archives/*.deb) >/dev/null 2>&1 &
run $T/usr/bin/login
