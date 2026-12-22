# Linux agent validation, 20–22 December 2026

Configuration of the five runs of Phoenix-Mesh/phoenix-linux-agent#8, recorded from the
operator's terminal sessions. Options were typed by hand; nothing here is a file that was
loaded. Paths are on `control-1`, which was also `linux-1`. Secrets are files and are not
reproduced.

## Common to all runs

**Broker:** Mosquitto 2.1.2 with Core's `deploy/mosquitto` configuration as
`/etc/mosquitto/conf.d/phoenix.conf`: `per_listener_settings false`,
`allow_anonymous false`, shipped password file and ACL, `persistence true`, loopback
listener `1883 127.0.0.1` for Core, TLS listener `8883` (`tls_version tlsv1.2`). Server
certificate SAN: IP 10.230.254.63, IP 192.168.1.44.

**Core** (`./build/install/phoenix/bin/phoenix`, or `java -cp "build/install/phoenix/lib/*"
com.phoenix.App` in the crash run), started inside `script` with:

```text
-Dphoenix.advertiseAddress=192.168.1.44
-Dphoenix.mqtt.url=tcp://127.0.0.1:1883
-Dphoenix.mqtt.username=phoenix-core
-Dphoenix.mqtt.passwordFile=~/.phoenix/core-broker-password
-Dphoenix.mqtt.enrollmentTokenFile=~/.phoenix/enrollment-token
-Dphoenix.eventLog=~/phoenix-runs/<run id>/events.jsonl
```

plus the task timeout given per run below. Health policy at its defaults: `DEGRADED`
after 20 s, `OFFLINE` after 60 s without a heartbeat; recovery gives up after 60 s without
an eligible node.

**Linux agent** (`phoenix-linux-agent-v0.3.0.jar`):

```text
--broker 192.168.1.44:8883 --ca ~/.phoenix/ca.pem
--password-file ~/.phoenix/broker-password
--enrollment-token-file ~/.phoenix/enrollment-token
```

plus `--validation-hold 30` where given below.

**Android agent** (`tablet-a5` only): phoenix-android-agent 0.3.0, MQTT/TLS to
192.168.1.44:8883, the same CA and enrollment token.

## `2026-12-20-validation-01`

- Core task timeout: 12 s (default).
- Scenario 2 (2026-12-20), one change each, against a fresh Core: (a) `--password-file`
  holding `not-the-password`; (b) `--ca` of a throwaway self-signed CA
  (`openssl req -x509 … -subj /CN=not-phoenix-ca`); (c) `--broker 127.0.0.1:8883`, not in
  the certificate; (d) `--enrollment-token-file` holding `openssl rand -hex 24`.
- 2026-12-21: agent without hold until 02:13 IST, then `--validation-hold 30` (task-005,
  task-006).

## `2026-12-21-crash-reconciliation-01`

- Core task timeout: 180 s (`-Dphoenix.taskTimeoutSeconds=180`), so that `OFFLINE` (60 s)
  comes before the execution timeout.
- Linux agent with `--validation-hold 30` throughout; `kill -9` during the hold.
- `tablet-a5` joined before task-003.

## `2026-12-22-linux-matrix-01`

- Core task timeout: 12 s (default). Agent without hold, one process for the whole run.
- Duplicates injected through the broker as `phoenix-core` on 127.0.0.1:1883:
  `mosquitto_sub -C 1 -q 1` on `phoenix/v1/nodes/<device>/down/task` (scenario 12) and
  `…/up/result` (13b), then `mosquitto_pub -q 1 -f` of the captured message to the same
  topic. The captured files held a session token and were not kept.

## `2026-12-22-interruption-recovery-01` (discarded)

- Core task timeout: 12 s (default); agent with `--validation-hold 30`.

## `2026-12-22-interruption-recovery-02`

- Core task timeout: 60 s (`-Dphoenix.taskTimeoutSeconds=60`).
- Linux agent with `--validation-hold 30` at both starts; stopped with `Ctrl+C` during the
  hold of task-002, restarted about 70 s later.
- `tablet-a5` joined before task-003.
