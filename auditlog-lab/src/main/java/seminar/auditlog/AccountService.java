package seminar.auditlog;

import java.util.Map;

public final class AccountService {
    private static final String ACCOUNT = "demo-user";
    private static final String PASSWORD = "Fictional-Password-42";
    private final Map<String, String> preferences = new java.util.HashMap<>(Map.of(ACCOUNT, "compact"));
    private final AuditFormatter formatter = new AuditFormatter();
    private final AuditSink sink;

    public AccountService(AuditSink sink) { this.sink = sink; }

    public String signIn(String username, String password, String requestId) {
        String outcome = ACCOUNT.equals(username) && PASSWORD.equals(password) ? "SUCCESS" : "DENIED";
        emit("SIGN_IN", outcome, requestId);
        return outcome;
    }

    public boolean updatePreference(String username, String preference, String sessionToken, String requestId) {
        boolean updated = ACCOUNT.equals(username);
        if (updated) preferences.put(username, preference);
        emit("PROFILE_UPDATE", updated ? "SUCCESS" : "DENIED", requestId);
        return updated;
    }

    public String preference(String username) { return preferences.get(username); }

    private void emit(String eventType, String outcome, String requestId) {
        // Build an event explicitly from the output allowlist. Request payloads and credentials are not passed.
        sink.write(formatter.render(new AuditEvent(eventType, outcome, requestId)));
    }
}
