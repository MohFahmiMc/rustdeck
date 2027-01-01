set -e
A=$PWD/android/app/src/main
J=$A/jniLibs/arm64-v8a
mkdir -p $J $A/assets
R=https://packages.termux.dev/apt/termux-main
curl -fsSL $R/dists/stable/main/binary-aarch64/Packages -o /tmp/Packages
for p in proot libtalloc libandroid-shmem; do
  f=$(awk -v p=$p '$1=="Package:"{ok=($2==p)} ok&&$1=="Filename:"{print $2}' /tmp/Packages)
  curl -fsSL $R/$f -o /tmp/$p.deb
  dpkg-deb -x /tmp/$p.deb /tmp/deb
done
U=/tmp/deb/data/data/com.termux/files/usr
cp $U/bin/proot $J/libproot.so
cp $U/libexec/proot/loader $J/libloader.so
cp -L $U/lib/libtalloc.so.2 $J/libtalloc.so
cp $U/lib/libandroid-shmem.so $J/
M=https://dl-cdn.alpinelinux.org/alpine/latest-stable/releases/aarch64
f=$(curl -fsSL $M/latest-releases.yaml | grep -o 'alpine-minirootfs-[0-9.]*-aarch64.tar.gz' | head -1)
curl -fsSL $M/$f -o $A/assets/alpine.bin
