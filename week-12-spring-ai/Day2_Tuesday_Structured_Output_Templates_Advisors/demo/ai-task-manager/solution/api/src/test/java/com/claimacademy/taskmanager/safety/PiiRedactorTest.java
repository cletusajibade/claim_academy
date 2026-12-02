package com.claimacademy.taskmanager.safety;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PiiRedactorTest {

    private final PiiRedactor redactor = new PiiRedactor();

    @Test
    void removesEmailPhoneCardAndSsn() {
        var result = redactor.redact(
                "Email ana.lopez@example.com or call 314-555-0199. Card 4111 1111 1111 1111, SSN 123-45-6789.");

        assertThat(result.changed()).isTrue();
        assertThat(result.text())
                .isEqualTo("Email [EMAIL] or call [PHONE]. Card [CARD], SSN [SSN].");
    }

    @Test
    void leavesNormalTextAlone() {
        var result = redactor.redact("Buy 3 boxes of paper before March 12");

        assertThat(result.changed()).isFalse();
        assertThat(result.text()).isEqualTo("Buy 3 boxes of paper before March 12");
    }

    @Test
    void handlesNull() {
        assertThat(redactor.redact(null).text()).isNull();
    }
}
