#!/bin/bash
# Runs every Stonecutter node's lifecycle suite set, in one Gradle invocation, and reports one
# PASS/FAIL line per node (+ /tmp/node-test-status.txt). Long-running: run it in the background.
#
# One invocation, not one per node: Stonecutter evaluates every node's script while the build
# configures, so a per-node loop pays that cost 65 times.
#
# Usage: scripts/test_all_nodes.sh [logfile]
set -u
cd "$(dirname "$0")/.." || exit 1
export JAVA_HOME=${JAVA_HOME:-/tmp/jdk21/jdk-21.0.13.1+2}
LOG=${1:-/tmp/node-tests.log}
STATUS=/tmp/node-test-status.txt
: > "$STATUS"

# No `-Dos.arch`: a run must resolve the host's natives, or the game boots against another
# architecture's LWJGL and dies before the first expect. Screenshots compare against the committed
# tree, as CI does, instead of the local scratch tree.
./gradlew testNodes --continue --console=plain --configure-on-demand \
  -Pminecheck.baselines=ci \
  -Porg.gradle.java.installations.paths=/tmp/jdk17/jdk-17.0.21.1+2,/tmp/jdk21/jdk-21.0.13.1+2 \
  2>&1 | tee "$LOG"
code=${PIPESTATUS[0]}

python3 - "$LOG" "$STATUS" "$code" <<'PY'
import json, re, sys

log_path, status_path, gradle_code = sys.argv[1], sys.argv[2], int(sys.argv[3])
nodes = [
    entry.split(':')[0]
    for entry in json.load(open('versions.json'))['versions']
    if entry.count(':') == 2
]
# Longest first: 1.19.2-forge must win over 1.19-forge.
nodes.sort(key=len, reverse=True)

suites = {}   # node -> {"ran": set(), "failed": set()}
pattern = re.compile(r'^> Task :([^ ]+?)(?: (FAILED|SKIPPED|UP-TO-DATE|FROM-CACHE))?$')
for line in open(log_path, errors='replace'):
    match = pattern.match(line.rstrip())
    if not match:
        continue
    path, state = match.group(1), match.group(2) or ''
    node = next((n for n in nodes if path.startswith('test-' + n + '-') or path.startswith('run-' + n + '-')), None)
    if node is None:
        continue
    stats = suites.setdefault(node, {'ran': set(), 'failed': set()})
    if state != 'SKIPPED':
        stats['ran'].add(path)
    if state == 'FAILED':
        stats['failed'].add(path)

lines = []
failed_nodes = 0
for node in sorted(suites, key=lambda n: (n.rsplit('-', 1)[0].count('.'), n.rsplit('-', 1)[0], n)):
    stats = suites[node]
    if stats['failed']:
        failed_nodes += 1
        detail = ', '.join(sorted(s.split('-', 2)[2] for s in stats['failed']))
        lines.append(f"FAIL {node} ({len(stats['failed'])} failed: {detail})")
    elif stats['ran']:
        lines.append(f"PASS {node} ({len(stats['ran'])} suite tasks)")
    else:
        lines.append(f"NONE {node} (no suite task ran)")

missing = [n for n in nodes if n not in suites]
for node in sorted(missing):
    failed_nodes += 1
    lines.append(f"FAIL {node} (no suite task ran)")

text = '\n'.join(lines) + '\n'
open(status_path, 'w').write(text)
print(text, end='')
print(
    f"DONE {len(nodes) - failed_nodes} pass {failed_nodes} fail "
    f"(gradle exit {gradle_code})"
)
sys.exit(1 if failed_nodes or gradle_code else 0)
PY
