package com.claimacademy.taskmanager.help;

import com.claimacademy.taskmanager.support.FakeAiConfig;
import com.claimacademy.taskmanager.support.FakeChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The handbook files are really loaded at startup (HandbookLoader) and searched; only the models are fake. */
@SpringBootTest(properties = {"app.ai.max-calls-per-minute=1000", "app.help.similarity-threshold=0.1"})
@AutoConfigureMockMvc
@Import(FakeAiConfig.class)
class HelpEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FakeChatModel model;

    @Test
    void answersWithSourcesFromTheHandbook() throws Exception {
        model.reply("You get 20 vacation days per year.");

        mockMvc.perform(post("/api/help")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\": \"How many vacation days per year does a team member get?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("You get 20 vacation days per year."))
                .andExpect(jsonPath("$.sources[0]").value("vacation-policy.md"));
    }

    @Test
    void blankQuestionIs400() throws Exception {
        mockMvc.perform(post("/api/help")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.question").value("Type a question first"));
    }
}
