# AuditLog Lab experiment results

Generated from archived JUnit XML by `tools/ExperimentRunner.java`. Report date: 2026-12-07T14:38:57.382648600Z.

## Experimental Setup

The experiment runs the same Java 17-compatible service and six JUnit 5 tests in three separate Maven processes. Java detected for this run: `21.0.12`; OS: `Windows 11`. Maven Wrapper pins Maven 3.9.11, JUnit Jupiter is pinned at 5.10.0, Maven Resources Plugin at 3.3.1, Maven Compiler Plugin at 3.13.0, and Surefire at 3.5.5. On this Windows run, the normal fixed-suite command was `.\mvnw.cmd -B test` and the experiment command was `java tools/ExperimentRunner.java`. The runner invoked `cmd.exe /c mvnw.cmd -B -DtrimStackTrace=true -Daudit.experiment.state=<state> test` once per state.

The baseline and fixed paths both pass the same allowlisted `AuditFormatter` output to the isolated sink. They therefore behave identically for the tested inputs. The regression state adds deterministic synthetic password and token markers in a test-scope sink adapter after rendering. This is a controlled fault-injection experiment, not evidence of an incident or a vulnerability in an external system. Each process exit code and its original JUnit XML/text reports were archived before the next process began.

## Results

| State | Exit code | Pass | Fail | Error | Skip | Report validation |
|---|---:|---:|---:|---:|---:|---|
|baseline|0|6|0|0|0|complete|
|regression|1|4|2|0|0|complete|
|fixed|0|6|0|0|0|complete|

### Expected versus observed by test ID

| State | Test ID | Expected | Observed | Evidence |
|---|---|---|---|---|
|baseline|SR-01|PASS|PASS|[JUnit XML](evidence/baseline/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|baseline|SR-02|PASS|PASS|[JUnit XML](evidence/baseline/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|baseline|SR-03|PASS|PASS|[JUnit XML](evidence/baseline/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|baseline|SR-04|PASS|PASS|[JUnit XML](evidence/baseline/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|baseline|SR-05|PASS|PASS|[JUnit XML](evidence/baseline/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|baseline|SR-06|PASS|PASS|[JUnit XML](evidence/baseline/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|regression|SR-01|PASS|PASS|[JUnit XML](evidence/regression/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|regression|SR-02|PASS|PASS|[JUnit XML](evidence/regression/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|regression|SR-03|PASS|PASS|[JUnit XML](evidence/regression/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|regression|SR-04|FAIL|FAIL|[JUnit XML](evidence/regression/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|regression|SR-05|FAIL|FAIL|[JUnit XML](evidence/regression/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|regression|SR-06|PASS|PASS|[JUnit XML](evidence/regression/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|fixed|SR-01|PASS|PASS|[JUnit XML](evidence/fixed/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|fixed|SR-02|PASS|PASS|[JUnit XML](evidence/fixed/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|fixed|SR-03|PASS|PASS|[JUnit XML](evidence/fixed/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|fixed|SR-04|PASS|PASS|[JUnit XML](evidence/fixed/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|fixed|SR-05|PASS|PASS|[JUnit XML](evidence/fixed/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|
|fixed|SR-06|PASS|PASS|[JUnit XML](evidence/fixed/junit/TEST-seminar.auditlog.AuditLogRegressionTest.xml)|

The observed pattern matches the expected pattern. Run output is preserved under `results/evidence/<state>/run-output.txt`.

### Interpretation

SR-04 and SR-05 exercise confidentiality against actual rendered text, after checking that expected audit events are present. SR-06 checks that each operation path emits exactly one useful event with its type, outcome, and request ID. A regression-only failure in SR-04/SR-05 shows the suite detects the injected values while behavior and event fields remain intact.

## Conclusions

The experiment shows whether these six automated tests detect this controlled reappearance of synthetic password and token values in this sink while checking troubleshooting fields. It covers only the specified operations, fixtures, and output sink. It does not certify every logging path or prove that authentication is secure.
