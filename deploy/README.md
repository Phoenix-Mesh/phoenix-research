# deploy/

How the comparison systems are installed on the testbed, and the container image of the
benchmark workloads.

| Path | Contents |
| --- | --- |
| `k3s/`, `k0s/`, `oakestra/` | `INSTALL.md` with pinned versions, exact commands and every problem met |
| `images/` | Dockerfile packaging the same workload code the Phoenix agents run |
| `DECISION.md` | Which systems and versions the benchmark uses, and why |

Phoenix itself is deployed from its own repositories, at the tags named in each run record.
