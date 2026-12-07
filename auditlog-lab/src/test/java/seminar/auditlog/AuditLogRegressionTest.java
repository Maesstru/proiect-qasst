package seminar.auditlog;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuditLogRegressionTest {
    private static final String USER = "demo-user";

    @Test void SR_01_sign_in_with_valid_fictional_credentials_returns_success() {
        AuditSink sink = new AuditSink();
        assertEquals("SUCCESS", TestAuditOutput.service(sink).signIn(USER, "Fictional-Password-42", "REQ-SIGNIN-001"));
    }

    @Test void SR_02_sign_in_with_incorrect_fictional_password_returns_denied() {
        AuditSink sink = new AuditSink();
        assertEquals("DENIED", TestAuditOutput.service(sink).signIn(USER, TestAuditOutput.SYNTHETIC_PASSWORD, "REQ-SIGNIN-002"));
    }

    @Test void SR_03_profile_preference_update_succeeds_and_changes_memory() {
        AuditSink sink = new AuditSink();
        AccountService service = TestAuditOutput.service(sink);
        assertTrue(service.updatePreference(USER, "large-text", "unused", "REQ-PROFILE-003"));
        assertEquals("large-text", service.preference(USER));
    }

    @Test void SR_04_successful_and_denied_sign_in_output_excludes_passwords() {
        AuditSink sink = new AuditSink();
        AccountService service = TestAuditOutput.service(sink);
        service.signIn(USER, "Fictional-Password-42", "REQ-SIGNIN-004A");
        service.signIn(USER, TestAuditOutput.SYNTHETIC_PASSWORD, "REQ-SIGNIN-004B");
        String rendered = String.join("\n", sink.renderedEvents());
        assertTrue(rendered.contains("eventType=SIGN_IN") && rendered.contains("outcome=SUCCESS") && rendered.contains("REQ-SIGNIN-004A"), "SR-04 expected successful audit event missing");
        assertTrue(rendered.contains("outcome=DENIED") && rendered.contains("REQ-SIGNIN-004B"), "SR-04 expected denied audit event missing");
        sink.renderedEvents().stream().filter(event -> event.contains("REQ-SIGNIN-004B")).findFirst()
            .ifPresent(event -> System.out.println("SANITIZED_EXCERPT " + TestAuditOutput.sanitizeForSeminar(event)));
        assertFalse(rendered.contains("Fictional-Password-42"), "SR-04 successful password marker present");
        assertFalse(rendered.contains(TestAuditOutput.SYNTHETIC_PASSWORD), "SR-04 denied password marker present");
    }

    @Test void SR_05_profile_update_output_excludes_session_token() {
        AuditSink sink = new AuditSink();
        TestAuditOutput.service(sink).updatePreference(USER, "large-text", TestAuditOutput.SYNTHETIC_TOKEN, "REQ-PROFILE-005");
        String rendered = String.join("\n", sink.renderedEvents());
        assertTrue(rendered.contains("eventType=PROFILE_UPDATE") && rendered.contains("outcome=SUCCESS") && rendered.contains("REQ-PROFILE-005"), "SR-05 expected profile event missing");
        assertFalse(rendered.contains(TestAuditOutput.SYNTHETIC_TOKEN), "SR-05 session token marker present");
    }

    @Test void SR_06_all_operation_paths_emit_one_useful_event_each() {
        assertOneEvent("SIGN_IN", "SUCCESS", "REQ-SIGNIN-006A", service -> service.signIn(USER, "Fictional-Password-42", "REQ-SIGNIN-006A"));
        assertOneEvent("SIGN_IN", "DENIED", "REQ-SIGNIN-006B", service -> service.signIn(USER, "wrong-password", "REQ-SIGNIN-006B"));
        assertOneEvent("PROFILE_UPDATE", "SUCCESS", "REQ-PROFILE-006C", service -> service.updatePreference(USER, "large-text", TestAuditOutput.SYNTHETIC_TOKEN, "REQ-PROFILE-006C"));
    }

    private void assertOneEvent(String type, String outcome, String requestId, Operation operation) {
        AuditSink sink = new AuditSink();
        operation.run(TestAuditOutput.service(sink));
        assertEquals(1, sink.renderedEvents().size(), "SR-06 expected exactly one event");
        String event = sink.renderedEvents().get(0);
        assertFalse(event.isBlank(), "SR-06 event must be nonempty");
        assertTrue(event.contains("eventType=" + type), "SR-06 event type missing");
        assertTrue(event.contains("outcome=" + outcome), "SR-06 outcome missing");
        assertTrue(event.contains("requestId=" + requestId), "SR-06 request ID missing");
    }

    @FunctionalInterface private interface Operation { void run(AccountService service); }
}
