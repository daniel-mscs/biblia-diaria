#!/usr/bin/env bash
# Compila o APK sem Android Studio. Requer: aapt, dalvik-exchange (dx), zipalign, apksigner, javac
# e um android.jar (ANDROID_JAR). Uso: ANDROID_JAR=/caminho/android.jar ./build.sh
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_JAR:?defina ANDROID_JAR com o caminho do android.jar}"
M=app/src/main; OUT=build; rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes"
aapt package -f -m -J "$OUT/gen" -M $M/AndroidManifest.xml -S $M/res -A $M/assets -I "$ANDROID_JAR" -F "$OUT/app.unsigned.apk"
javac -nowarn --release 8 -encoding UTF-8 -cp "$ANDROID_JAR" -d "$OUT/classes" $(find $M/java "$OUT/gen" -name '*.java')
dalvik-exchange --dex --min-sdk-version=24 --output="$OUT/classes.dex" "$OUT/classes"
(cd "$OUT" && aapt add app.unsigned.apk classes.dex >/dev/null)
zipalign -f 4 "$OUT/app.unsigned.apk" "$OUT/app.aligned.apk"
KS=${KEYSTORE:-release.keystore}  # nunca suba esse arquivo para o GitHub
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass ${KS_PASS:-biblia123} -keypass ${KS_PASS:-biblia123} -alias biblia \
  -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Biblia Diaria" >/dev/null 2>&1
apksigner sign --ks "$KS" --ks-pass pass:${KS_PASS:-biblia123} --key-pass pass:${KS_PASS:-biblia123} --out release/BibliaDiaria.apk "$OUT/app.aligned.apk"
apksigner verify release/BibliaDiaria.apk && ls -lh release/BibliaDiaria.apk
