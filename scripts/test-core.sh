#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
find engine-core/src/main/java -name '*.java' > "$OUT/sources"
javac -d "$OUT" @"$OUT/sources" scripts/CoreSmoke.java
java -cp "$OUT" CoreSmoke
