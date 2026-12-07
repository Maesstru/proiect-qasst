# User stories — AuditLog Lab

Status: APPROVED  
Owner: Architecture & Documentation Agent  
Requirement IDs: REQ-001..012  
Approval reference: User approval in conversation, 2026-12-07  
Git revision: ce78875aba7e63aa353df08b3b252f27c79ee1e5 (HEAD when approval was recorded; approved document edits are uncommitted)

## STORY-001 — Run a reproducible security regression experiment

As a seminar participant, I want one documented command to run the same tests against baseline, controlled regression, and fixed audit-output behavior, so I can reproduce how tests detect the regression while checking audit usefulness.

Acceptance: REQ-001..009; observed reports and exit codes are archived per state and exact test IDs validated.

## STORY-002 — Inspect trustworthy seminar evidence

As a seminar author, I want generated results and curated sanitized excerpts tied to actual reports, so I can explain observed outcomes without exposing full sensitive-looking values in seminar artifacts.

Acceptance: REQ-008..012; results derive from JUnit reports, evidence paths resolve, and expected results are never represented as observed without a run.

## STORY-003 — Maintain the audit-output contract

As a maintainer, I want tests to verify rendered audit text contains useful allowlisted fields and excludes sensitive inputs, so future output changes can be checked against the contract.

Acceptance: REQ-002..007; production boundary allows only event type, outcome, request ID, while fault injection remains test-only.


