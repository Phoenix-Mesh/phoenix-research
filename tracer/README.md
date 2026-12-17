# tracer/

Exports execution traces (method entry and exit, field writes, object creation) from a
running Phoenix Core, in the CSV format the pattern-detection pipeline in
[`patterns/`](../patterns/README.md) reads.

Phoenix Core runs on Java 21, so this is a Java project with its own Gradle build. It is
created by the tracing spike, which also records the chosen tracer, its blind spots and its
cost in `DECISION.md`. CI builds it with `./gradlew -p tracer build` from then on.
