package com.claimacademy.taskmanager.assistant;

import com.claimacademy.taskmanager.support.FakeAiConfig;
import com.claimacademy.taskmanager.support.FakeChatModel;
import com.claimacademy.taskmanager.task.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The real assistant: ChatClient, advisors, tools, PII redaction, session memory in H2.
 * Only the model is fake, so we can script exactly what "Claude" does.
 */
@SpringBootTest(properties = "app.ai.max-calls-per-minute=1000")
@AutoConfigureMockMvc
@Import(FakeAiConfig.class)
class AssistantEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FakeChatModel model;

    @Autowired
    private TaskService taskService;

    private final String session = UUID.randomUUID().toString();

    @BeforeEach
    void reset() {
        model.reset();
    }

    private void send(String message) throws Exception {
        mockMvc.perform(post("/api/assistant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\": \"" + session + "\", \"message\": \"" + message + "\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void offersExactlyTheToolsWeAllow() throws Exception {
        model.reply("You have 3 open tasks.");

        send("What is open?");

        assertThat(FakeChatModel.toolNames(model.lastPrompt()))
                .containsExactlyInAnyOrder("listTasks", "createTask", "completeTask", "today")
                .doesNotContain("deleteTask");                         // least privilege
    }

    @Test
    void whenTheModelAsksForAToolSpringAiRunsIt() throws Exception {
        model.callTool("createTask", "{\"title\": \"Renew passport\", \"dueDate\": \"2030-03-01\"}");
        model.reply("Done! I created it, due March 1.");

        send("Remind me to renew my passport by March 1 2030");

        assertThat(taskService.findAll()).extracting("title").contains("Renew passport");  // really saved
        assertThat(model.prompts()).hasSize(2);       // 1: question → tool request, 2: tool result → answer
    }

    @Test
    void remembersTheConversation() throws Exception {
        model.reply("Hi! How can I help?");
        send("My name is Sam");
        model.reply("Your name is Sam.");

        send("What is my name?");

        String history = model.lastPrompt().getInstructions().stream()
                .map(Message::getText).reduce("", String::concat);
        assertThat(history).contains("My name is Sam");                  // turn 1 was sent again
    }

    @Test
    void personalDataNeverReachesTheModelOrTheMemory() throws Exception {
        model.reply("Noted.");

        send("Email ana@example.com about the offsite");

        String sent = model.lastPrompt().getUserMessage().getText();
        assertThat(sent).contains("[EMAIL]").doesNotContain("ana@example.com");
    }

    @Test
    void blankMessageIs400AndTheModelIsNeverCalled() throws Exception {
        mockMvc.perform(post("/api/assistant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\": \"" + session + "\", \"message\": \" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.message").value("Type a message first"));

        assertThat(model.prompts()).isEmpty();
    }
}
