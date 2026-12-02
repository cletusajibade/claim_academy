package com.claimacademy.taskmanager.suggest;

import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.support.FakeAiConfig;
import com.claimacademy.taskmanager.support.FakeChatModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The whole app runs (controller, service, ChatClient, advisors); only the model is fake. */
@SpringBootTest(properties = "app.ai.max-calls-per-minute=1000")   // the limiter has its own test
@AutoConfigureMockMvc
@Import(FakeAiConfig.class)
class SuggestionEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FakeChatModel model;

    @BeforeEach
    void reset() {
        model.reset();
    }

    @Test
    void returnsSuggestions() throws Exception {
        model.reply("{\"subtasks\": [\"A\", \"B\", \"C\"]}");

        mockMvc.perform(post("/api/tasks/suggest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Plan offsite\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtasks.length()").value(3));
    }

    @Test
    void blankTitleIs400AndClaudeIsNeverCalled() throws Exception {
        mockMvc.perform(post("/api/tasks/suggest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").value("Enter a title first"));

        assertThat(model.prompts()).isEmpty();      // validation saves money: no tokens spent
    }

    @Test
    void aiProblemBecomesAFriendlyMessage() throws Exception {
        model.fail(AiException.busy(null));

        mockMvc.perform(post("/api/tasks/suggest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Plan offsite\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(
                        "The AI service is busy right now. Please try again in a minute."));
    }

    @Test
    void everyModelCallIsCountedByTheUsageAdvisor() throws Exception {
        model.reply("{\"subtasks\": [\"A\", \"B\", \"C\"]}");
        String before = mockMvc.perform(get("/api/ai/usage")).andReturn().getResponse().getContentAsString();

        mockMvc.perform(post("/api/tasks/suggest")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Count me\"}"));

        String after = mockMvc.perform(get("/api/ai/usage")).andReturn().getResponse().getContentAsString();
        assertThat(callsIn(after)).isEqualTo(callsIn(before) + 1);
    }

    private static int callsIn(String usageJson) {
        // {"calls":3,...}: small helper so the test needs no JSON library
        String number = usageJson.replaceAll(".*\"calls\":(\\d+).*", "$1");
        return Integer.parseInt(number);
    }
}
