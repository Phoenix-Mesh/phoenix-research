# Measurement plan

Every metric the evaluation reports, how it is measured, and whether that is possible with
the code as it is today. A metric that cannot be measured yet names the issue that will make
it possible ([Providing issues](#providing-issues)). Update a row when that issue lands.

**Today** means: ✅ possible now · ◐ possible by hand, not reliably enough for an experiment ·
❌ not possible yet.

Phoenix Core today reports only console text: no timestamps per lifecycle phase, no
machine-readable placement data, and it cannot run without its terminal console. Most ❌
rows below are therefore closed by two Core issues: the structured event log and headless
mode.

## Resource cost

| Metric | Experiments | Unit | Method | Today | Provided by |
| --- | --- | --- | --- | --- | --- |
| Control-plane CPU | overhead | % of one core | `pidstat -u -p <core-pid> 1` for Phoenix; for k3s, k0s and Oakestra, the CPU time in their systemd unit's cgroup (`cpu.stat`, `usage_usec`) sampled every second | ◐ (Phoenix only, needs the console attached) | headless; orchestrator-spike |
| Control-plane memory | overhead | MB (RSS) | `pidstat -r -p <pid> 1`; `memory.current` of the unit's cgroup for the other systems | ◐ | headless; orchestrator-spike |
| Broker CPU and memory | overhead | %, MB | `pidstat -u -r -p $(pidof mosquitto) 1` (Phoenix's control plane includes its broker) | ✅ | — |
| Linux worker CPU and memory | overhead | %, MB | `pidstat -u -r -p <agent-pid> 1`; cgroup of the container runtime for the other systems | ✅ (Phoenix) | orchestrator-spike (others) |
| Android worker CPU and memory | overhead, reach | %, MB | `adb shell top -n 1 -d 1` filtered to the agent's process; `adb shell dumpsys meminfo com.phoenix.agent` | ◐ (by hand) | harness collectors (benchmark milestone) |
| Control traffic | overhead | messages and bytes per minute | Phoenix: Mosquitto's `$SYS/broker/messages/*` and `$SYS/broker/bytes/*`, read by a measurement account (one extra ACL line, `topic read $SYS/#`, on the testbed broker only). All systems: bytes on the control port per host with `nstat` or an `iptables` accounting rule (8883 for Phoenix, 6443 for k3s and k0s, Oakestra's ports from its install notes) | ◐ (`$SYS` needs the ACL line) | orchestrator-spike (ports) |
| Heartbeat rate | overhead | messages per minute per node | Sampled `node.heartbeat` events in the event log | ❌ | event-log |

## Task timing

| Metric | Experiments | Unit | Method | Today | Provided by |
| --- | --- | --- | --- | --- | --- |
| Queue time | placement, latency | ms | Event log: `task.submitted` → `attempt.dispatched` | ❌ | event-log |
| Delivery time | latency | ms | Event log: `attempt.dispatched` → `attempt.acked` | ❌ | event-log |
| Execution time | placement, workflows | ms | Event log: `attempt.started` → `attempt.finished`; also reported by the agent | ❌ | event-log |
| Submit-to-start and end-to-end latency | latency | ms (distribution) | Event log: `task.submitted` → `attempt.started` and → `task.finished`; Kubernetes job and pod timestamps for k3s and k0s; Oakestra's service status for Oakestra | ❌ | event-log; orchestrator-spike |
| Makespan, mean completion time | placement, workflows | s | First `task.submitted` to last `task.finished` of a run; mean of per-task end-to-end times | ❌ | event-log; generic tasks and client API (v0.5.0) for scripted submission |
| Task success rate | placement, resilience | % | `task.finished` outcomes | ◐ (counting console lines) | event-log |
| Network delay and loss (condition, not result) | latency | ms, % | `tc qdisc add dev <if> root netem delay <d>ms loss <p>%` on the worker, recorded in the run configuration | ✅ | — |

## Placement

| Metric | Experiments | Unit | Method | Today | Provided by |
| --- | --- | --- | --- | --- | --- |
| Decision time | placement | µs | `placement.decision` event, measured inside Core with a monotonic clock | ❌ | event-log |
| Cost terms per candidate | placement | per term | `placement.decision` event: every candidate, its eligibility result and each cost term | ◐ (console `[Placement]` text) | event-log |
| Energy per task and per run | placement | J | Linux: RAPL counters (`/sys/class/powercap/intel-rapl:0/energy_uj`, read as root) before and after; Android: battery current × voltage from the agent; elsewhere a documented power model. Every figure says which source it used | ◐ (RAPL by hand, where the CPU exposes it) | power telemetry (placement milestone, v0.6.0) |
| Core–node network latency | placement | ms | Today only the registration round trip, one sample per registration; periodic probes planned | ◐ | latency probes (placement milestone, v0.6.0) |
| Execution-time estimate error | placement | % | Predicted against measured execution time per node and task type | ❌ | execution-time estimator (placement milestone, v0.6.0) |
| Optimality gap | placement | % | Online decision's cost against the offline optimiser's on the same recorded snapshot | ❌ | offline optimiser and snapshot replay (placement milestone, v0.6.0) |

## Resilience

| Metric | Experiments | Unit | Method | Today | Provided by |
| --- | --- | --- | --- | --- | --- |
| Detection time | resilience | s | Harness records when it kills the worker or cuts its network; event log records `node.state` → `OFFLINE`. Clocks synchronised with chrony | ❌ | event-log; harness (benchmark milestone) |
| Time to replacement | resilience | s | Failure to the next `attempt.dispatched` of the same task on another node | ❌ | event-log |
| Time to completion after failure | resilience | s | Failure to the task's `task.finished` | ❌ | event-log |

## Trace validation

| Metric | Experiments | Unit | Method | Today | Provided by |
| --- | --- | --- | --- | --- | --- |
| Trace size | patterns | events and MB per task | `tracer/check_trace.py`, both with and without thread `main`: the console reads Core's state at every redraw, so the full size grows with the time Core is open | ✅ | — |
| Tracing slowdown | patterns | × | `tracer/check_trace.py`: median `task.submitted` → `task.finished` of a traced run, divided by that of a plain run with the same tasks | ✅ | — |
| Analysis time | patterns | s | `/usr/bin/time -v` around the pipeline | ❌ | pattern pipeline (trace-validation milestone) |
| Precision and recall per pattern role | patterns | % | Detected roles against the independently annotated ground truth | ❌ | pattern pipeline and ground truth (trace-validation milestone) |

## Reach

| Metric | Experiments | Unit | Method | Today | Provided by |
| --- | --- | --- | --- | --- | --- |
| Can the system use the device | reach | works / works with limits / cannot, with reason | Try to enrol each testbed device in each system; record in `record/reach.md` | ◐ (Phoenix known for the validated devices) | orchestrator-spike |

## Recorded with every run

Not results, but needed to trust them:

| Item | Method |
| --- | --- |
| Component versions | Tag or commit of every component (run log) |
| Clock offset | `chronyc tracking` on every Linux machine at the start of the run |
| CPU governor | `cat /sys/devices/system/cpu/cpu0/cpufreq/scaling_governor` (set to `performance` for experiments) |
| Other load | `uptime` before starting; no other workloads during the run |

## Providing issues

The short names used above. Fill in the number when the issue exists.

| Name | Issue |
| --- | --- |
| event-log | Phoenix-Mesh/phoenix#? (structured event log, JSON Lines) |
| headless | Phoenix-Mesh/phoenix#? (headless mode and clean shutdown) |
| tracer-spike | Phoenix-Mesh/phoenix-research#3 (trace Phoenix Core on Java 21) |
| orchestrator-spike | Phoenix-Mesh/phoenix-research#4 (k3s, k0s and Oakestra on the testbed) |
| Generic tasks and client API | milestone v0.5.0 |
| Placement milestone issues | milestone v0.6.0: latency probes, power telemetry, execution-time estimator, offline optimiser |
| Pattern pipeline, ground truth | milestone v0.8.0 (trace-based validation) |
| Harness | milestone v0.9.0 (benchmark) |
