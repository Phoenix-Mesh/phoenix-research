# Android agent validation, 23 December 2026

Configuration of the five runs of Phoenix-Mesh/phoenix-android-agent#16, recorded
from the operator's terminal sessions. Options were typed by hand; nothing here is a file that
was loaded. Paths are on `control-1`, which was also `linux-1`. Secrets are files and are not
reproduced.

## Common to all runs

**Broker:** Mosquitto 2.1.2 as in [the Linux validation](2026-12-linux-validation.md), with
`persistent_client_expiration 1h` added before the first run, as in Core's shipped
configuration. Server certificate SAN: IP 10.230.254.63, IP 192.168.1.44.

**Core** (`./build/install/phoenix/bin/phoenix`, `3896962`), started inside `script` with:

```text
-Dphoenix.advertiseAddress=192.168.1.44
-Dphoenix.mqtt.url=tcp://127.0.0.1:1883
-Dphoenix.mqtt.username=phoenix-core
-Dphoenix.mqtt.passwordFile=~/.phoenix/core-broker-password
-Dphoenix.mqtt.enrollmentTokenFile=~/.phoenix/enrollment-token
-Dphoenix.eventLog=~/phoenix-runs/<folder>/events.jsonl
-Dphoenix.eventLog.heartbeatEvery=1
```

The task timeout is the default 12 s except in run 05. Health policy at its defaults:
`DEGRADED` after 20 s, `OFFLINE` after 60 s without a heartbeat; recovery gives up after 60 s
without an eligible node.

**Android agent** 0.3.0: MQTT/TLS to `ssl://192.168.1.44:8883`, the Phoenix CA, one broker
account per device, enrollment token, validation hold 0 unless given below.

**Linux agent** 0.3.0 (`phoenix-linux-agent-v0.3.0.jar`), runs 02 and 04 only:

```text
--broker 192.168.1.44:8883 --ca ~/.phoenix/ca.pem
--password-file ~/.phoenix/broker-password
--enrollment-token-file ~/.phoenix/enrollment-token
```

## `2026-12-23-validation-01` (tablet, scenarios 1–10)

- Scenario 2, one change each, against a fresh Core: (a) a changed broker password; (b) a
  throwaway self-signed CA; (c) broker address `192.168.1.44.nip.io`; (d) the enrollment token
  with one character changed.
- Scenario 9: **Disconnect**, then airplane mode. 10c: force-stop.

## `2026-12-23-validation-02` (phone, scenarios 1–14)

- Scenario 2 as above, except (c) broker address 192.168.1.45, a temporary second address of
  the control node.
- Scenario 9: Wi-Fi off, then airplane mode. 10c: `adb shell am force-stop`.
- Scenario 11: hold 30 s for task-004, force-stop during the hold, reopened with hold 0.
- Scenarios 12 and 13b: messages captured and published again through the broker as
  `phoenix-core`. Scenario 14: Linux agent stopped with `Ctrl+C` after task-007.
- The app was not exempt from battery optimization.

## `2026-12-23-validation-03` (tablet, scenario 11)

- Hold 30 s, `adb shell am force-stop` during the hold, reopened with hold 0.

## `2026-12-23-validation-04` (tablet, scenarios 12–14)

- Hold 0. Duplicates as in run 02. Linux agent stopped with `Ctrl+C` after task-004 and started
  again after task-005.

## `2026-12-23-validation-05` (tablet, not cited)

- Core task timeout: 90 s (`-Dphoenix.taskTimeoutSeconds=90`); hold 30 s, then 0.
