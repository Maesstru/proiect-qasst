package seminar.auditlog;

/** Controlled fault injection, compiled only in test scope. */
final class TestAuditOutput {
    static final String SYNTHETIC_PASSWORD = "PW-DUMMY-9f31";
    static final String SYNTHETIC_TOKEN = "TOKEN-DUMMY-a72c";

    private TestAuditOutput() { }

    static AccountService service(AuditSink sink) {
        return new AccountService(new AuditSink() {
            @Override public void write(String renderedText) {
                if ("regression".equals(System.getProperty("audit.experiment.state"))) {
                    sink.write(renderedText + " password=" + SYNTHETIC_PASSWORD + " token=" + SYNTHETIC_TOKEN);
                } else {
                    sink.write(renderedText);
                }
            }
        });
    }

    static String sanitizeForSeminar(String renderedEvent) {
        return renderedEvent
            .replace("Fictional-Password-42", "[DUMMY PASSWORD REDACTED]")
            .replace(SYNTHETIC_PASSWORD, "[DUMMY PASSWORD REDACTED]")
            .replace(SYNTHETIC_TOKEN, "[DUMMY TOKEN REDACTED]");
    }
}
