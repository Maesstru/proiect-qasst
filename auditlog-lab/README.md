# AuditLog Lab

AuditLog Lab is a small, local seminar experiment about regression tests for audit output. It simulates fictional sign-in and profile-preference operations entirely in memory. The session token is a synthetic logging-contract input; the project does not implement real authentication or authorization. The regression state is a controlled fault-injection experiment, not evidence of an incident or a vulnerability in an external system.

## Prerequisites

- JDK 17 (Java 17 language/API compatibility is set in `pom.xml`).
- Internet access the first time Maven Wrapper downloads Maven 3.9.11 and Maven resolves the pinned JUnit/plugins.
- No database, web server, external API, or real account is used.

Pinned versions: Maven 3.9.11, JUnit Jupiter 5.10.0, Maven Resources Plugin 3.3.1, Maven Compiler Plugin 3.13.0, Maven Surefire Plugin 3.5.5.

## Run on Windows PowerShell

```powershell
.\mvnw.cmd test
java tools/ExperimentRunner.java
```

## Run on macOS/Linux

```sh
chmod +x mvnw
./mvnw test
java tools/ExperimentRunner.java
```

The normal Maven test command runs the fixed production formatter behavior. The experiment runner invokes the identical test suite in `baseline`, `regression`, `fixed` order, captures every Maven process exit code and output, archives each JUnit report before starting the next run, validates the exact test IDs and expected failure set, then generates the results files from the archived XML reports. It exits successfully only if all three reports match the expected pattern and no test is skipped. The three sanitized comparison excerpts are extracted from test output embedded in those JUnit reports.

## Short demo walkthrough

1. Run the normal test command and point out the allowlisted `eventType`, `outcome`, and `requestId` fields.
2. Run the experiment runner. Baseline and fixed use the production formatter. The regression behavior is added by a test-scope sink adapter after formatting; it appends deterministic fake password/token markers without changing operation results or required event fields.
3. Open `results/results.md` and `results/results.csv` for report-derived outcomes, then compare the curated, sanitized excerpts under `results/evidence/sanitized-excerpts/`. Raw JUnit reports and process output are retained per state under `results/evidence/`.

The baseline and fixed serializers are the same production formatter on the tested inputs, so they produce identical event text. The regression adapter alone changes rendered output in test scope. No regression flag or fixture is included in runnable application code.
