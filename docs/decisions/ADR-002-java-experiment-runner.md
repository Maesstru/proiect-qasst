# ADR-002 | Implement the three-state runner in Java

Status: PROPOSED
Date: 2026-12-07
Owner: Architecture & Documentation Agent
Human approval reference: Pending
Supersedes / superseded by: None
Requirement IDs: REQ-005, REQ-009..012  
Git revision: Unavailable; project-root docs are outside the nested framework Git checkout.

## Context and constraints

The experiment runner must invoke the same Maven/JUnit suite in three states, capture process exit codes/output, archive reports before overwrite, detect exact failed IDs/skips/missing reports, and generate artifacts on Windows and macOS/Linux.

## Proposed / approved decision

Implement tools/ExperimentRunner.java as a Java 17 source-file launcher. It invokes the Maven Wrapper as a subprocess for baseline, regression, and fixed, captures each process result, archives each run before starting the next, parses Surefire XML with JDK APIs, validates exact IDs/outcomes, and generates results.md/results.csv from those reports. Test-only state selection controls only the test output fixture; production code has no regression switch.

## Options and trade-offs

1. Java source-file runner (recommended): one implementation for both platforms and no additional language/runtime dependency beyond required Java 17; requires careful wrapper process invocation on Windows and POSIX.
2. Separate PowerShell and POSIX shell scripts: native to each platform, but duplicates process/report logic.
3. Python runner: concise XML and CSV support, but adds an unapproved prerequisite and dependency/version pinning.

## Consequences and risks

The runner is available with the required Java installation and maintains one cross-platform orchestration path. Windows invocation must use mvnw.cmd through cmd.exe; macOS/Linux invokes ./mvnw. The test fixture and state selector remain under test source and cannot affect the runnable application's behavior.

## Approval

Pending. No implementation task depending on this ADR is READY.

## Impacted requirements, contracts and tasks

Impacts REQ-005 and REQ-009..012, FEATURE-002, and TASK-002. There is no external API contract or database migration.

## Validation / migration plan

Test process invocation, exit-code capture, report archival, exact test-ID classification, generated results, and cross-platform commands against actual runs before the runner is accepted. No migration is needed.



