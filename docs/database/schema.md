# Data model — AuditLog Lab

Status: DRAFT / conceptual model only; not a database design  
Owner: Architecture & Documentation Agent  
Requirement IDs: REQ-001..004, REQ-006  
Approval reference: DBML diagram requested by the user, 2026-12-07; detailed model remains draft  
Repository revision: Project root has no Git metadata; the framework Git checkout is nested under agentic-dev-framework.

[DBML source](auditlog-lab-model.dbml)

The DBML represents transient Java objects for fictional account fixtures, harmless preference state, sign-in input, profile-update input, and emitted audit events. The table notation is used only to draw model boxes and references. No database or persistence layer is part of the application.

`AuditEvent` contains exactly the output-boundary allowlist: event type, outcome, and request ID. The request input models show password and fake-token fields only to document that those values exist in memory for the controlled test inputs; they do not flow into the event model. The event request ID correlates to its originating operation, but the diagram does not create a stored foreign-key relation to the raw request.
