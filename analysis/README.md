# analysis/

One script per experiment. Each reads raw data from `data/raw/`, does all cleaning and
statistics itself, and writes its figures and tables to `paper/figures/`.

- Name scripts after the experiment: `analysis/<experiment>.py`.
- The docstring at the top lists the run ids the script reads and the figures it writes.
- Results are reported as median and interquartile range, never a mean without a spread.
- Rerunning a script reproduces its output exactly; fix the random seed where one is used.
