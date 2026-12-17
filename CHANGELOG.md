# Changelog

All notable changes to phoenix-research. Releases are tagged when the evaluation they
support is complete; until then, changes are listed under Unreleased.

## [Unreleased]

### Added

- Repository layout: `record/`, `tracer/`, `patterns/`, `placement/`, `harness/`, `deploy/`,
  `data/`, `analysis/` and `paper/`, each with a README saying what belongs there.
- Python tooling in `pyproject.toml` (Python 3.10+; pandas, matplotlib and SciPy; ruff and
  pytest for development).
- CI: ruff and pytest on Python 3.10 and 3.13, and repository hygiene checks (tracked build
  output, files over 50 MB, whitespace). Pull request labelling and Dependabot as in Phoenix
  Core.
- README and CONTRIBUTING, including the experiment discipline.
