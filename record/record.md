# Run log

One entry for every run: validations, spikes and experiments, including runs that failed or
were thrown away. Entries are added, never rewritten; a correction is a new note under the
entry, dated.

## Run ids

`<date>-<experiment>-<nn>`, for example `2027-02-20-placement-03`: the date the run started,
the experiment name from the list below, and a two-digit counter per experiment and day.

| Experiment name                      | What it runs                                                |
| ------------------------------------ | ----------------------------------------------------------- |
| `validation`                         | An agent's validation runbook on real devices               |
| `tracer-spike`, `orchestrator-spike` | Time-boxed investigations before the experiments            |
| `overhead`                           | Idle and loaded CPU, memory and network cost of each system |
| `placement`                          | Placement policies compared on the same workload mixes      |
| `latency`                            | Task latency under emulated network delay and loss          |
| `patterns`                           | Design-pattern detection on traces of a running Core        |
| `resilience`                         | Detection of and recovery from a failed worker              |
| `workflows`                          | Multi-task workflows under each placement policy            |
| `reach`                              | Which devices each system can use at all                    |

## What an entry records

| Field         | Contents                                                                                   |
| ------------- | ------------------------------------------------------------------------------------------ |
| Run id        | As above; the raw data is in `data/raw/<run-id>/`                                          |
| Date          | Start date (and time, for experiments)                                                     |
| Operator      | Who ran it                                                                                 |
| Components    | Tag or commit of Core, each agent, this repository, and any other system, with its version |
| Configuration | Path of the configuration file in `record/runs/`                                           |
| Devices       | Names from [testbed.md](testbed.md); say when agents are emulated                          |
| Issue         | The issue the run belongs to, in full (`Phoenix-Mesh/phoenix-android-agent#16`)            |
| Outcome       | Short result, and anything unusual: interruptions, retries, devices that misbehaved        |

Runs done before this log existed are added as **reconstructed**: their fields come from
runbooks, changelogs and pull requests, and anything those sources do not say is written `?`.

## Log

| Run id                                | Date                        | Operator | Components                                                                                                                                                                                     | Configuration                                                                                 | Devices                                        | Issue                                 | Outcome                                                                                                                                                                                      |
| ------------------------------------- | --------------------------- | -------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------- | ---------------------------------------------- | ------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `2026-10-28-validation-01`            | ≤ 2026-10-28, reconstructed | ?        | Core `main` before v0.3.0 (after 6df2aae); android-agent v0.3.0 candidate (after bcac4b1); Mosquitto ?                                                                                         | none (options typed by hand)                                                                  | `control-1`, `tablet-a5`, `phone-a16`          | Phoenix-Mesh/phoenix#23               | Android agent over MQTT/TLS validated on both devices; per-scenario evidence not recorded                                                                                                    |
| `2026-10-28-validation-02`            | ≤ 2026-10-28, reconstructed | ?        | Core `main` before v0.3.0 (after 6df2aae); linux-agent v0.3.0 (fb617b8); android-agent v0.3.0 candidate; Mosquitto ?                                                                           | none (options typed by hand)                                                                  | `control-1`, `linux-1`, one Android device (?) | Phoenix-Mesh/phoenix#24               | 10 of 14 scenarios PASS; 2 PARTIAL, 2 NOT VERIFIED                                                                                                                                           |
| `2026-12-20-validation-01`            | 2026-12-20                  | alverok  | Core 0.3.0 (`3896962`); Linux agent 0.3.0 (`0c1dcdf`); Mosquitto 2.1.2; OpenJDK 21.0.13.1; Arch Linux kernel 7.3.9-arch1-1; phoenix-research `61a9cfd`                                         | `record/runs/2026-12-linux-validation.md`; Core timeout 12 s (default)                        | `control-1`, `linux-1`                         | Phoenix-Mesh/phoenix-linux-agent#8    | PASS: scenarios 1–3, 5–8, 9a, 10a, 11 steps 1–4. Authentication rejection, registration, execution, timeout and Core-side recovery validated. Task-006 deliberately terminated with SIGKILL. |
| `2026-12-21-crash-reconciliation-01`  | 2026-12-21                  | alverok  | Core 0.3.0 (`3896962`); Linux agent 0.3.0 (`0c1dcdf`); Android agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `61a9cfd`                                                     | `record/runs/2026-12-linux-validation.md`; Core timeout 180 s                                 | `control-1`, `linux-1`, `tablet-a5`            | Phoenix-Mesh/phoenix-linux-agent#8    | PASS: scenarios 9b, 10b, 11 on another node, 14. Linux crash reconciled; task recovered successfully on Android; multi-node scheduling validated.                                            |
| `2026-12-22-linux-matrix-01`          | 2026-12-22                  | alverok  | Core 0.3.0 (`3896962`); Linux agent 0.3.0 (`0c1dcdf`); Mosquitto 2.1.2; OpenJDK 21.0.13.1; Arch Linux kernel 7.3.9-arch1-1; phoenix-research `61a9cfd`                                         | `record/runs/2026-12-linux-validation.md`; Core timeout 12 s (default)                        | `control-1`, `linux-1`                         | Phoenix-Mesh/phoenix-linux-agent#8    | PASS: scenarios 4, 12, 13. Telemetry cross-check, duplicate task suppression and duplicate result rejection validated.                                                                       |
| `2026-12-22-interruption-recovery-02` | 2026-12-22                  | alverok  | Core 0.3.0 (`3896962`); Linux agent 0.3.0 (`0c1dcdf`); Android agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; Arch Linux kernel 7.3.9-arch1-1; phoenix-research `61a9cfd`                    | `record/runs/2026-12-linux-validation.md`; Core timeout 60 s                                  | `control-1`, `linux-1`, `tablet-a5`            | Phoenix-Mesh/phoenix-linux-agent#8    | PASS: scenario 11 step 5 and scenario 14. Task-002 attempt 1 timed out; agent returned, attempt 2 succeeded on Linux. Two-node placement evaluated Linux and Android.                        |
| `2026-12-22-interruption-recovery-01` | 2026-12-22                  | alverok  | Core 0.3.0; Linux agent 0.3.0; Mosquitto 2.1.2; phoenix-research `61a9cfd`                                                                                                                     | `record/runs/2026-12-linux-validation.md`; 30 s validation hold against the 12 s Core timeout | `control-1`, `linux-1`                         | Phoenix-Mesh/phoenix-linux-agent#8    | DISCARDED: Core gave up before the agent was killed. Retained in the record for experiment history; not cited as validation evidence.                                                        |
| `2026-12-23-validation-01`            | 2026-12-23                  | alverok  | Core 0.3.0 (`3896962`); Android agent 0.3.0 (after `ca35f84`); Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `8f707d7`                                                                  | `record/runs/2026-12-android-validation.md`; Core timeout 12 s (default)                      | `control-1`, `tablet-a5`                       | Phoenix-Mesh/phoenix-android-agent#16 | PASS: scenarios 1–10 on the tablet. Its one interruption attempt (task-004) is not cited: the app was not stopped, and all three attempts met the 30 s hold.                                 |
| `2026-12-23-validation-02`            | 2026-12-23                  | alverok  | Core 0.3.0 (`3896962`); Android agent 0.3.0 (after `ca35f84`, with the Android 17 local network permission); Linux agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `8f707d7` | `record/runs/2026-12-android-validation.md`; Core timeout 12 s (default)                      | `control-1`, `phone-a16`, `linux-1`            | Phoenix-Mesh/phoenix-android-agent#16 | PASS: scenarios 1–14 on the phone, now on Android 17.                                                                                                                                        |
| `2026-12-23-validation-03`            | 2026-12-23                  | alverok  | Core 0.3.0 (`3896962`); Android agent 0.3.0 (after `ca35f84`); Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `8f707d7`                                                                  | `record/runs/2026-12-android-validation.md`; Core timeout 12 s (default)                      | `control-1`, `tablet-a5`                       | Phoenix-Mesh/phoenix-android-agent#16 | PASS: scenario 11 on the tablet. Attempt 1 `EXECUTION_TIMEOUT`, attempt 2 completed on the same node.                                                                                        |
| `2026-12-23-validation-04`            | 2026-12-23                  | alverok  | Core 0.3.0 (`3896962`); Android agent 0.3.0 (after `ca35f84`); Linux agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `8f707d7`                                               | `record/runs/2026-12-android-validation.md`; Core timeout 12 s (default)                      | `control-1`, `tablet-a5`, `linux-1`            | Phoenix-Mesh/phoenix-android-agent#16 | PASS: scenarios 12–14 on the tablet.                                                                                                                                                         |
| `2026-12-23-validation-05`            | 2026-12-23                  | alverok  | Core 0.3.0 (`3896962`); Android agent 0.3.0 (after `ca35f84`); Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `8f707d7`                                                                  | `record/runs/2026-12-android-validation.md`; Core timeout 90 s                                | `control-1`, `tablet-a5`                       | Phoenix-Mesh/phoenix-android-agent#16 | Side run of scenario 11, not cited: recovery missed the 60 s window once (task-002), then succeeded (task-003).                                                                              |
| `2026-12-30-tracer-spike-01`          | 2026-12-30                  | alverok  | Core 0.3.0 (`3896962`); Linux agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `cb421c9` with the uncommitted tracer                                                          | `record/runs/2026-12-tracer-spike.md`; Core timeout 60 s                                      | `control-1`, `linux-1`                         | Phoenix-Mesh/phoenix-research#3       | Plain baseline: 10 of 10 tasks, median 44 ms per task.                                                                                                                                       |
| `2026-12-30-tracer-spike-02`          | 2026-12-30                  | alverok  | Core 0.3.0 (`3896962`); Linux agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `cb421c9` with the uncommitted tracer                                                          | `record/runs/2026-12-tracer-spike.md`; Core timeout 60 s                                      | `control-1`, `linux-1`                         | Phoenix-Mesh/phoenix-research#3       | FAILED: the tracer stopped while Core was starting; the ten tasks ran untraced. Not used.                                                                                                    |
| `2026-12-30-tracer-spike-03`          | 2026-12-30                  | alverok  | Core 0.3.0 (`3896962`); Linux agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `f62362e`                                                                                      | `record/runs/2026-12-tracer-spike.md`; Core timeout 60 s                                      | `control-1`, `linux-1`                         | Phoenix-Mesh/phoenix-research#3       | PASS: complete trace, 100,333 events, 10 of 10 tasks, median 370 ms (8.4 ×).                                                                                                                 |
| `2026-12-30-tracer-spike-04`          | 2026-12-30                  | alverok  | Core 0.3.0 (`3896962`); Linux agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `f62362e`                                                                                      | `record/runs/2026-12-tracer-spike.md`; Core timeout 60 s                                      | `control-1`, `linux-1`                         | Phoenix-Mesh/phoenix-research#3       | PASS: complete trace, 73,675 events, 10 of 10 tasks, median 365 ms (8.3 ×).                                                                                                                  |
| `2026-12-30-tracer-spike-05`          | 2026-12-30                  | alverok  | Core 0.3.0 (`3896962`); Linux agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `f62362e`                                                                                      | `record/runs/2026-12-tracer-spike.md`; Core timeout 60 s                                      | `control-1`, `linux-1`                         | Phoenix-Mesh/phoenix-research#3       | PASS: complete trace, 256,764 events, 10 of 10 tasks, median 372 ms (8.4 ×); `OFFLINE` twice.                                                                                                |

## Notes

### `2026-10-28-validation-01` (reconstructed)

Sources: Core `CHANGELOG.md` (0.3.0, Validated), phoenix-android-agent
`docs/mqtt-tls-device-validation.md`. The date is the day the result was recorded in Core's
v0.3.0 release (Phoenix-Mesh/phoenix#50); the run itself took place between the Android
transport merging (2026-10-22) and that release.

- Covered the runbook's 13 scenarios on an Android 5.1 tablet and an Android 16 phone with
  the real Core and broker.
- The runbook's evidence table was left blank, so which scenarios passed on which device
  is not on record. Re-run with full evidence by the Android validation-evidence issue in
  phoenix-android-agent.

### `2026-10-28-validation-02` (reconstructed)

Sources: Core `CHANGELOG.md` (0.3.0, Validated) and Phoenix-Mesh/phoenix#49,
phoenix-linux-agent `docs/mqtt-tls-validation.md` (evidence table). Evidence was screenshots.

- PASS: 1 connection, 3 registration, 4 telemetry, 5 heartbeat, 6–8 delivery, execution and
  result, 9 disconnect, 11 task interruption, 14 Linux and Android together.
- PARTIAL: 2 authentication (only valid authentication shown), 10 reconnect (same node
  identity not explicitly confirmed).
- NOT VERIFIED: 12 duplicate task, 13 duplicate result.
- Gaps closed by the Linux validation-gaps issue in phoenix-linux-agent.

### `2026-12-20-validation-01`

- Raw evidence: `data/raw/2026-12-20-validation-01/`.
- Covered scenarios 1–3, 5–8, 9a, 10a and scenario 11 steps 1–4.
- Four negative authentication cases were captured: wrong broker password, untrusted CA, wrong hostname and wrong enrollment token.
- Tasks 001–004 completed. Task-005 used a deliberate 30 s validation hold against the 12 s Core timeout; timeout and retry behavior were observed.
- Task-006: the operator deliberately used `kill -9` (SIGKILL) during the validation hold. Core recorded `EXECUTION_TIMEOUT`, node health degradation and eventual `OFFLINE`, followed by `NO_ELIGIBLE_NODE`.
- This demonstrates Core-side handling after forced agent-process termination. It does not demonstrate graceful agent-side cancellation handling.
- `events.jsonl` holds two Core runs: `15bc9068` (scenario 2, 2026-12-20, no tasks) and
  `c7b24e40` (everything else, 2026-12-21 01:42–02:30 IST).
- In scenario 2d the agent received task-006 and task-007 (attempt ids `3a4b2e7f`,
  `f4da4002`) before Core refused the registration. They are in neither Core run's event
  log: an earlier Core had queued them in the device's persistent broker session. The agent
  held them and stopped without running them.
- Correction, 2026-12-22: `validation-summary.txt` is the summary as written on 2026-12-21
  and is kept unedited, as all raw data is. Its section 3 and its verdict are wrong: task-006
  was the operator's `kill -9` during the hold (scenario 11 steps 1–4), not an unexplained
  end of the agent log; and the cause of the early tasks in 2d is the one given above. The
  scenario results are the evidence table in phoenix-linux-agent `docs/mqtt-tls-validation.md`.

### `2026-12-21-crash-reconciliation-01`

- Raw evidence: `data/raw/2026-12-21-crash-reconciliation-01/`.
- Covered scenarios 9b, 10b, scenario 11 with another node available, and scenario 14.
- Linux process failure was detected through heartbeat health transitions. The existing Linux node identity was restored on reconnect.
- Task-004 attempt 1 was abandoned after the Linux node went offline; attempt 2 completed successfully on the Android tablet.
- Multi-node scheduling and isolation of the failed Linux node were validated.
- Before the tablet joined, task-002 was abandoned the same way and ended `NO_ELIGIBLE_NODE`
  (no other node).
- The tablet itself went `DEGRADED`, `OFFLINE` and back `ONLINE` once (02:47–02:48 IST),
  without being touched; probably the screen-off limitation the Android runbook measures.

### `2026-12-22-linux-matrix-01`

- Raw evidence: `data/raw/2026-12-22-linux-matrix-01/`.
- Covered scenario 4 (telemetry), scenario 12 (duplicate task) and scenario 13 (duplicate result).
- Two tasks completed successfully. Duplicate delivery caused the result to be sent again without a second execution; replaying a result was rejected by Core as no longer pending.
- The agent log starts with a cancellation for task-004, attempt `5ef5cff3`: the attempt
  abandoned in `2026-12-21-crash-reconciliation-01` (seq 38), delivered from the device's
  persistent broker session. It is not an outcome of this run.
- Core's console for this run is `core-session-tty.log.xz`; it holds Core's
  `Dropping ack/result … not pending` lines for scenarios 12 and 13. `core-session.log.xz`
  (1.4 KB) is an aborted first recording.

### `2026-12-22-interruption-recovery-02`

- Raw evidence: `data/raw/2026-12-22-interruption-recovery-02/`.
- Covered scenario 11 step 5 and scenario 14.
- Task-002 attempt 1 (`ce80ac4d`) started and then failed with `EXECUTION_TIMEOUT`. The Linux node transitioned through `DEGRADED` and `OFFLINE`, then returned to `ONLINE`.
- Core dispatched attempt 2 (`29bbaef3`) to the same Linux node. The attempt completed successfully and the task finished with `SUCCESS`.
- The event log records one Linux registration, the task lifecycle and the later Android registration. For task-003, both nodes were eligible; the scheduler selected Linux (cost 1.111 versus Android 3.240), and the task succeeded there.
- Event log closed with 36 events and zero dropped events.
- The interruption was `Ctrl+C` (SIGINT) on the agent during the hold, and the agent was
  restarted with the hold still on; the 60 s timeout let attempt 2 finish. Forced termination
  (`kill -9`) is covered by `2026-12-20-validation-01` (task-006) and the crash run.
- task-001 in this run completed normally on attempt 1: the `kill -9` meant for it came
  after the hold had ended. It is not cited.

### `2026-12-22-interruption-recovery-01` (discarded)

- This was the first attempt at scenario 11 step 5. The 30 s validation hold exceeded the 12 s Core timeout; Core gave up before the agent was killed.
- This run is recorded for completeness but is not used to support the validation result. The subsequent `interruption-recovery-02` run is the retained evidence for step 5.

### Validation provenance

- The four retained runs collectively cover all 14 scenarios in the Linux agent validation matrix.
- The validation evidence and procedures were merged in Phoenix-Mesh/phoenix-linux-agent PR #12, which closes issue #8. PR #12 is provenance for the evidence/documentation change; the run issue reference above remains #8.
- `crash-reconciliation`, `linux-matrix` and `interruption-recovery` are not experiment
  names from the list above: all five are `validation` runs. The ids are kept because
  phoenix-linux-agent's runbook cites them.

### `2026-12-23-validation-01` to `-05` (Android validation)

- Raw evidence: `data/raw/<run id>/`. The evidence table of each device is in
  phoenix-android-agent `docs/mqtt-tls-device-validation.md`.
- Runs 01, 03 and 04 together cover all 14 scenarios on the tablet; run 02 covers all 14 on
  the phone in one Core process.
- The numbers do not follow the clock. In order of time: 01 (02:30–15:11 IST), 05 (from
  15:12), 03 (from 15:43), 04 (from 15:51), 02 (from 16:39). The operator's folders were named
  `2026-12-23-android-tablet-01` (01), `-android-tablet-11-timeout90` (05),
  `-android-tablet-s11-retest` (03) and `-android-tablet-s12-14` (04); consoles and event-log
  paths inside the files show those names.
- Session tokens, enrollment tokens and passwords are replaced by `<redacted>` in every log,
  before archiving. Left out: private keys, captured MQTT messages, an Android system log with
  other apps' lines, and two screenshots of the tablet's home screen.
- Not measured: how long heartbeats continue with the screen off, and duplicate suppression
  across an app restart. The runbook has the procedure for both.

### `2026-12-23-validation-01`

- Scenario 2a was first tried without Wi-Fi (`ENETUNREACH`, 02:48) and repeated at 12:06; only
  the second counts. A connection refused at 12:22:33 is a mistyped password before 2d.
- `broker.log` and `broker-messages.log` stayed open until the afternoon, so they also cover
  the tablet's part of runs 03, 04 and 05.
- The broker logs a failed TLS connection from 192.168.1.1, the router, every 15 to 25 s. It is
  not a Phoenix device.
- Scenario 11, task-004: the app was left running with the 30 s hold against the 12 s timeout.
  Its heartbeats cleared `DEGRADED`, Core retried on the same device, and the task ended
  `FAILED` after three attempts. This is Core's documented behaviour, not a device failure.

### `2026-12-23-validation-02`

- Scenario 2c first used an address nothing listens on (`EHOSTUNREACH`); the counted attempt
  used 192.168.1.45, added to the control node for the test and removed after it.
- Scenario 9: the first Wi-Fi loss was cut short by an accidental **Disconnect** (17:09:27) and
  repeated. The complete `DEGRADED`, `OFFLINE`, `ONLINE` course was seen three times: Wi-Fi off,
  airplane mode, force-stop.
- `broker.log` was exported from the journal after the run.

### `2026-12-23-validation-04`

- `events.jsonl` holds two Core runs: `128bf709` (5 events, 15:51:20–15:51:29, started and
  closed at once) and `b1d68a73` (everything cited). Compare node ids within one Core run only.
- The first replayed result (task-002) does not count for scenario 13: its session token had
  already been redacted. The replay of task-003 is the evidence.

### `2026-12-23-validation-05`

- Run with a 90 s task timeout on the assumption that scenario 11 needs more than the default
  12 s. It does not: run 03 passed with the default.

### `2026-12-30-tracer-spike-01` to `-05`

- Core, broker and agent ran on one machine. Findings and the decision are in
  [`tracer/DECISION.md`](../tracer/DECISION.md).
- 02: the tracer read a constructor parameter that the compiler adds and the JVM does not
  let a debugger read. Fixed before 03; since then a failing tracer ends Core.
- 03 and 04: the agent was not stopped before Core, so neither contains an `OFFLINE`
  transition or a call to a node-offline listener. 05 was run for that.
- 05: agent disconnected 14:12:49 IST, `DEGRADED` 14:13:09, `OFFLINE` 14:13:49, registered
  again 14:14:31, disconnected 14:14:57, `DEGRADED` 14:15:19, `OFFLINE` 14:15:59. The trace
  has both calls to `InFlightAttemptReconciler#onNodeOffline`. No task was in flight.
- 05 is the largest trace because Core stayed open for 11 minutes, not because of its tasks.
- The console flickered in the traced runs; see the decision document.
