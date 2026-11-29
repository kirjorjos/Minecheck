#!/bin/bash
# Builds every node and collects the two release jars into dist/. Long-running: run in background.
set -u
cd "$(dirname "$0")/.." || exit 1
export JAVA_HOME=/tmp/jdk21/jdk-21.0.13.1+2
STATUS=/tmp/release-status.txt
DIST=dist
: > "$STATUS"
rm -rf "$DIST"
mkdir -p "$DIST"

nodes=$(python3 -c "
import json
d = json.load(open('versions.json'))
for e in d['versions']:
    if e.count(':') == 2:
        print(e.split(':')[0])
")

for node in $nodes; do
  loader="${node##*-}"
  mc="${node%-*}"
  if ./gradlew ":$node:assemble" --console=plain --configure-on-demand \
      -Dos.arch=x86_64 \
      -Porg.gradle.java.installations.paths=/tmp/jdk17/jdk-17.0.21.1+2,/tmp/jdk21/jdk-21.0.13.1+2 \
      > "/tmp/release-$node.log" 2>&1; then
    libs="versions/$node/build/libs"
    cp "$libs/MineCheck-$loader-$mc-4.0.0.jar" "$DIST/" &&
      cp "$libs/MineCheck-$loader-$mc-4.0.0-deobf.jar" "$DIST/" &&
      echo "PASS $node" >> "$STATUS" || echo "NOCJAR $node" >> "$STATUS"
  else
    echo "FAIL $node" >> "$STATUS"
  fi
done

(cd "$DIST" && sha256sum ./*.jar > SHA256SUMS)
echo "DONE $(grep -c PASS "$STATUS") pass $(grep -c FAIL "$STATUS") fail $(ls -1 "$DIST"/*.jar 2>/dev/null | wc -l) jars" >> "$STATUS"
