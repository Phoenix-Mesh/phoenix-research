# Changelog

All notable changes to phoenix-research. Releases are tagged when the evaluation they
support is complete; until then, changes are listed under Unreleased.

## [Unreleased]

### Added

- `tracer/`: exports an execution trace of a running Phoenix Core in the columns of a JIVE
  trace, through the Java Debug Interface; `trace-core.sh` starts Core traced or plain, and
  `check_trace.py` checks a trace against Core's event log. CI builds it on Java 21.
- `tracer/DECISION.md`: the JDI exporter is the tracer for the pattern validation, with its
  limits and what the pattern pipeline must handle. Runs `2026-12-30-tracer-spike-01` to
  `-05` are in the record; trace size and tracing slowdown can now be measured.
- Repository layout: `record/`, `tracer/`, `patterns/`, `placement/`, `harness/`, `deploy/`,
  `data/`, `analysis/` and `paper/`, each with a README saying what belongs there.
- Python tooling in `pyproject.toml` (Python 3.10+; pandas, matplotlib and SciPy; ruff and
  pytest for development).
- CI: ruff and pytest on Python 3.10 and 3.13, and repository hygiene checks (tracked build
  output, files over 50 MB, whitespace). Pull request labelling and Dependabot as in Phoenix
  Core.
- README and CONTRIBUTING, including the experiment discipline.
- Experiment record: `record/record.md` (run log, with the v0.3.0 validation runs added as
  reconstructed entries), `record/testbed.md` (device and network inventory, benchmark
  testbed) and `record/measurements.md` (every metric, its method, and the issue that makes
  it measurable).
