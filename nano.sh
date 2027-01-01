set -e
T=$ANDROID_NDK_LATEST_HOME/toolchains/llvm/prebuilt/linux-x86_64/bin
export CC=$T/aarch64-linux-android28-clang AR=$T/llvm-ar RANLIB=$T/llvm-ranlib
OUT=$PWD/android/app/src/main/jniLibs/arm64-v8a
W=/tmp/nb; mkdir -p $W $OUT; cd $W
curl -fL https://ftp.gnu.org/gnu/ncurses/ncurses-6.5.tar.gz | tar xz
curl -fL https://www.nano-editor.org/dist/v8/nano-8.2.tar.xz | tar xJ
cd ncurses-6.5
./configure --host=aarch64-linux-android --prefix=$W/nc --without-shared \
  --without-debug --without-ada --without-cxx --without-cxx-binding \
  --without-progs --without-tests --without-manpages --disable-stripping \
  --disable-database --with-fallbacks=xterm-256color \
  --with-tic-path=/usr/bin/tic --with-infocmp-path=/usr/bin/infocmp
make -j4 && make install.libs install.includes
cd ../nano-8.2
NCURSESW_CFLAGS="-I$W/nc/include/ncursesw -I$W/nc/include" \
NCURSESW_LIBS="-L$W/nc/lib -lncursesw" \
./configure --host=aarch64-linux-android --disable-nls --disable-libmagic
make -j4
$T/llvm-strip -o $OUT/libnano.so src/nano
