# Contributing

## Workflow

Issues and pull requests follow the seven-step workflow in Phoenix Core's
[CONTRIBUTING.md](https://github.com/Phoenix-Mesh/phoenix/blob/main/CONTRIBUTING.md#workflow):
inspect, validate, scope, implement, test, review, merge. In short:

- Branches are named `<type>/<issue#>-<slug>`, for example `docs/2-experiment-record`.
- Pull request titles use a type prefix: `feat`, `fix`, `refactor`, `docs`, `test`, `ci`,
  `chore`, optionally with a scope, for example `docs(record): ...`. The prefix sets the
  pull request's label automatically.
- The body says `Closes Phoenix-Mesh/phoenix-research#<issue>`, or `Part of ...` when the
  issue needs several pull requests.
- References to other repositories are written in full, for example
  `Depends on Phoenix-Mesh/phoenix#70`.
- Squash-merge with the pull request title as the commit title, and list the change under
  Unreleased in [CHANGELOG.md](CHANGELOG.md) in the same pull request.

## Local checks

Run these before pushing; CI runs the same.

```bash
pip install -e ".[dev]"
ruff check .
pytest
```

For changes in `tracer/` (Java 21), also run `tracer/gradlew -p tracer build`.

## Experiment discipline

These rules make sure data collected now can still be trusted, and explained, months later.

1. **Plan before running.** An experiment issue states the question, the configurations,
   the number of repetitions and the figure or table it feeds before the first run.
2. **One run, one record.** Every run gets an id, `<date>-<experiment>-<nn>`, for example
   `2027-02-20-placement-03`, and one entry in [`record/record.md`](record/record.md): date,
   operator, the tag or commit of every component, the configuration file, the devices used
   and anything unusual.
3. **Configuration as files.** A run starts from a configuration file committed in this
   repository, never from options typed by hand.
4. **Raw data is never edited.** It goes to `data/raw/<run-id>/` exactly as produced.
   Cleaning, filtering and aggregation happen in analysis scripts.
5. **Figures come from scripts.** `analysis/<experiment>.py` turns raw data into
   `paper/figures/`. Rerunning it reproduces the figure exactly; figures are never edited by
   hand.

A run that went wrong is still recorded, with what went wrong. It is excluded from analysis
by the script, with the reason in a comment, not by deleting its data.

## Data size

Raw data files are compressed (`.jsonl.gz`, `.csv.gz`) and stay under 50 MB each; CI
rejects larger files. Larger datasets are attached to a GitHub release, and
[`data/README.md`](data/README.md) says where each one is.

## Fairness when comparing systems

When Phoenix is compared with another orchestrator, every system runs on the same machines
with the same workload code, configurations and environment are recorded with the run, and
any run that uses more agents than physical devices (several agents on one machine) says so
in its record and in every table or figure that uses it.
