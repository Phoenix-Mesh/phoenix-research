#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""Check a trace of Phoenix Core against the event log of the same run.

    python tracer/check_trace.py RUN_FOLDER [PLAIN_RUN_FOLDER]

Reads trace.csv.gz and events.jsonl. The trace is usable if every event Core logged
appears in it as one call of JsonlEventSink#emit, every method entered was left, and
every task succeeded: a tracer that slows Core too much changes what Core does.
With a second run made without the tracer, also prints the slowdown.
"""

import csv
import gzip
import json
import re
import statistics
import sys
from collections import Counter
from pathlib import Path

PAIR = re.compile(r"(\w[\w$]*)=(.*?)(?=, [\w$]+=|$)")
# (role, container class, field, contained class): a field write is expected.
CONTAINED = [
    ("Strategy", "PlacementReservationService", "scheduler", "GreedyCostScheduler"),
    ("Strategy", "GreedyCostScheduler", "costModel", "WeightedPlacementCostModel"),
    ("Adapter", "LinuxAdapter", "client", "NodeTransportRouter"),
    ("Adapter", "AdapterRegistry", "adaptersByType", "LinuxAdapter"),
    ("Observer", "NodeHealthMonitor", "offlineListeners", "InFlightAttemptReconciler"),
]
# (role, caller, callee)
CALLED = [
    ("Strategy", "PlacementReservationService", "GreedyCostScheduler#selectNode"),
    ("Strategy", "GreedyCostScheduler", "WeightedPlacementCostModel#breakdown"),
    ("Adapter", "TaskDispatcher", "LinuxAdapter#executeTask"),
    ("Adapter", "LinuxAdapter", "NodeTransportRouter#execute"),
    ("Observer", "NodeHealthMonitor", "InFlightAttemptReconciler#onNodeOffline"),
]


def class_of(name: str) -> str:
    return re.split(r"[:#]", name)[0]


def without_numbers(name: str) -> str:
    return re.sub(r":\d+", "", name)


def events_of(folder: Path) -> list[dict]:
    lines = (folder / "events.jsonl").read_text(encoding="utf-8").splitlines()
    return [json.loads(line) for line in lines if line]


def task_times(events: list[dict]) -> list[float]:
    """Milliseconds from submission to finish of each successful task."""
    start = {e["task"]: e["mono"] for e in events if e["type"] == "task.submitted"}
    return [
        (e["mono"] - start[e["task"]]) / 1e6
        for e in events
        if e["type"] == "task.finished" and e["status"] == "SUCCESS"
    ]


def read_trace(path: Path) -> tuple[Counter, Counter, Counter, int]:
    types, writes, calls = Counter(), Counter(), Counter()
    on_main = 0
    with gzip.open(path, "rt", encoding="utf-8", newline="") as file:
        columns = ["thread", "id", "source", "type", "info"]
        for row in csv.DictReader(file, columns, skipinitialspace=True):
            types[row["type"]] += 1
            on_main += row["thread"] == "main"
            if row["type"] == "Method Call":
                info = dict(PAIR.findall(row["info"]))
                calls[class_of(info["caller"]), without_numbers(info["target"])] += 1
            elif row["type"] == "Field Write":
                context, field = PAIR.findall(row["info"])[:2]
                writes[class_of(context[1]), field[0], class_of(field[1])] += 1
    return types, writes, calls, on_main


def main() -> int:
    if len(sys.argv) not in (2, 3):
        print(__doc__)
        return 2
    folder = Path(sys.argv[1]).expanduser()
    trace = folder / "trace.csv.gz"
    events = events_of(folder)
    types, writes, calls, on_main = read_trace(trace)

    ok = True

    def check(passed: bool, text: str) -> None:
        nonlocal ok
        ok = ok and passed
        print(f"  {'ok  ' if passed else 'FAIL'}  {text}")

    logged = Counter(e["type"] for e in events)
    # The log writes these two itself, without emit.
    emitted = sum(n for t, n in logged.items() if t not in ("log.closed", "log.dropped"))
    traced = sum(n for (_, target), n in calls.items() if target == "JsonlEventSink#emit")
    submitted = logged["task.submitted"]
    succeeded = task_times(events)

    print("Is the trace complete, and of a normal run?")
    check(logged["log.closed"] == 1, "event log closed: Core was quit with Q")
    check(emitted == traced, f"events logged {emitted}, emit calls traced {traced}")
    check(
        types["Method Call"] == types["Method Exit"],
        f"methods entered {types['Method Call']}, left {types['Method Exit']}",
    )
    check(
        submitted > 0 and len(succeeded) == submitted,
        f"tasks submitted {submitted}, succeeded {len(succeeded)}",
    )

    size = trace.stat().st_size
    with gzip.open(trace, "rb") as file:
        lines = [(len(line), line.startswith(b'"main",')) for line in file]
    raw = sum(length for length, _ in lines)
    raw_main = sum(length for length, main_thread in lines if main_thread)
    print("\nSize")
    print(f"  {types.total()} events: {dict(types)}")
    print(f"  {raw / 1e6:.2f} MB of CSV, {size / 1e6:.2f} MB compressed")
    if submitted:
        print(f"  per task: {types.total() / submitted:.0f} events, {raw / 1e6 / submitted:.3f} MB")
        # The console reads Core's state at every redraw, on thread main.
        print(
            f"  per task without thread main (startup, console): "
            f"{(types.total() - on_main) / submitted:.0f} events, "
            f"{(raw - raw_main) / 1e6 / submitted:.3f} MB"
        )

    if succeeded:
        median = statistics.median(succeeded)
        print("\nTime per task (submitted to finished)")
        print(f"  traced: median {median:.0f} ms of {len(succeeded)}")
        if len(sys.argv) == 3:
            plain = task_times(events_of(Path(sys.argv[2]).expanduser()))
            base = statistics.median(plain)
            print(f"  plain:  median {base:.0f} ms of {len(plain)}")
            print(f"  slowdown: {median / base:.1f} x")

    print("\nWhat the pattern pipeline can see (not a pass or fail)")
    for role, container, field, contained in CONTAINED:
        held = Counter({w[2]: n for w, n in writes.items() if w[:2] == (container, field)})
        seen = "yes" if held[contained] else f"NO, the field holds {', '.join(held) or 'nothing'}"
        print(f"  {role:9} {container}.{field} contains {contained}: {seen}")
    for role, caller, target in CALLED:
        count = calls[caller, target]
        print(f"  {role:9} {caller} calls {target}: {count or 'NO'}")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
