package com.claimacademy.taskmanager.improve;

import com.claimacademy.taskmanager.support.FakeAiConfig;
import com.claimacademy.taskmanager.ai.AiAnswer;
import com.claimacademy.taskmanager.ai.AiClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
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

@SpringBootTest(properties = "app.ai.max-calls-per-minute=1000")
@Import(FakeAiConfig.class)
@AutoConfigureMockMvc
class ImproveEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiClient ai;

    @Test
    void returnsBothVersions() throws Exception {
        when(ai.complete(any())).thenReturn(new AiAnswer("Book the venue by Friday.", "end_turn", 1, 1));

        mockMvc.perform(post("/api/tasks/improve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"venue\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.original").value("venue"))
                .andExpect(jsonPath("$.improved").value("Book the venue by Friday."));
    }

    @Test
    void blankAndTooLongAre400AndClaudeIsNeverCalled() throws Exception {
        mockMvc.perform(post("/api/tasks/improve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"   \"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/tasks/improve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"" + "x".repeat(501) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.description").value("Description must be at most 500 characters"));

        verify(ai, never()).complete(any());
    }
}
