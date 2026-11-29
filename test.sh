#!/usr/bin/env sh
# Compiles and runs the randomized correctness tests (macOS / Linux).
set -e
cd "$(dirname "$0")"
rm -rf out-test
mkdir -p out-test
javac --release 17 -d out-test -sourcepath src:test test/linkedlistviz/model/ListTests.java
java -cp out-test linkedlistviz.model.ListTests "$@"
