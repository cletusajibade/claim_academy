package com.claimacademy.taskmanager.suggest;

import com.claimacademy.taskmanager.ai.AiAnswer;
import com.claimacademy.taskmanager.ai.AiClient;
import com.claimacademy.taskmanager.ai.AiException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.ai.max-calls-per-minute=1000")   // the limiter has its own test
@AutoConfigureMockMvc
class SuggestionEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiClient ai;   // replaces the real AiClient: no real calls from tests

    @Test
    void returnsSuggestions() throws Exception {
        when(ai.complete(any())).thenReturn(
                new AiAnswer("{\"subtasks\": [\"A\", \"B\", \"C\"]}", "end_turn", 10, 10));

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

        verify(ai, never()).complete(any());     // validation saves money: no tokens spent
    }

    @Test
    void aiProblemBecomesAFriendlyMessage() throws Exception {
        when(ai.complete(any())).thenThrow(AiException.busy(null));

        mockMvc.perform(post("/api/tasks/suggest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Plan offsite\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(
                        "The AI service is busy right now. Please try again in a minute."));
    }
}
