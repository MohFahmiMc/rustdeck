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

gh release download -R termux/termux-packages -p bootstrap-aarch64.zip -D /tmp --clobber
mkdir -p /tmp/bs && cd /tmp/bs
unzip -q /tmp/bootstrap-aarch64.zip
while IFS= read -r l || [ -n "$l" ]; do
  t=${l%%←*}; p=${l#*←}
  mkdir -p "$(dirname "$p")"; ln -sfn "$t" "$p"
done < SYMLINKS.txt
rm SYMLINKS.txt
chmod -R u+rwx .
tar -czf $GITHUB_WORKSPACE/bootstrap.bin .
sha256sum $GITHUB_WORKSPACE/bootstrap.bin | cut -c1-64 > $A/assets/bootstrap.sha256

cd "$GITHUB_WORKSPACE"
rustup target add aarch64-linux-android
export CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$ANDROID_NDK_LATEST_HOME/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android26-clang"
cargo build --release --manifest-path tool/Cargo.toml --target aarch64-linux-android
cp tool/target/aarch64-linux-android/release/deck $J/libdeck.so
