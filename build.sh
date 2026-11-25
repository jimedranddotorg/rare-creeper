#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LAUNCHER_DATA="${LAUNCHER_DATA:-$HOME/.var/app/org.unmojang.FjordLauncher/data/FjordLauncher}"
LIBS="${LIBS:-$LAUNCHER_DATA/libraries}"
JAVA_BIN="${JAVA_BIN:-$LAUNCHER_DATA/java/java-runtime-gamma/bin}"

FORGE_VER="${FORGE_VER:-1.20.1-47.4.29}"
MC_SRG_VER="${MC_SRG_VER:-1.20.1-20230612.114412}"
EVENTBUS_VER="${EVENTBUS_VER:-6.2.33}"
FORGESPI_VER="${FORGESPI_VER:-7.0.1}"

CP="\
$LIBS/net/minecraftforge/forge/$FORGE_VER/forge-$FORGE_VER-universal.jar:\
$LIBS/net/minecraft/client/$MC_SRG_VER/client-$MC_SRG_VER-srg.jar:\
$LIBS/net/minecraft/client/$MC_SRG_VER/client-$MC_SRG_VER-extra.jar:\
$LIBS/net/minecraftforge/eventbus/$EVENTBUS_VER/eventbus-$EVENTBUS_VER.jar:\
$LIBS/net/minecraftforge/javafmllanguage/$FORGE_VER/javafmllanguage-$FORGE_VER.jar:\
$LIBS/net/minecraftforge/fmlcore/$FORGE_VER/fmlcore-$FORGE_VER.jar:\
$LIBS/net/minecraftforge/forgespi/$FORGESPI_VER/forgespi-$FORGESPI_VER.jar"

CLASSES_DIR="$ROOT_DIR/build/classes"
OUT_JAR="$ROOT_DIR/build/libs/rare_creeper-1.0.0.jar"

rm -rf "$CLASSES_DIR"
mkdir -p "$CLASSES_DIR" "$(dirname "$OUT_JAR")"

"$JAVA_BIN/javac" --release 17 -cp "$CP" -d "$CLASSES_DIR" \
  "$ROOT_DIR/src/main/java/com/jimedrand/rarecreeper/RareCreeperMod.java"

cp -r "$ROOT_DIR/src/main/resources/META-INF" "$CLASSES_DIR/"
cp "$ROOT_DIR/LICENSE" "$CLASSES_DIR/LICENSE"

"$JAVA_BIN/jar" cfm "$OUT_JAR" \
  "$ROOT_DIR/src/main/resources/META-INF/MANIFEST.MF" \
  -C "$CLASSES_DIR" .

echo "Built: $OUT_JAR"
