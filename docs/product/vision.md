# Product vision — AuditLog Lab

Status: APPROVED  
Owner: Architecture & Documentation Agent  
Requirement IDs: REQ-001..012  
Approval reference: User approval in conversation, 2026-12-07  
Git revision: ce78875aba7e63aa353df08b3b252f27c79ee1e5 (HEAD when approval was recorded; approved document edits are uncommitted)

## Problem and audience

A three-person seminar team needs a small, reproducible demonstration of whether automated regression tests catch sensitive dummy values reappearing in rendered audit output while preserving useful troubleshooting fields.

## Intended outcome

One documented runner executes the same six stable-ID tests against baseline, controlled regression, and fixed states. It preserves actual reports and run output, distinguishes expected assertion failures from execution/reporting problems, and produces evidence-based English results for a later seminar report.

## MVP

A local Java 17 Maven/JUnit 5 project with two in-memory fictional operations, an explicit audit-field allowlist, isolated sinks, a test-only fault-injection fixture, a three-state runner, and generated Markdown/CSV/evidence deliverables.

## Non-goals

Real authentication or authorization, real accounts, database, web server, external API, persistent demo state, claims about external incidents, LaTeX, and PDF.

## Success signals

All three actual test runs and reports are captured; the runner validates exact per-test results and differentiates failures from compilation, skip, and report errors; results artifacts reflect the reports; and a normal Maven test run passes on the fixed implementation.


