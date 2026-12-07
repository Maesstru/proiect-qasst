# ADR-001 | Pin the Java/Maven/JUnit toolchain

Status: APPROVED
Date: 2026-12-07
Owner: Architecture & Documentation Agent
Human approval reference: User approval in conversation, 2026-12-07
Supersedes / superseded by: None

Requirement IDs: REQ-001, REQ-009  
Git revision: Unavailable; project-root docs are outside the nested framework Git checkout.

## Context and constraints

The seminar project must use Java 17, Maven, and JUnit 5, pin build/dependency versions, and run consistently on Windows PowerShell and macOS/Linux. It has no production runtime dependencies beyond the JDK.

## Proposed / approved decision

Use Java 17, Maven Wrapper with Maven 3.10.2, JUnit Jupiter 5.14.5, Maven Compiler Plugin 3.16.0, and Maven Surefire Plugin 3.5.5. Check in wrapper scripts/configuration and pin the distribution URL. Keep JUnit in test scope.

## Options and trade-offs

1. Maven Wrapper with Maven 3.10.2 and pinned JUnit/plugins (recommended): consistent build version on both platforms; modest wrapper files and an initial Maven download.
2. System-installed Maven: simpler repository, but users may run different Maven versions.
3. Maven 3.9.16: maintained 3.9.x alternative, but 3.10.2 is now the official current Maven release.

## Consequences and risks

The wrapper makes build commands reproducible across platforms and records exact tool/dependency versions. Maven 3.10.2, JUnit 5.14.5, Compiler Plugin 3.16.0, and Surefire 3.5.5 are proposed based on official release pages current at draft time; users must approve before they become baseline. The project still requires a Java 17 JDK.

## References

- [Apache Maven downloads](https://maven.apache.org/download.cgi)
- [Apache Maven release history](https://maven.apache.org/docs/history.html)
- [JUnit 5.14.5 release notes](https://docs.junit.org/5.14.5/release-notes.html)
- [Maven Surefire plugins](https://maven.apache.org/surefire/maven-surefire-plugin/plugins.html)

## Impacted requirements, contracts and tasks

Impacts REQ-001 and REQ-009, FEATURE-001, FEATURE-002, TASK-001, and TASK-002. There is no API contract or migration.

## Validation / migration plan

Before implementation, approve the versions, verify the Maven Wrapper distribution URL/checksum, and confirm the exact Windows/macOS/Linux commands with the fixed build. No migration is needed.




