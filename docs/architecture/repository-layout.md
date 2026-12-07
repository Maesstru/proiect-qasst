# Repository ownership and proposed layout

Status: DRAFT / proposed layout pending approval  
Owner: Architecture & Documentation Agent  
Requirement IDs: REQ-001..012  
Approval reference: Pending architecture approval  
Git revision: Unavailable; project-root docs are outside the nested framework Git checkout.

## Project-root layout proposal

- pom.xml, .mvn/wrapper/, mvnw, mvnw.cmd: pinned Maven build and wrapper.
- src/main/java/: fictional in-memory operations, fixture model, and production allowlist formatter.
- src/test/java/: SR-01..SR-06 tests, isolated rendered-text sink, regression-only fault injector, and curated sanitized excerpt fixture.
- tools/ExperimentRunner.java: cross-platform Java source-file runner and JUnit XML report processor.
- results/: generated Markdown/CSV and per-state evidence; report outputs are generated from actual runs.
- docs/: approved product requirements and architecture; feature specs and ADRs remain drafts until approved.
- agentic-dev-framework/: agent roles, workflows, and task records; this is the current nested Git checkout, not the project root.

## Ownership proposal

| Area | Proposed owner | Write paths |
|---|---|---|
| Domain operations, formatter, fixture state, tests | API Development Agent | pom.xml, .mvn/wrapper/, mvnw*, src/main/java/**, src/test/java/** |
| Experiment runner, evidence, README | Human-assigned Java/tooling developer | tools/**, results/**, README.md |
| Frontend | None | No UI or client exists in approved scope. |
| Authoritative docs/contracts | Architecture, with human approval for material decisions | docs/** |

Forge and Pixel do not appear in the repository role configuration. Human mapping/assignment is pending. The project root currently has no Git repository, so this proposed layout does not yet have a commit baseline.
