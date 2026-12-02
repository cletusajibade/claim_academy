package com.claimacademy.petnamer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Tests the validation with FAKE answers: no API key, no network, no cost. */
class NameServiceTest {

    private final NameService service = new NameService(null, new ObjectMapper(), "test-model");

    @Test
    void acceptsThreeGoodNames() {
        String answer = """
                {"names": [{"name": "Biscuit", "meaning": "Warm and orange"},
                           {"name": "Boxer", "meaning": "Loves boxes"},
                           {"name": "Nap", "meaning": "Sleeps all day"}]}""";

        assertThat(service.parseAndValidate(answer).names()).hasSize(3);
    }

    @Test
    void acceptsJsonInsideCodeFences() {
        String answer = "```json\n{\"names\": [{\"name\": \"A\"}, {\"name\": \"B\"}, {\"name\": \"C\"}]}\n```";

        assertThat(service.parseAndValidate(answer).names()).extracting("name").containsExactly("A", "B", "C");
    }

    @Test
    void rejectsProse() {
        assertThatThrownBy(() -> service.parseAndValidate("What a cute cat! How about Biscuit?"))
                .isInstanceOf(AiAnswerException.class);
    }

    @Test
    void rejectsTooFewUsableNames() {
        String answer = "{\"names\": [{\"name\": \"Biscuit\"}, {\"name\": \"\"}, {\"name\": \"A name that is far too long\"}]}";

        assertThatThrownBy(() -> service.parseAndValidate(answer))
                .isInstanceOf(AiAnswerException.class)
                .hasMessageContaining("only came up with 1");
    }
}
