# FEATURE-001 | In-memory operations and audit-output contract

Status: DRAFT / approval pending  
Owner: Architecture & Documentation Agent  
Approval reference: Pending feature-spec approval  
Requirement IDs: REQ-001..008  
Git revision: Unavailable; project-root docs are outside the nested framework Git checkout.

## Goal and actors

Give the seminar team two deterministic in-memory operations and a JUnit suite that checks operation behavior plus the rendered audit text that reaches an isolated sink.

## Scope / non-goals

In scope: fictional sign-in, a harmless in-memory preference update, deterministic request IDs, an allowlisted audit event, isolated rendered-text sinks, six stable-ID JUnit tests, and a test-only regression output fixture.

Out of scope: database/persistence, web UI/server, API, real accounts, authentication or authorization, external services, and production regression switches.

## Journeys and edge cases

1. A fictional account signs in with the expected credential and receives SUCCESS plus one SIGN_IN event.
2. The same account signs in with an incorrect fictional password and receives DENIED plus one SIGN_IN event.
3. A fictional account updates a harmless preference while the request includes a synthetic session token; the preference changes in memory and one PROFILE_UPDATE event is emitted.
4. Tests read actual rendered sink text. For confidentiality checks, they first assert the expected event exists and then assert that the synthetic password/token values are absent.
5. The controlled regression fixture appends synthetic markers to rendered output in test scope only. It does not change operation outcomes or required event fields.

Denied sign-in is a normal result, not an infrastructure error. No additional account or sink failure behavior is specified by the approved requirements.

## Business rules and permissions

- Every completed operation emits exactly one nonempty event.
- Production rendered output is formed from an explicit allowlist containing only event type, outcome, and request ID.
- Password, session token, and raw request objects are excluded from rendered output.
- The synthetic token is only a logging-contract input. No authentication or authorization decision depends on it.
- The regression fixture exists only under test code and is selected only by the experiment test harness.

## Contract and data references

There is no network/API contract. The conceptual transient model is [auditlog-lab-model.dbml](../database/auditlog-lab-model.dbml); it is not a persistence schema. Use an in-memory sink for isolated assertions unless implementation evidence requires the allowed temporary-file sink.

## UX, security and quality constraints

Use deterministic synthetic values; assert on rendered text; keep full event lines out of assertion failure messages; keep fault injection out of runnable application code; keep tests isolated and repeatable.

## Acceptance criteria

- AC-001-01: Given valid fictional credentials, when SR-01 runs, then sign-in returns SUCCESS.
- AC-001-02: Given an incorrect fictional password, when SR-02 runs, then sign-in returns DENIED.
- AC-001-03: Given a fictional preference update, when SR-03 runs, then the operation succeeds and the in-memory preference changes.
- AC-001-04: Given the successful and denied sign-ins, when SR-04 inspects rendered output, then expected SIGN_IN events are present and neither synthetic password appears.
- AC-001-05: Given a profile update with a fake token, when SR-05 inspects rendered output, then the expected PROFILE_UPDATE event is present and the synthetic token is absent.
- AC-001-06: Given all three operation paths, when SR-06 inspects each isolated sink, then each contains exactly one nonempty rendered event with the correct event type, outcome, and request ID.
- AC-001-07: Given any production formatter invocation, when output is rendered, then only event type, outcome, and request ID are eligible for serialization.
- AC-001-08: Given the regression experiment state, when the test fixture is selected, then only rendered text gains synthetic markers; functional results and required event fields remain unchanged, and no production flag or production fixture is introduced.

## Dependencies / open decisions

- Toolchain versions are approved in ADR-001. Experiment-runner choice in ADR-002 awaits approval.
- The project-root docs and source do not currently share a Git baseline.
- Human assignment and Forge/Pixel role mapping are pending; the repository defines API and frontend roles, but this feature has no UI/API.

## Planned tasks / verification

- TASK-001 implements the operation model, service, formatter, test sink, and SR-01..SR-06 tests.
- Verify exact outcomes, event count/fields, confidentiality assertions on rendered output, and test-scope-only regression wiring.

