# Discovery log — AuditLog Lab

Status: APPROVED  
Owner: Architecture & Documentation Agent  
Human-provided scope: AuditLog Lab brief in conversation, 2026-12-07  
Repository revision at discovery: ce78875aba7e63aa353df08b3b252f27c79ee1e5

## Proposed decisions captured from the brief

| ID | Decision | Status | Impact |
|---|---|---|---|
| DEC-001 | Local Java 17, Maven, JUnit 5 project with pinned versions and in-memory demo state; no database, web server, external API, or real accounts. | Approved by user, 2026-12-07 | REQ-001..004 |
| DEC-002 | Simulate fictional sign-in and harmless preference update; fake token exists only as a logging-contract input. | Approved by user, 2026-12-07 | REQ-002..004 |
| DEC-003 | Allowlist event type, outcome, and request ID at the audit-output boundary; inspect rendered sink text. | Approved by user, 2026-12-07 | REQ-003..007 |
| DEC-004 | Run the same tests and inputs in baseline, test-only fault-injected regression, and fixed states. | Approved by user, 2026-12-07 | REQ-005..009 |
| DEC-005 | Preserve actual reports and run output; generate results Markdown/CSV from JUnit reports and provide sanitized excerpts. | Approved by user, 2026-12-07 | REQ-008..011 |
| DEC-006 | Deliver an English seminar handoff without LaTeX/PDF. | Approved by user, 2026-12-07 | REQ-010..012 |

## Open decision

DEC-007 — Baseline approval: Approved by the user in conversation on 2026-12-07.

## Interview state

The human supplied detailed operation scope, test IDs, expected run pattern, evidence requirements, environment, exclusions, and deliverables, and approved this scope in conversation on 2026-12-07. Expected results remain hypotheses, not observed outcomes.


