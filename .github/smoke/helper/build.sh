#!/bin/bash
# builds the helper into $1
set -e
cd "$(dirname "$0")"
BT=$(ls -d $ANDROID_HOME/build-tools/* | sort -V | tail -1)
P=$(ls -d $ANDROID_HOME/platforms/android-3[4-6] | sort -V | tail -1)/android.jar
O=$(mktemp -d)
$BT/aapt2 link -o $O/h.apk -I $P --manifest AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 33
javac -nowarn -source 11 -target 11 -cp $P -d $O/cls t/helper/Main.java
$BT/d8 --min-api 26 --lib $P --output $O $(find $O/cls -name '*.class')
(cd $O && zip -q h.apk classes.dex)
cp $O/h.apk "$1"
