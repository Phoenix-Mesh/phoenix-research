# Decision: which tracer the pattern validation uses

Outcome of the tracing spike (#3), 30 December 2026.

**The JDI exporter in this folder.** It traces Phoenix Core on Java 21 without changing
Core, writes the layout of a JIVE export, and its traces agree with Core's own event log.

## Evidence

Core `3896962`, OpenJDK 21.0.13.1, one Linux agent over MQTT/TLS, ten Monte Carlo tasks
submitted one at a time. Runs are in [`record/record.md`](../record/record.md), data in
`data/raw/<run id>/`.

| | spike-01 | spike-02 | spike-03 | spike-04 | spike-05 |
| --- | --- | --- | --- | --- | --- |
| Mode | plain | tracer failed | traced | traced | traced |
| Tasks succeeded | 10 | 10, untraced | 10 | 10 | 10 |
| Methods entered = left | – | – | 21,887 | 15,609 | 60,871 |
| Every logged event in the trace | – | – | yes | yes | yes (98) |
| Trace events | – | – | 100,333 | 73,675 | 256,764 |
| Median time per task | 44 ms | – | 370 ms | 365 ms | 372 ms |
| Slowdown | 1 | – | 8.4 × | 8.3 × | 8.4 × |
| Node went `OFFLINE` | no | no | no | no | twice |

- **Same as JIVE.** For the prototype's `Strategy` program, the 61 rows for calls, returns,
  object creations and field writes are the same as in JIVE's export and in the same order,
  apart from returned values.
- **Readable by the prototype.** Its `csv_parser.py` reads a Core trace without a warning.

## Alternatives

- **JIVE.** Not tried on Core. It is an Eclipse plug-in whose installation page asks for
  JDK 8, and Core needs Java 21. Since the exporter writes the same layout, nothing later
  depends on JIVE.
- **JDI method entry and exit events.** Tried first and rejected. The JVM reports every
  method it runs, the JDK's included, before the class filter applies. Core became so slow
  that the agent's registration timed out and all ten tasks stayed `WAITING`.
- **A bytecode agent** (for example ByteBuddy). Not needed. It remains the fallback if a
  scenario cannot tolerate the slowdown.

## Limits of a trace

- **Core runs about 8 times slower.** A trace shows what Core does, never how fast. A run
  counts only if `check_trace.py` passes: a slowed Core can behave differently.
- **Size follows time, not only tasks.** The console reads Core's state at every redraw, on
  thread `main`. The same ten tasks gave 73,675 events in a short run and 256,764 in one of
  11 minutes. `check_trace.py` therefore also counts events without that thread.
- **The console flickers while traced.** It clears and repaints the terminal for every
  frame. Measured on another machine, a repaint takes 0.6 ms normally and 38 ms traced, long
  enough to see. Results are not affected.
- Static initialisers are not recorded as calls; JIVE records them.
- See also "What it does not record" in [README.md](README.md).

## What the pattern pipeline must handle

Found by running the prototype detector on a rehearsal trace of the same Core commit
(62,994 events, 13,293 calls, 10 threads; made outside the testbed, not archived).

1. **Threads.** The prototype keeps one call stack for the whole trace. With interleaved
   threads, 7,724 of 13,293 calls (58 %) get another caller than with one stack per thread.
2. **Size.** The prototype compares every pair of calls, for every method name: about two
   billion steps here. It was stopped after 150 s. Comparing distinct objects and only the
   methods they share takes less than a second.
3. **Collections.** `AdapterRegistry.adaptersByType` and
   `NodeHealthMonitor.offlineListeners` hold a map and a list. The trace shows the
   collection, not the adapters and listeners in it, so containment cannot be derived from
   field writes alone. The calls through them are visible.
4. **Dependency injection.** Guice creates the objects, so their creator is `SYSTEM`. A
   specification that needs the client to create the context and the strategy cannot match.
5. **One implementation per run.** The Strategy specification needs two implementations of
   an interface in one trace. Core uses one scheduler and one cost model per run. With 1 and
   2 fixed, the prototype finds no Strategy in Core.
6. **Calls through library code.** For 5,279 calls (40 %) the direct caller is the JDK or a
   library, written `SYSTEM`. The enclosing Phoenix method is still on the thread's stack.
7. **Classes and objects.** The prototype reads the class `X` as the object `X:1`. This is
   why it misses the Singleton example: JIVE's trace does contain the write to the static
   field, but the query requires class and object to differ. Keeping them apart finds it.
8. **False Singletons.** With 1 and 2 fixed, the Singleton query returns 132 rows for Core,
   among them ordinary first instances.

Items 3 to 5 come from how modern Java programs are built, not from Phoenix. They are
candidates for the paper's contribution to the approach of Mohan et al. (2024).
