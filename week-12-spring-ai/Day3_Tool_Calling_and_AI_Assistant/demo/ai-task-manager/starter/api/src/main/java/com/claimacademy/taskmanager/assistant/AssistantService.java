package com.claimacademy.taskmanager.assistant;

import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.ai.advisor.PiiRedactionAdvisor;
import com.claimacademy.taskmanager.safety.PiiRedactor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/**
 * The chat assistant = everything from this week together:
 * the shared ChatClient (error + usage advisors) + a system prompt file + TOOLS
 * + PII redaction + SESSION MEMORY stored in our database.
 */
@Service
public class AssistantService {

    private final ChatClient chatClient;
    private final SessionService sessionService;

    public AssistantService(ChatClient chatClient, TaskTools taskTools, PiiRedactor redactor,
                            SessionService sessionService,
                            @Value("classpath:/prompts/assistant-system.st") Resource systemPrompt) {
        this.sessionService = sessionService;
        // mutate(): a copy of the shared client that keeps its advisors, plus what only the assistant needs
        // >> TODO B: chatClient.mutate() + .defaultSystem(systemPrompt) + .defaultTools(taskTools)
        //    + .defaultAdvisors(new PiiRedactionAdvisor(redactor))
        //    + .defaultAdvisors(SessionAdvisors.builder(sessionService)
        //          .compaction(new TurnCountTrigger(20), WindowCompactionStrategy.builder().lastTurns(10).build())
        //          .build())
        //    + .build()
        this.chatClient = chatClient;
    }

    public String chat(String sessionId, String message) {
        String reply = chatClient.prompt()
                .user(message)
                // >> TODO C: tell the session advisors WHICH conversation: .advisors(SessionAdvisors.session(sessionId))
                .options(ChatOptions.builder().maxTokens(600))
                .call()
                .content();
        if (reply == null || reply.isBlank()) {
            throw AiException.badOutput("the assistant gave an empty answer");
        }
        return reply.strip();
    }

    /** "New conversation" button: forget this session. */
    public void endConversation(String sessionId) {
        sessionService.delete(sessionId);
    }
}
