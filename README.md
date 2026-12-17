# phoenix-research

Evaluation, trace validation and benchmark artifact for
[Phoenix](https://github.com/Phoenix-Mesh/phoenix), a lightweight orchestrator for
heterogeneous and legacy edge devices.

Everything that produces evidence about Phoenix lives here: the experiment record, the
execution tracer and design-pattern pipeline, the benchmark harness, the deployments of the
systems Phoenix is compared with (k3s, k0s, Oakestra), raw data, analysis scripts and the
figures they generate. Nothing in this repository is needed to run Phoenix.

## How it relates to the other repositories

| Repository | Holds | Used here as |
| --- | --- | --- |
| [phoenix](https://github.com/Phoenix-Mesh/phoenix) | Core (Java 21), protocol specifications, Python client | The system under test, pinned by tag |
| [phoenix-android-agent](https://github.com/Phoenix-Mesh/phoenix-android-agent) | Android node agent | Worker on Android devices, pinned by tag |
| [phoenix-linux-agent](https://github.com/Phoenix-Mesh/phoenix-linux-agent) | Linux node agent (Java 11+) | Worker on Linux machines, pinned by tag |
| [phoenix-mesh.github.io](https://github.com/Phoenix-Mesh/phoenix-mesh.github.io) | Documentation site | Where results are summarised for readers |

Every recorded run names the tag or commit of each component it used, so any result can be
traced back to the exact code that produced it.

## Layout

| Path | Contents | Language |
| --- | --- | --- |
| [`record/`](record/README.md) | Run log, testbed inventory, measurement plan | Markdown |
| [`tracer/`](tracer/README.md) | Execution-trace exporter for a running Phoenix Core | Java (Gradle) |
| [`patterns/`](patterns/README.md) | Design-pattern detection from traces and source | Python |
| [`placement/`](placement/README.md) | Offline placement optimiser and snapshot replay | Python |
| [`harness/`](harness/README.md) | Benchmark runners, network emulation, collectors | Python |
| [`deploy/`](deploy/README.md) | Installation notes for k3s, k0s, Oakestra; workload images | Shell, Docker |
| [`data/`](data/README.md) | Raw data, exactly as produced | JSONL, CSV |
| [`analysis/`](analysis/README.md) | One script per experiment, raw data to figures | Python |
| [`paper/`](paper/README.md) | Generated figures for the paper | — |

## Running an analysis

Requires Python 3.10 or newer.

```bash
python -m venv .venv && . .venv/bin/activate
pip install -e ".[dev]"
python analysis/<experiment>.py          # reads data/raw/, writes paper/figures/
```

Each analysis script documents which runs it reads. Rerunning it reproduces its figures
exactly.

## Checks

```bash
ruff check .
pytest
```

CI runs both on every pull request and every push to `main`.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). The workflow is the same as in Phoenix Core, plus a
few rules that keep experiment data trustworthy.

## License

[Apache License, Version 2.0](LICENSE).
