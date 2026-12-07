package seminar.auditlog;

public record AuditEvent(String eventType, String outcome, String requestId) { }
