#!/usr/bin/env sh
# Compiles and starts the Linked List Visualizer (macOS / Linux). Needs JDK 17 or newer.
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
javac --release 17 -d out -sourcepath src src/linkedlistviz/App.java
java -cp out linkedlistviz.App
