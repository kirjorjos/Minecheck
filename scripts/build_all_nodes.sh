#!/bin/bash
# Builds every imported node and records pass/fail. Long-running: run in the background.
#
# --configure-on-demand matters here: without it every invocation configures all 65 nodes and
# unimined resolves each node's Minecraft jars during configuration, which turns a one-node build
# into a 65-node download.
set -u
cd "$(dirname "$0")/.." || exit 1
export JAVA_HOME=/tmp/jdk21/jdk-21.0.13.1+2
STATUS=/tmp/node-build-status.txt
: > "$STATUS"

nodes=$(python3 -c "
import json
d = json.load(open('versions.json'))
for e in d['versions']:
    if e.count(':') == 2:
        print(e.split(':')[0])
")

for node in $nodes; do
  if ./gradlew ":$node:assemble" --console=plain --configure-on-demand \
      -Dos.arch=x86_64 \
      -Porg.gradle.java.installations.paths=/tmp/jdk17/jdk-17.0.21.1+2,/tmp/jdk21/jdk-21.0.13.1+2 \
      > "/tmp/node-$node.log" 2>&1; then
    echo "PASS $node" >> "$STATUS"
  else
    echo "FAIL $node" >> "$STATUS"
  fi
done
echo "DONE $(grep -c PASS "$STATUS") pass $(grep -c FAIL "$STATUS") fail" >> "$STATUS"
