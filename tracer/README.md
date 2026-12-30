# tracer/

Exports an execution trace of a running Phoenix Core (calls, field writes, object creation)
as CSV with the columns of a JIVE trace, for the pattern-detection pipeline in
[`patterns/`](../patterns/README.md).

It attaches to Core's JVM with the Java Debug Interface, which is part of the JDK. Core is
not changed.

## Run

Build Core (`./gradlew installDist` in its repository) and the tracer, then start Core
through the script. Every run gets a new folder.

```bash
tracer/gradlew -p tracer installDist
ADDRESS=192.168.1.44 tracer/trace-core.sh traced ~/phoenix-runs/2026-12-24-tracer-spike-02
```

Connect an agent, press **D** for each task, wait for `SUCCESS`, quit with **Q**. A run
without the tracer (`plain`) is the baseline for the slowdown. Check a run before using it:

```bash
python tracer/check_trace.py ~/phoenix-runs/<traced run> ~/phoenix-runs/<plain run>
```

Core must run with its console: tasks are submitted with a key, and a headless Core has no
other way to receive one.

## Format

`thread,id,source,line,type,info`, as defined in Mohan et al. (2024), section 3.2:

| Type | `info` |
| --- | --- |
| Type Load | `class=C` |
| New Object | `object=C:1` |
| Method Call | `caller=A:1#m:1, target=B:1#n:3` |
| Method Exit | `returner=B:1#n:3, value=<void>` |
| Field Write | `context=A:1, field=B:1` |
| Variable Write (parameters) | `context=B:1#n:3, name=value` |
| Method Entered, Method Returned | empty |

`C:2` is the second object of class C seen in the trace, `#n:3` the third invocation of `n`
on that object. A class without a number is the class itself (static methods and fields).
`SYSTEM` is any caller outside `com.phoenix`.

## What it does not record

- Returned values, only `<void>`, `<value>` or `<exception>`.
- The text of strings, only `String`: they can hold session tokens and passwords.
- What is added to a collection. A field that holds a map shows the map, not its entries.
- Who created an object that Guice built: the caller is `SYSTEM`.
- Field reads, local variables and line steps.

Entries and returns are breakpoints on `com.phoenix` methods. JDI's own method events were
tried first: the JVM then reports every method it runs, the JDK's included, before the class
filter applies, and Core became too slow for an agent to register.
