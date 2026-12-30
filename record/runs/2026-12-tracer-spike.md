# Tracer spike, 30 December 2026

Configuration of `2026-12-30-tracer-spike-01` to `-05`. Every run was started by
`tracer/trace-core.sh`, which writes the options it used to `run.txt` in the run's folder.

```bash
ADDRESS=192.168.1.47 tracer/trace-core.sh plain  ~/phoenix-runs/2026-12-30-tracer-spike-01
ADDRESS=192.168.1.47 tracer/trace-core.sh traced ~/phoenix-runs/2026-12-30-tracer-spike-02   # to -05
```

- **Core:** task timeout 60 s, every heartbeat logged, default health policy (`DEGRADED`
  after 20 s, `OFFLINE` after 60 s), console on. Broker on the same machine, 127.0.0.1:1883.
- **Linux agent:** `phoenix-linux-agent-v0.3.0.jar` on the same machine, MQTT/TLS to
  192.168.1.47:8883, no validation hold.
- **Workload:** key **D** ten times, each after the previous task's `SUCCESS`
  (Monte-Carlo-Pi, 2 CPU, 512 MB).
- **Traced:** classes in `com.phoenix`, without `com.phoenix.tui`.
- **spike-05 only:** after the tasks the agent was stopped until the node was `OFFLINE`,
  started again, and stopped again until `OFFLINE`.
