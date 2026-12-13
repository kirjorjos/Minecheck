#!/usr/bin/env bash
# Runs one node's suites locally - the client's own integrated server, a dedicated server, or both -
# after asking which nodes and how they should run. The single-node counterpart of
# scripts/test_all_nodes.sh: same suite set, same shape checks, and as many nodes as you name.
#
# A node's screenshots take the two passes CI takes: the suite reports what differs from this
# machine's own baseline tree, and only a second capture that reproduces the first writes it. A
# node whose pictures already match takes one pass and one invocation.
#
# Every question has a default; Enter accepts it, and a list question takes commas (`1.21.4,
# 1.21.1`) or spaces (`fabric forge`) to run every version/loader combination in series. The answers
# become the three switches a local run needs: MINECHECK_VISIBLE (draw the frames in a window),
# MINECHECK_TARGET_TPS (pace the server to a rate an eye can follow; -1 or blank is uncapped) and
# MINECHECK_TESTS (run only the named in-script tests, which is how one test is re-run without
# sitting through the whole suite).
#
# Usage: ./test.sh
set -u
cd "$(dirname "$0")" || exit 1

ask() { # ask <prompt> <default> -> the answer on stdout
  local answer
  printf '%s [%s]: ' "$1" "$2" >&2
  IFS= read -r answer || answer=
  printf '%s' "${answer:-$2}"
}

say() { printf '%s\n' "$*" >&2; }

# One item per line: commas and spaces both separate, blank items are dropped, so `, fabric` is the
# list `fabric` rather than an empty name beside it.
split_list() {
  tr ', ' '\n\n' | sed 's/^[[:space:]]*//; s/[[:space:]]*$//' | grep -v '^$'
}

loaders_of() { # loaders_of <version> -> one loader per line
  grep -o "\"$1-[a-z]*:" versions.json | sed 's/^"//; s/:$//; s/^[^-]*-//' | sort -u
}

if [ ! -f versions.json ]; then
  say "No versions.json here: run this from the repository."
  exit 1
fi

# A node is "<version>-<loader>" and versions.json lists every one of them, so both the default
# loader and the existence check are read back out of it: a combination it does not list is a typo,
# not a node this build can run.
versions=$(ask "Minecraft versions" "1.21.4" | split_list)
if [ -z "$versions" ]; then
  say "No version given."
  exit 2
fi
first_version=$(echo "$versions" | head -1)
first_loaders=$(loaders_of "$first_version")
if [ -z "$first_loaders" ]; then
  say "No node for Minecraft $first_version."
  exit 2
fi
for version in $versions; do
  if [ -z "$(loaders_of "$version")" ]; then
    say "No node for Minecraft $version."
    say "Versions: $(grep -o '"[^"]*:[^"]*:' versions.json | sed 's/^"//; s/:.*//; s/-[a-z]*$//' | sort -u | tr '\n' ' ')"
    exit 2
  fi
done

say "Loaders for $first_version: $(echo $first_loaders | tr '\n' ' ')"
loaders=$(ask "Loaders" "$(echo "$first_loaders" | head -1)" | split_list)
if [ -z "$loaders" ]; then
  loaders="$first_loaders"
fi

side=$(ask "Run: integrated, dedicated or both" "both")
case "$side" in
  '' | b | both) suffix=""; what="both sides, client first" ;;
  i | integrated | integ) suffix="-client"; what="the client's integrated server" ;;
  d | dedicated | ded) suffix="-server"; what="a dedicated server" ;;
  *)
    say "Unknown answer \"$side\": say integrated, dedicated or both."
    exit 2
    ;;
esac

answer=$(ask "Show the game's window (y/N)" "n")
case "$answer" in
  y | Y | yes | YES) visible=true ;;
  *) visible=false ;;
esac

tps=$(ask "Server ticks per second (-1 = uncapped)" "-1")
case "$tps" in
  '' | -1) tps="-1"; tps_label="-1 (uncapped)" ;;
  *) tps_label="$tps" ;;
esac

# The suite's own tests to keep, by name. Blank or `all` leaves the plan alone and runs them all;
# a count then asks for that many names. The suites name their tests, so a failing one is re-run by
# typing its name here instead of by trimming the script.
answer=$(ask "Tests to run: all, or a list/ count of names" "all")
tests=""
case "$answer" in
  '' | a | all | ALL) ;;
  *[!0-9]*)
    tests=$(printf '%s' "$answer" | split_list | paste -sd, -)
    ;;
  *)
    i=1
    while [ "$i" -le "$answer" ]; do
      name=$(ask "Test $i" "")
      if [ -n "$name" ]; then
        tests="${tests:+$tests,}$name"
      fi
      i=$((i + 1))
    done
    ;;
esac

tasks=()
nodes=()
missing=""
for version in $versions; do
  for loader in $loaders; do
    node="$version-$loader"
    if grep -q "\"$node:" versions.json; then
      nodes+=("$node")
      tasks+=(":test:$node$suffix")
    else
      missing="$missing $node"
    fi
  done
done
if [ -n "$missing" ]; then
  say "No node(s):$missing"
  say "Loaders for $first_version: $(echo $first_loaders | tr '\n' ' ')"
  exit 2
fi

# A daemon started before these variables existed would launch the game without them, so the run
# starts from a fresh one.
./gradlew --stop >/dev/null 2>&1

tests_label="$tests"
if [ -z "$tests_label" ]; then
  tests_label="the suite's own plan"
fi

say ""
say "nodes  ${nodes[*]}"
say "runs   ${tasks[*]} ($what)"
say "window $visible"
say "tps    $tps_label"
say "tests  $tests_label"
say ""

export MINECHECK_VISIBLE="$visible"
export MINECHECK_TARGET_TPS="$tps"
args=("-Pminecheck.visible=$visible")
if [ -n "$tests" ]; then
  export MINECHECK_TESTS="$tests"
  args+=("-Pminecheck.tests=$tests")
fi

# The screenshot flow, one node at a time. Pass 1 reports: it compares the captures against the
# local tree (`<data root>/local-baselines`, which is scratch, not the committed pictures), writes
# nothing, and leaves the divergent captures in `build/minecheck/shots-report/<node>.jsonl`.
# The common answer is that list being empty - the pictures did not move, and one run is the whole
# story. A filled one is a claim that they did, so the claim is checked before the tree is touched:
# the capture is taken a second time and compared against the first run's pictures, and only when
# the two agree does a third invocation write them into the local tree. Disagreeing runs mean the
# renderer is not reproducible here, and nothing is written.
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
status=0

say ""
say "baselines report, a second capture confirms, then the confirmed pictures are written"

for node in "${nodes[@]}"; do
  loader="${node##*-}"
  shots="test-$node-shots"
  manifest="build/minecheck/shots-report/$node.jsonl"
  captures="versions/$node/run/client/screenshots"
  rm -f "$manifest"

  say ""
  say "== $node: pass 1, comparing the captures against the local tree =="
  if ! ./gradlew ":test:$node$suffix" "${args[@]}" -Pminecheck.screenshots.report=true; then
    say "== $node: the suites did not pass, so no baselines were touched =="
    status=1
    continue
  fi

  count=0
  if [ -s "$manifest" ]; then
    count=$(grep -c . "$manifest")
  fi
  if [ "$count" -eq 0 ]; then
    say "== $node: every capture matches the local tree - one run, nothing to sync =="
    continue
  fi

  say "== $node: $count capture(s) differ - taking a second capture to confirm them =="
  mkdir -p "$work/$node/$loader"
  cp -a "$captures/." "$work/$node/$loader/"
  if ! ./gradlew "$shots" "${args[@]}" \
    -Pminecheck.screenshots.compareDir="$work/$node" \
    -Pminecheck.screenshots.manifest="$manifest"; then
    say "== $node: the second capture did not reproduce the first, so the pictures are not"
    say "   deterministic on this machine and nothing was written to the local tree =="
    status=1
    continue
  fi
  say "== $node: both captures are identical - writing the confirmed pictures locally =="
  if ! ./gradlew "$shots" -x "run-$node-shots" "${args[@]}" \
    -Pminecheck.screenshots.update=true; then
    status=1
  fi
done

exit "$status"
