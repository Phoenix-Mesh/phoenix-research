# harness/

Runs benchmark workloads on Phoenix and on the systems it is compared with (k3s, k0s,
Oakestra), and collects what the experiments measure.

Planned contents: one runner per system behind a common interface, network emulation with
`tc netem` (delay and loss), and collectors for CPU, memory, network traffic and task
timings. Every run starts from a configuration file in [`record/runs/`](../record/README.md)
and writes to `data/raw/<run-id>/`.
