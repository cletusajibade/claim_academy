package com.claimacademy.taskmanager.ai;

import com.claimacademy.taskmanager.support.FakeAiConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.ai.max-calls-per-minute=1000")
@Import(FakeAiConfig.class)
@AutoConfigureMockMvc
class AiUsageEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiClient ai;

    @Test
    void usageReportHasTheExpectedShape() throws Exception {
        mockMvc.perform(get("/api/ai/usage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calls").isNumber())
                .andExpect(jsonPath("$.estimatedCostUsd").isNumber());
    }

    @Test
    void countTokensReturnsExactAndRoughCounts() throws Exception {
        when(ai.countInputTokens(any())).thenReturn(42L);

        mockMvc.perform(post("/api/ai/count-tokens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"Plan the team offsite for March\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inputTokens").value(42))
                .andExpect(jsonPath("$.roughEstimate").value(7));
    }
}
