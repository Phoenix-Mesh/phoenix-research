# patterns/

Detects design-pattern roles (Strategy, Adapter/Bridge, Observer) in Phoenix Core from its
execution traces and source code, using a declarative approach: traces and source facts are
loaded into SQLite and each pattern is a query.

Planned contents: the source parser, the trace loader, relation extraction, the pattern
specifications, and `ground-truth/`, the expected roles annotated independently by two team
members before the detector is run.
