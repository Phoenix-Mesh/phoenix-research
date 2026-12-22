# Run log

One entry for every run: validations, spikes and experiments, including runs that failed or
were thrown away. Entries are added, never rewritten; a correction is a new note under the
entry, dated.

## Run ids

`<date>-<experiment>-<nn>`, for example `2027-02-20-placement-03`: the date the run started,
the experiment name from the list below, and a two-digit counter per experiment and day.

| Experiment name | What it runs |
| --- | --- |
| `validation` | An agent's validation runbook on real devices |
| `tracer-spike`, `orchestrator-spike` | Time-boxed investigations before the experiments |
| `overhead` | Idle and loaded CPU, memory and network cost of each system |
| `placement` | Placement policies compared on the same workload mixes |
| `latency` | Task latency under emulated network delay and loss |
| `patterns` | Design-pattern detection on traces of a running Core |
| `resilience` | Detection of and recovery from a failed worker |
| `workflows` | Multi-task workflows under each placement policy |
| `reach` | Which devices each system can use at all |

## What an entry records

| Field | Contents |
| --- | --- |
| Run id | As above; the raw data is in `data/raw/<run-id>/` |
| Date | Start date (and time, for experiments) |
| Operator | Who ran it |
| Components | Tag or commit of Core, each agent, this repository, and any other system, with its version |
| Configuration | Path of the configuration file in `record/runs/` |
| Devices | Names from [testbed.md](testbed.md); say when agents are emulated |
| Issue | The issue the run belongs to, in full (`Phoenix-Mesh/<repo>#<n>`) |
| Outcome | Short result, and anything unusual: interruptions, retries, devices that misbehaved |

Runs done before this log existed are added as **reconstructed**: their fields come from
runbooks, changelogs and pull requests, and anything those sources do not say is written `?`.

## Log

| Run id | Date | Operator | Components | Configuration | Devices | Issue | Outcome |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `2026-12-20-validation-01` | 2026-12-20 | alverok | Core 0.3.0 (`3896962`); Linux agent 0.3.0 (`0c1dcdf`); Mosquitto 2.1.2; OpenJDK 21.0.13.1; Arch Linux kernel 7.3.9-arch1-1; phoenix-research `61a9cfd` | Not separately captured | `control-1`, `linux-1` | Phoenix-Mesh/phoenix-linux-agent#8 | PASS: scenarios 1–3, 5–8, 9a, 10a, 11 steps 1–4. Authentication rejection, registration, execution, timeout and Core-side recovery validated. Task-006 deliberately terminated with SIGKILL. |
| `2026-12-21-crash-reconciliation-01` | 2026-12-21 | alverok | Core 0.3.0 (`3896962`); Linux agent 0.3.0 (`0c1dcdf`); Android agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; phoenix-research `61a9cfd` | Not separately captured; Core timeout 180 s | `control-1`, `linux-1`, `tablet-a5` | Phoenix-Mesh/phoenix-linux-agent#8 | PASS: scenarios 9b, 10b, 11 on another node, 14. Linux crash reconciled; task recovered successfully on Android; multi-node scheduling validated. |
| `2026-12-22-linux-matrix-01` | 2026-12-22 | alverok | Core 0.3.0 (`3896962`); Linux agent 0.3.0 (`0c1dcdf`); Mosquitto 2.1.2; OpenJDK 21.0.13.1; Arch Linux kernel 7.3.9-arch1-1; phoenix-research `61a9cfd` | Not separately captured; Core timeout 12 s (default) | `control-1`, `linux-1` | Phoenix-Mesh/phoenix-linux-agent#8 | PASS: scenarios 4, 12, 13. Telemetry cross-check, duplicate task suppression and duplicate result rejection validated. |
| `2026-12-22-interruption-recovery-02` | 2026-12-22 | alverok | Core 0.3.0 (`3896962`); Linux agent 0.3.0 (`0c1dcdf`); Android agent 0.3.0; Mosquitto 2.1.2; OpenJDK 21.0.13.1; Arch Linux kernel 7.3.9-arch1-1; phoenix-research `61a9cfd` | Not separately captured; Core timeout 60 s | `control-1`, `linux-1`, `tablet-a5` | Phoenix-Mesh/phoenix-linux-agent#8 | PASS: scenario 11 step 5 and scenario 14. Task-002 attempt 1 timed out; agent returned, attempt 2 succeeded on Linux. Two-node placement evaluated Linux and Android. |
| `2026-12-22-interruption-recovery-01` | 2026-12-22 | alverok | Core 0.3.0; Linux agent 0.3.0; Mosquitto 2.1.2; phoenix-research `61a9cfd` | Not separately captured; 30 s validation hold against 12 s Core timeout | `control-1`, `linux-1` | Phoenix-Mesh/phoenix-linux-agent#8 | DISCARDED: Core gave up before the agent was killed. Retained in the record for experiment history; not cited as validation evidence. |
| `2026-10-28-validation-01` | ≤ 2026-10-28, reconstructed | ? | Core `main` before v0.3.0 (after 6df2aae); android-agent v0.3.0 candidate (after bcac4b1); Mosquitto ? | none (options typed by hand) | `control-1`, `tablet-a5`, `phone-a16` | Phoenix-Mesh/phoenix#23 | Android agent over MQTT/TLS validated on both devices; per-scenario evidence not recorded |
| `2026-10-28-validation-02` | ≤ 2026-10-28, reconstructed | ? | Core `main` before v0.3.0 (after 6df2aae); linux-agent v0.3.0 (fb617b8); android-agent v0.3.0 candidate; Mosquitto ? | none (options typed by hand) | `control-1`, `linux-1`, one Android device (?) | Phoenix-Mesh/phoenix#24 | 10 of 14 scenarios PASS; 2 PARTIAL, 2 NOT VERIFIED |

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


## Notes

### `2026-12-20-validation-01`

- Raw evidence: `data/raw/(20-to-22)-12-2026-complete-linux-validation-run/2026-12-20-validation-01/`.
- Covered scenarios 1–3, 5–8, 9a, 10a and scenario 11 steps 1–4.
- Four negative authentication cases were captured: wrong broker password, untrusted CA, wrong hostname and wrong enrollment token.
- Tasks 001–004 completed. Task-005 used a deliberate 30 s validation hold against the 12 s Core timeout; timeout and retry behavior were observed.
- Task-006: the operator deliberately used `kill -9` (SIGKILL) during the validation hold. Core recorded `EXECUTION_TIMEOUT`, node health degradation and eventual `OFFLINE`, followed by `NO_ELIGIBLE_NODE`.
- This demonstrates Core-side handling after forced agent-process termination. It does not demonstrate graceful agent-side cancellation handling.
- The archived `validation-summary.txt` was corrected to reflect the deliberate SIGKILL. The original run directory summary was left unchanged.

### `2026-12-21-crash-reconciliation-01`

- Raw evidence: `data/raw/(20-to-22)-12-2026-complete-linux-validation-run/2026-12-21-crash-reconciliation-01/`.
- Covered scenarios 9b, 10b, scenario 11 with another node available, and scenario 14.
- Linux process failure was detected through heartbeat health transitions. The existing Linux node identity was restored on reconnect.
- Task-004 attempt 1 was abandoned after the Linux node went offline; attempt 2 completed successfully on the Android tablet.
- Multi-node scheduling and isolation of the failed Linux node were validated.

### `2026-12-22-linux-matrix-01`

- Raw evidence: `data/raw/(20-to-22)-12-2026-complete-linux-validation-run/2026-12-22-linux-matrix-01/`.
- Covered scenario 4 (telemetry), scenario 12 (duplicate task) and scenario 13 (duplicate result).
- Two tasks completed successfully. Duplicate delivery caused the result to be sent again without a second execution; replaying a result was rejected by Core as no longer pending.
- The agent log contains a cancellation for task-004 without a matching task-004 lifecycle in this run event log. This is treated as a residual message from an earlier Core session, not as an outcome of this run.
- Large terminal capture files were excluded from the archive; the event log, agent log and compressed Core session were retained.

### `2026-12-22-interruption-recovery-02`

- Raw evidence: `data/raw/(20-to-22)-12-2026-complete-linux-validation-run/2026-12-22-interruption-recovery-02/`.
- Covered scenario 11 step 5 and scenario 14.
- Task-002 attempt 1 (`ce80ac4d`) started and then failed with `EXECUTION_TIMEOUT`. The Linux node transitioned through `DEGRADED` and `OFFLINE`, then returned to `ONLINE`.
- Core dispatched attempt 2 (`29bbaef3`) to the same Linux node. The attempt completed successfully and the task finished with `SUCCESS`.
- The event log records one Linux registration, the task lifecycle and the later Android registration. For task-003, both nodes were eligible; the scheduler selected Linux (cost 1.111 versus Android 3.240), and the task succeeded there.
- Event log closed with 36 events and zero dropped events.

### `2026-12-22-interruption-recovery-01` (discarded)

- This was the first attempt at scenario 11 step 5. The 30 s validation hold exceeded the 12 s Core timeout; Core gave up before the agent was killed.
- This run is recorded for completeness but is not used to support the validation result. The subsequent `interruption-recovery-02` run is the retained evidence for step 5.

### Validation provenance

- The four retained runs collectively cover all 14 scenarios in the Linux agent validation matrix.
- The validation evidence and procedures were merged in Phoenix-Mesh/phoenix-linux-agent PR #12, which closes issue #8. PR #12 is provenance for the evidence/documentation change; the run issue reference above remains #8.
