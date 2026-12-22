#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SDK_DIR="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Android/Sdk}}"
BUILD_TOOLS="$SDK_DIR/build-tools/36.0.0"
ANDROID_JAR="$SDK_DIR/platforms/android-35/android.jar"
KEYSTORE="$HOME/.android/debug.keystore"
BUILD_DIR="$PROJECT_DIR/build"
APK_OUT="$BUILD_DIR/PulseControlGT3.apk"

echo "=== Building PulseControl GT3 ==="
rm -rf "$BUILD_DIR/gen" "$BUILD_DIR/classes" "$BUILD_DIR/dex" \
       "$BUILD_DIR/compiled_res.zip" "$BUILD_DIR/classes.jar" \
       "$BUILD_DIR/unaligned_unpacked.apk" "$APK_OUT"
mkdir -p "$BUILD_DIR/gen" "$BUILD_DIR/classes" "$BUILD_DIR/dex"

if [ ! -f "$KEYSTORE" ]; then
    echo "--- Generating debug keystore ---"
    mkdir -p "$(dirname "$KEYSTORE")"
    keytool -genkeypair -v -keystore "$KEYSTORE" -storepass android -alias androiddebugkey \
        -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US"
fi

echo "--- 1. Compiling resources with aapt2 ---"
"$BUILD_TOOLS/aapt2" compile --dir "$PROJECT_DIR/res" -o "$BUILD_DIR/compiled_res.zip"

echo "--- 2. Linking resources ---"
"$BUILD_TOOLS/aapt2" link \
    -o "$BUILD_DIR/unaligned_unpacked.apk" \
    -I "$ANDROID_JAR" \
    --manifest "$PROJECT_DIR/AndroidManifest.xml" \
    --java "$BUILD_DIR/gen" \
    "$BUILD_DIR/compiled_res.zip" \
    --auto-add-overlay

echo "--- 3. Compiling Java sources ---"
mapfile -t JAVA_FILES < <(find "$PROJECT_DIR/src/main/java" "$BUILD_DIR/gen" -name '*.java' | sort)
javac -encoding UTF-8 -d "$BUILD_DIR/classes" -cp "$ANDROID_JAR" --release 8 "${JAVA_FILES[@]}"

echo "--- 4. Running D8 dexer ---"
jar -cf "$BUILD_DIR/classes.jar" -C "$BUILD_DIR/classes" .
"$BUILD_TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output "$BUILD_DIR/dex" "$BUILD_DIR/classes.jar"

echo "--- 5. Adding classes.dex to APK ---"
jar -uf "$BUILD_DIR/unaligned_unpacked.apk" -C "$BUILD_DIR/dex" classes.dex

echo "--- 6. Zipalign ---"
"$BUILD_TOOLS/zipalign" -p -f 4 "$BUILD_DIR/unaligned_unpacked.apk" "$APK_OUT"

echo "--- 7. Signing APK ---"
"$BUILD_TOOLS/apksigner" sign \
    --ks "$KEYSTORE" \
    --ks-pass pass:android \
    --key-pass pass:android \
    "$APK_OUT"

echo "=== Build Finished: $APK_OUT ==="
ls -lh "$APK_OUT"
