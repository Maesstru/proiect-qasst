package seminar.auditlog;

/** Production output boundary: only the three approved fields can be serialized. */
public final class AuditFormatter {
    public String render(AuditEvent event) {
        return "eventType=" + event.eventType() + " outcome=" + event.outcome() + " requestId=" + event.requestId();
    }
}
