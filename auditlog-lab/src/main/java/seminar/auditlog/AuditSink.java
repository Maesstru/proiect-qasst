package seminar.auditlog;

import java.util.ArrayList;
import java.util.List;

/** Isolated in-memory stand-in for the text sent to a log destination. */
public class AuditSink {
    private final List<String> renderedEvents = new ArrayList<>();
    public void write(String renderedText) { renderedEvents.add(renderedText); }
    public List<String> renderedEvents() { return List.copyOf(renderedEvents); }
}
