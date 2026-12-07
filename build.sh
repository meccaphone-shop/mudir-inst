#!/bin/bash
# بناء نسخة موقّعة محليًا. محتاج JDK 17 و Android SDK (build-tools 34 + android.jar 34).
set -e
: "${KS_PASS:?ضع كلمة سر مفتاح التوقيع في KS_PASS}"
export JAVA_HOME=${JAVA_HOME:-$HOME/jdk/jdk-17.0.21.1+2}
export PATH=$JAVA_HOME/bin:$PATH
SDK=${ANDROID_HOME:-$HOME/android/sdk}
BT=$SDK/build-tools/34.0.0
AJ=$SDK/platforms/android-34/android.jar
KS=${KS:-$HOME/pa/keystore.jks}
cd "$(dirname "$0")"
rm -rf out build; mkdir -p out build/gen build/classes build/dex
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o out/base.apk -I "$AJ" --manifest AndroidManifest.xml -R build/res.zip --java build/gen -A assets --min-sdk-version 26 --target-sdk-version 33 --auto-add-overlay
find src build/gen -name '*.java' > build/sources.txt
if ! javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$AJ" -cp "$AJ" -d build/classes @build/sources.txt 2>build/javac.log; then echo "JAVAC FAILED"; grep -v 'warning:' build/javac.log | grep -v '^Note' | head -40; exit 1; fi
$BT/d8 --lib "$AJ" --min-api 26 --output build/dex $(find build/classes -name '*.class')
cd out && cp base.apk unsigned.apk && (cd ../build/dex && zip -q ../../out/unsigned.apk classes.dex) && cd ..
$BT/zipalign -f 4 out/unsigned.apk out/aligned.apk
if [ ! -f "$KS" ]; then
  echo "مفيش مفتاح توقيع على المسار: $KS (تقدر تحدده في KS)"
  exit 1
fi
$BT/apksigner sign --v1-signing-enabled true --ks "$KS" --ks-pass env:KS_PASS --key-pass env:KS_PASS --out out/mudir-inst.apk out/aligned.apk
$BT/apksigner verify --print-certs out/mudir-inst.apk | head -3
$BT/aapt2 dump badging out/mudir-inst.apk | head -3
ls -la out/mudir-inst.apk
