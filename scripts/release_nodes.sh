#!/bin/bash
# Builds every node and collects the two release jars into dist/. Long-running: run in background.
#
# One Gradle invocation for all 65 nodes, not one per node: Stonecutter evaluates every node's script
# while the build configures, so a loop over nodes pays that cost 65 times.
set -u
cd "$(dirname "$0")/.." || exit 1
export JAVA_HOME=${JAVA_HOME:-/tmp/jdk21/jdk-21.0.13.1+2}
STATUS=/tmp/release-status.txt
VERSION=$(sed -n 's/^minecheck.version=//p' gradle.properties)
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

# Older jar names sit in these directories; a collection that matches only the current version still
# must not see another node's leftovers.
rm -rf versions/*/build/libs

tasks=$(for node in $nodes; do printf ':%s:assemble ' "$node"; done)

# --continue: one broken node must not hide the other 64.
./gradlew $tasks --continue --console=plain --configure-on-demand \
  -Dos.arch=x86_64 \
  -Porg.gradle.java.installations.paths=/tmp/jdk17/jdk-17.0.21.1+2,/tmp/jdk21/jdk-21.0.13.1+2 \
  > /tmp/release-all.log 2>&1

for node in $nodes; do
  loader="${node##*-}"
  mc="${node%-*}"
  libs="versions/$node/build/libs"
  jar="$libs/MineCheck-$loader-$mc-$VERSION.jar"
  deobf="$libs/MineCheck-$loader-$mc-$VERSION-deobf.jar"
  if [[ -f "$jar" && -f "$deobf" ]]; then
    cp "$jar" "$DIST/" && cp "$deobf" "$DIST/" && echo "PASS $node" >> "$STATUS"
  else
    echo "FAIL $node" >> "$STATUS"
  fi
done

(cd "$DIST" && sha256sum ./*.jar > SHA256SUMS)
echo "DONE $(grep -c PASS "$STATUS") pass $(grep -c FAIL "$STATUS") fail $(ls -1 "$DIST"/*.jar 2>/dev/null | wc -l) jars" >> "$STATUS"
