#!/bin/bash
# بناء غير موقّع على GitHub Actions: بيطلع APK للتجربة بس (من غير مفتاح توقيع).
set -e
SDK=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/android-sdk}}
BT=$SDK/build-tools/34.0.0
AJ=$SDK/platforms/android-34/android.jar
cd "$(dirname "$0")"
rm -rf out build; mkdir -p out build/gen build/classes build/dex
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o out/base.apk -I "$AJ" --manifest AndroidManifest.xml -R build/res.zip --java build/gen -A assets --min-sdk-version 26 --target-sdk-version 33 --auto-add-overlay
find src build/gen -name '*.java' > build/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$AJ" -cp "$AJ" -d build/classes @build/sources.txt
$BT/d8 --lib "$AJ" --min-api 26 --output build/dex $(find build/classes -name '*.class')
cd out && cp base.apk unsigned.apk && (cd ../build/dex && zip -q ../../out/unsigned.apk classes.dex) && cd ..
$BT/zipalign -f 4 out/unsigned.apk out/mudir-inst-unsigned.apk
sha256sum out/mudir-inst-unsigned.apk | tee out/mudir-inst-unsigned.apk.sha256
ls -la out/mudir-inst-unsigned.apk
