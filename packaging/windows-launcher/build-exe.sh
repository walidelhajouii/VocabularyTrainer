#!/usr/bin/env bash
# ------------------------------------------------------------------
# Builds the Windows app (VocabularyTrainer.exe + Java runtime) on
# Linux or macOS, without a Windows PC.
#
# Needs: curl, unzip, tar, zip, and the MinGW cross-compiler
#   (Ubuntu/Debian: sudo apt install gcc-mingw-w64-x86-64 zip)
#
# Result:
#   dist/VocabularyTrainer/VocabularyTrainer.exe
#   dist/VocabularyTrainer-windows.zip
#
# On Windows itself, use build-windows.bat in the project folder instead.
# ------------------------------------------------------------------
set -euo pipefail

JDK_VERSION="21.0.13+9"            # Windows and Linux JDK must be the same version for jlink
MODULES="java.base,java.desktop,java.logging,java.xml,jdk.unsupported"

HERE="$(cd "$(dirname "$0")" && pwd)"
PROJECT="$(cd "$HERE/../.." && pwd)"
CACHE="${CACHE:-$HOME/.cache/vocabulary-trainer-windows}"   # kept between builds
OUT="$PROJECT/dist"
APP="$OUT/VocabularyTrainer"
mkdir -p "$CACHE"

download() {  # download <os> <file>
    local url="https://api.adoptium.net/v3/binary/version/jdk-${JDK_VERSION/+/%2B}/$1/x64/jdk/hotspot/normal/eclipse"
    if [ ! -s "$CACHE/$2" ]; then
        echo "Downloading the $1 JDK (about 200 MB, only the first time)..."
        curl -fL --retry 3 -o "$CACHE/$2" "$url"
    fi
}

echo "[1/5] Getting the Windows and Linux JDKs..."
download windows jdk-windows.zip
download linux jdk-linux.tar.gz
if [ ! -d "$CACHE/jdk-windows" ]; then
    mkdir -p "$CACHE/jdk-windows" && unzip -q "$CACHE/jdk-windows.zip" -d "$CACHE/jdk-windows"
fi
if [ ! -d "$CACHE/jdk-linux" ]; then
    mkdir -p "$CACHE/jdk-linux" && tar xzf "$CACHE/jdk-linux.tar.gz" -C "$CACHE/jdk-linux"
fi
WIN_JDK="$(ls -d "$CACHE"/jdk-windows/*/)"
LIN_JDK="$(ls -d "$CACHE"/jdk-linux/*/)"

echo "[2/5] Building the app with the Windows version of JavaFX..."
(cd "$PROJECT" && ./mvnw -q -B clean package -Djavafx.platform=win)

echo "[3/5] Making a small Windows Java runtime..."
rm -rf "$OUT" && mkdir -p "$APP/lib"
"$LIN_JDK/bin/jlink" --module-path "$WIN_JDK/jmods" --add-modules "$MODULES" \
    --strip-debug --no-header-files --no-man-pages --compress=zip-6 \
    --output "$APP/runtime"

echo "[4/5] Compiling the launcher..."
x86_64-w64-mingw32-windres "$HERE/launcher.rc" -O coff -o "$CACHE/launcher-res.o"
x86_64-w64-mingw32-gcc -O2 -Wall -municode -mwindows -s \
    -o "$APP/VocabularyTrainer.exe" "$HERE/launcher.c" "$CACHE/launcher-res.o"

echo "[5/5] Putting it together..."
for jar in "$PROJECT"/target/app/*.jar; do
    case "$(basename "$jar")" in
        javafx-*-[0-9]*.[0-9]*.[0-9].jar) ;;   # empty placeholder jars, not needed
        *) cp "$jar" "$APP/lib/" ;;
    esac
done
printf 'Vocabulary Trainer\r\n==================\r\n\r\nDouble-click VocabularyTrainer.exe to start.\r\n\r\nNo Java installation needed: the "runtime" folder contains it.\r\nKeep these together: VocabularyTrainer.exe, lib, runtime.\r\n\r\nYour words are saved in %%APPDATA%%\\VocabularyTrainer\\library.json\r\n' \
    > "$APP/README.txt"
(cd "$OUT" && zip -qr VocabularyTrainer-windows.zip VocabularyTrainer)

echo
echo "Done!"
echo "  App: $APP/VocabularyTrainer.exe"
echo "  Zip: $OUT/VocabularyTrainer-windows.zip ($(du -sh "$OUT/VocabularyTrainer-windows.zip" | cut -f1))"
