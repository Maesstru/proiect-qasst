# Product requirements — AuditLog Lab

Status: APPROVED  
Owner: Architecture & Documentation Agent  
Approval reference: User approval in conversation, 2026-12-07  
Git revision: ce78875aba7e63aa353df08b3b252f27c79ee1e5 (HEAD when approval was recorded; approved document edits are uncommitted)

| ID | Requirement | Acceptance reference |
|---|---|---|
| REQ-001 | Use Java 17, Maven, JUnit 5 and pinned versions; document Windows PowerShell and macOS/Linux; keep app/demo data in memory with no database, web server, external API, or real accounts. | README; build files |
| REQ-002 | Simulate fictional sign-in returning SUCCESS/DENIED and an in-memory harmless preference update. A deterministic fake session token is logging-contract input only; no real authentication/authorization. | SR-01..03 |
| REQ-003 | Emit one event per completed operation. Render event type (SIGN_IN or PROFILE_UPDATE), outcome, and request ID; exclude passwords, tokens, and raw request objects. Explicitly allowlist fields at the output boundary. | SR-04..06 |
| REQ-004 | Test actual rendered sink text, with an isolated sink per test. | SR-04..06 |
| REQ-005 | Use identical service logic, inputs, stable test IDs, and assertions in baseline, regression, fixed; vary only audit-output behavior. | Experiment reports |
| REQ-006 | Regression is a test-only fixture appending synthetic password/token markers; do not ship it in runnable app or expose a production flag. Label controlled fault injection, not an incident/external vulnerability. Document baseline/final serializer differences on tested inputs. | Source layout; docs |
| REQ-007 | Implement supplied SR-01..SR-06 and assertions exactly. Check expected event presence before sensitive-value absence. | JUnit tests |
| REQ-008 | Use deterministic distinctive dummy values; keep full log lines out of assertion failures; provide separate curated harmless-placeholder excerpts. | Tests; evidence |
| REQ-009 | Archive each original report before next run; capture exit codes; validate report presence, exact failed IDs, and skips. Distinguish assertion failure from compilation error, skip, missing report. Overall runner succeeds only on expected pattern. | Runner; evidence |
| REQ-010 | Generate results/results.md and results/results.csv from JUnit reports. Include environment, commands, method, expected/observed test matrix, totals, interpretation, limitations, and report-transfer sections. CSV columns: state, test_id, expected_status, observed_status, evidence_path. | Results |
| REQ-011 | Preserve original reports/run output for each state under results/evidence, plus sanitized cross-state excerpts. figure-notes.md provides caption and evidence selection with visible request ID and labeled dummy placeholder. | Evidence |
| REQ-012 | README has prerequisites, exact commands for PowerShell and macOS/Linux, and walkthrough. State limitations: only specified operations/fixtures/sink are covered; no certification of all logging paths or authentication security. No LaTeX/PDF. | README; results |

## Expected pattern — hypothesis only, not observed

| Test | baseline | regression | fixed |
|---|---|---|---|
| SR-01 | pass | pass | pass |
| SR-02 | pass | pass | pass |
| SR-03 | pass | pass | pass |
| SR-04 | pass | fail | pass |
| SR-05 | pass | fail | pass |
| SR-06 | pass | pass | pass |

Report actual outcomes; do not skip tests, relax assertions, or represent expected results as observed. If execution is blocked, mark affected results NOT RUN with the reason.


