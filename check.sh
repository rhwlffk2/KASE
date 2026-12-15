#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/main build/test
javac --release 17 -encoding UTF-8 -d build/main src/kase/*.java
javac --release 17 -encoding UTF-8 -cp build/main -d build/test tests/kase/*.java
java -cp build/main:build/test kase.TestVerify
jar --create --file build/kase.jar -C build/main kase
