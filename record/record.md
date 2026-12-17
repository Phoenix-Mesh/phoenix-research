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
