#!/usr/bin/env bash
# SPDX-License-Identifier: Apache-2.0
#
# Starts Phoenix Core with its console, traced or not, and keeps everything one
# run produces in one folder. Quit Core with Q.
#
#   tracer/trace-core.sh traced ~/phoenix-runs/2026-12-24-tracer-spike-01
#   tracer/trace-core.sh plain  ~/phoenix-runs/2026-12-24-tracer-spike-02
#
# PHOENIX   Core's repository, after ./gradlew installDist (default ~/Projects/phoenix)
# ADDRESS   this machine's address in the broker certificate (required)
# TIMEOUT   phoenix.taskTimeoutSeconds (default 60; tracing slows Core down)

set -euo pipefail

mode=${1:-} run=${2:-}
if [[ $mode != traced && $mode != plain || -z $run ]]; then
    sed -n '4,13s/^# \{0,1\}//p' "$0"
    exit 2
fi
: "${ADDRESS:?set ADDRESS to the address in the broker certificate, for example 192.168.1.44}"
phoenix=${PHOENIX:-$HOME/Projects/phoenix}
core=$phoenix/build/install/phoenix/bin/phoenix
tracer=$(cd "$(dirname "$0")" && pwd)
exporter=$tracer/build/install/tracer/bin/tracer
[[ -x $core ]] || { echo "Not built: $core (run ./gradlew installDist in $phoenix)" >&2; exit 1; }
[[ ! -e $run ]] || { echo "$run exists; every run gets a new folder" >&2; exit 1; }

options="-Dphoenix.advertiseAddress=$ADDRESS
-Dphoenix.mqtt.url=tcp://127.0.0.1:1883
-Dphoenix.mqtt.username=phoenix-core
-Dphoenix.mqtt.passwordFile=$HOME/.phoenix/core-broker-password
-Dphoenix.mqtt.enrollmentTokenFile=$HOME/.phoenix/enrollment-token
-Dphoenix.taskTimeoutSeconds=${TIMEOUT:-60}
-Dphoenix.eventLog=$run/events.jsonl
-Dphoenix.eventLog.heartbeatEvery=1"

if [[ $mode == traced ]]; then
    [[ -x $exporter ]] || { echo "Not built: run ./gradlew -p $tracer installDist" >&2; exit 1; }
    options+=" -agentlib:jdwp=transport=dt_socket,server=y,suspend=y,quiet=y,address=127.0.0.1:5005"
fi

mkdir -p "$run"
{
    echo "mode: $mode"
    echo "core: $(git -C "$phoenix" describe --tags --always --dirty)"
    echo "phoenix-research: $(git -C "$tracer" describe --tags --always --dirty)"
    java -version 2>&1 | head -1
    echo "options:"
    echo "$options"
} > "$run/run.txt"

if [[ $mode == traced ]]; then
    # The console redraws several times a second; tracing it would bury the rest.
    JAVA_OPTS='' "$exporter" --out "$run/trace.csv.gz" --exclude 'com.phoenix.tui.*' \
        2> "$run/tracer.log" &
fi
JAVA_OPTS=${options//$'\n'/ } "$core" || echo "Core ended with status $?" >&2
wait
if [[ $mode == traced ]]; then cat "$run/tracer.log"; fi
echo "Run saved in $run"
