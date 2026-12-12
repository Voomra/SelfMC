#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

JAVAC="${JAVAC:-javac}"
JAR="${JAR:-jar}"

mkdir -p build/classes
find src/main/java -name '*.java' > build/sources.txt
"$JAVAC" --release 17 -d build/classes @build/sources.txt
cp -r src/main/resources/* build/classes/

cat > build/manifest.mf << 'MF'
Manifest-Version: 1.0
Main-Class: selfmc.Main
Implementation-Title: SelfMC
Implementation-Version: 11.0_BETA

MF

mkdir -p build
"$JAR" cfm build/SelfMC.jar build/manifest.mf -C build/classes .
echo "Built: build/SelfMC.jar"
