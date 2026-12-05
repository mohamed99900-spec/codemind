#!/usr/bin/env bash
# CodeMind APK build
# Requires: JDK 8+ (javac), Android SDK build-tools 33.0.2 and platform android-33.
# Set SDK/JDK paths below (or export them) before running.
#   BT = $SDK/build-tools/33.0.2   AJ = $SDK/platforms/android-33/android.jar   JDK = $JDK/bin
# The web app is embedded as assets/index.html (copied from ../index.html) together with
# vendor pdf.js and the bundled offline OCR engine, and served to the WebView from a
# loopback HTTP server (AssetServer.java) so fetch-based assets work on Android.
set -e
BT=/tmp/sdk/build-tools/33.0.2
AJ=/tmp/sdk/platforms/android-33/android.jar
JDK=/tmp/jdk/bin
SRC=/downloads/codemind
cd /tmp/apk
rm -rf assets && mkdir -p assets/vendor
python3 - <<'PY'
s=open('/downloads/codemind/codemind.html').read()
s=s.replace('https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js','vendor/pdf.min.js')
s=s.replace('https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js','vendor/pdf.worker.min.js')
inj='''<script>window.CM_APK=1;window.CM_TESS='vendor/tess/';</script>
<script src="vendor/pdf.min.js"></script>
<script>try{pdfjsLib.GlobalWorkerOptions.workerSrc='vendor/pdf.worker.min.js'}catch(e){}</script>
'''
i=s.find('<script>')
assert i>0
s=s[:i]+inj+s[i:]
open('/tmp/apk/assets/index.html','w').write(s)
PY
cp $SRC/vendor/pdf.min.js $SRC/vendor/pdf.worker.min.js assets/vendor/
mkdir -p assets/vendor/tess/lang
cp /tmp/tess/tesseract.min.js /tmp/tess/worker.min.js /tmp/tess/tesseract-core-simd-lstm.wasm.js /tmp/tess/tesseract-core-lstm.wasm.js assets/vendor/tess/
cp /tmp/tess/fast/ara.traineddata.gz /tmp/tess/fast/eng.traineddata.gz assets/vendor/tess/lang/
rm -rf obj classes.dex
mkdir -p obj
$JDK/javac -source 8 -target 8 -bootclasspath $AJ -d obj src/com/farag/codemind/*.java 2>&1 | grep -v "bootstrap class path" || true
$BT/d8 --lib $AJ --release --output obj $(find obj -name '*.class') 2>&1 | tail -2
$BT/aapt package -f -M AndroidManifest.xml -S res -A assets -I $AJ -F app.apk
cp app.apk base.apk
mv -f obj/classes.dex .
zip -q app.apk classes.dex
$BT/zipalign -f 4 app.apk aligned.apk
$BT/apksigner sign --ks ks.jks --ks-pass pass:codemind1 --ks-key-alias cm --out CodeMind.apk aligned.apk
$BT/apksigner verify --print-certs CodeMind.apk | head -4
ls -l CodeMind.apk
md5sum CodeMind.apk
