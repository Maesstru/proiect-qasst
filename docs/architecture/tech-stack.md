# Technology stack — AuditLog Lab

Status: DRAFT / toolchain pins approved; runner choice pending  
Owner: Architecture & Documentation Agent  
Requirement IDs: REQ-001, REQ-005, REQ-009..012  
Approval reference: ADR-001 approved by user in conversation, 2026-12-07; ADR-002 pending  
Git revision: Unavailable; project-root docs are outside the nested framework Git checkout.

## Proposed pins

- Runtime/compiler target: Java 17.
- Maven distribution via Maven Wrapper: 3.10.2.
- JUnit Jupiter: 5.14.5.
- Maven Compiler Plugin: 3.16.0.
- Maven Surefire Plugin: 3.5.5, for JUnit execution and XML reports.
- Runner: Java 17 source-file launcher using only JDK APIs, invoking the checked-in Maven Wrapper. This avoids separate PowerShell/Bash implementations and extra Python/runtime requirements.
- Application dependencies: no runtime library is required by the approved scope; JUnit is test scope.

The proposed Maven/JUnit/plugin versions are current release versions in the official project sources at the time of this draft: [Maven downloads](https://maven.apache.org/download.cgi), [JUnit 5.14.5 release notes](https://docs.junit.org/5.14.5/release-notes.html), and [Maven Surefire plugin list](https://maven.apache.org/surefire/maven-surefire-plugin/plugins.html). Versions remain proposals until ADR-001 is approved.

## Commands

- Windows PowerShell: .\mvnw.cmd test
- macOS/Linux: ./mvnw test
- Experiment runner (both platforms): java tools/ExperimentRunner.java

## Rationale and alternatives

Maven Wrapper gives both platforms the same Maven distribution. JUnit 5 is required by REQ-001. The Java runner can launch Maven Wrapper on either platform, capture subprocess exit codes/output, and parse Surefire XML using JDK APIs. Alternatives are a system-installed Maven (less reproducible), separate PowerShell and POSIX runners (two implementations to keep consistent), or adding Python (extra prerequisite).

## Open decision

Approve ADR-001 pins and ADR-002 runner choice before implementation tasks can move to READY.

