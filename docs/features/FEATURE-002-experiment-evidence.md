# FEATURE-002 | Three-state experiment and evidence pipeline

Status: DRAFT / approval pending  
Owner: Architecture & Documentation Agent  
Approval reference: Pending feature-spec approval  
Requirement IDs: REQ-005..012  
Git revision: Unavailable; project-root docs are outside the nested framework Git checkout.

## Goal and actors

Let the seminar team run one reproducible experiment across baseline, controlled regression, and fixed output behavior, and produce report-backed, sanitized evidence for a later seminar report.

## Scope / non-goals

In scope: one cross-platform runner; three separate Maven/JUnit invocations of the same suite, test inputs, and IDs; process exit capture; archive-before-next-run report handling; exact result-pattern validation; results Markdown/CSV; evidence archive and sanitized excerpts; Windows/macOS/Linux instructions.

Out of scope: publishing evidence externally, a database, web interface, external services, real security incident claims, LaTeX, and PDF.

## Journeys and edge cases

1. The runner starts baseline, captures its exit code/output and original JUnit XML, then archives them before the next Maven invocation.
2. It repeats that sequence for regression and fixed. Each state uses the same service/test implementation; only test-scope audit-output behavior changes.
3. The runner validates that each report exists, all six test IDs are accounted for, no test was skipped, and regression failures are exactly SR-04 and SR-05. Compilation failures, absent reports, skips, unexpected failed IDs, or wrong exit patterns make the experiment unsuccessful.
4. The runner generates Markdown and CSV from archived JUnit reports, never from hard-coded totals. If runs cannot be completed, results are NOT RUN with the actual reason.
5. Evidence includes original reports and run output per state, plus short sanitized excerpts for the same event with request ID visible and sensitive values replaced by labeled dummy placeholders.

The expected pass/fail pattern is a hypothesis from the approved requirements; results must reflect actual JUnit reports.

## Business rules and permissions

- Regression nonzero exit is acceptable only when JUnit reports show the exact expected assertion failures and all other validation passes.
- The overall runner succeeds only if all three runs, reports, per-ID results, skip checks, and archived evidence match the required pattern.
- The runner does not enable fault injection in runnable application code.
- No special user roles or permissions exist in this local project.

## Contract and data references

The runner consumes Maven process status/output and JUnit XML; it emits files under results/. The JUnit report is authoritative for test statuses. The test-specific sanitizer emits only curated excerpts, not full raw event lines.

## UX, security and quality constraints

Provide exact PowerShell and macOS/Linux commands. Preserve process exit codes and original reports. Keep raw synthetic sensitive values out of curated excerpts and failure messages. State clearly that the demonstration covers only the specified operations, fixture, and sink, and does not certify every logging path or authentication security.

## Acceptance criteria

- AC-002-01: Given the approved project, when the experiment runner starts, then it runs the same six tests, inputs, and assertions in baseline, regression, and fixed order.
- AC-002-02: Given each Maven process, when it exits, then the runner records its exit code and archives run output plus JUnit reports before starting the next state.
- AC-002-03: Given the three reports, when the runner validates them, then it distinguishes compilation failure, missing/invalid report, skipped tests, expected assertion failures, and unexpected failed IDs; exact expected failures are only SR-04 and SR-05 in regression.
- AC-002-04: Given actual JUnit XML, when results are generated, then results.md and results.csv contain actual observed statuses and pass/fail/skip totals; CSV has one row per state/test and the required columns.
- AC-002-05: Given all three runs, when evidence is archived, then original reports and output exist per state, with sanitized cross-state excerpts and figure-notes.md showing the same scenario, visible request ID, and labeled dummy placeholders.
- AC-002-06: Given the fixed implementation, when a normal Maven test command runs, then all six tests pass.
- AC-002-07: Given the README, when a seminar participant follows it on Windows PowerShell or macOS/Linux, then prerequisites, exact commands, and a short demo walkthrough are present.
- AC-002-08: Given results.md, when a team member transfers it to the later report, then it is organized under Experimental Setup, Results, and Conclusions and includes the required limitation paragraph.

## Dependencies / open decisions

- Depends on FEATURE-001 / TASK-001.
- ADR-001 (pinned toolchain) is approved. ADR-002 (runner implementation) awaits approval.
- No root Git baseline exists for the approved docs; task records therefore remain DRAFT.
- Human assignment and Forge/Pixel role mapping are pending. The repository has no frontend role work in this feature.

## Planned tasks / verification

- TASK-002 implements the runner, report validation/generation, evidence layout, and README walkthrough after TASK-001.
- Verify all expected outputs derive from archived reports and preserve actual observed deviations.

