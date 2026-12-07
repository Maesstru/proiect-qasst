# System design — AuditLog Lab

Status: APPROVED  
Owner: Architecture & Documentation Agent  
Requirement IDs: REQ-001..012  
Approval reference: User approval in conversation, 2026-12-07  
Git revision: ce78875aba7e63aa353df08b3b252f27c79ee1e5 (requirements approval checkout)

## Boundary and runtime shape

The Structurizr workspace in [structurizr.dsl](structurizr.dsl) is the source for the system context, container, component, and dynamic workflow views. It treats AuditLog Lab as one local software system. The experiment runner invokes the same JUnit suite in three separate test runs; the Lab test JVM contains the fictional operation service, in-memory fixtures, audit formatter, test-only fault injection, and isolated rendered-text sink. There is no database, web server, external API, or real account system.

The production formatter allowlists event type, outcome, and request ID at the output boundary. The regression fixture is wired only in test scope for the controlled experiment. Tests inspect rendered sink text. The runner archives each report before starting the next state, checks exact test IDs and skipped tests, and generates the seminar result files from reports.

## Views

- System context: participant and AuditLog Lab boundary.
- Containers: cross-platform experiment runner and Java test JVM.
- Components: test suite, operations service, in-memory fixtures, formatter, test-only fault injector, and rendered-text sink.
- Dynamic sign-in workflow: successful and denied fictional credential attempts.
- Dynamic profile-update workflow: preference change carrying a synthetic token.
- Dynamic three-state workflow: ordered runs, report archiving, validation, and result generation.

Architecture views were approved by the user in conversation on 2026-12-07. They describe the internal component boundaries for the approved requirements and do not add authentication or authorization requirements.

