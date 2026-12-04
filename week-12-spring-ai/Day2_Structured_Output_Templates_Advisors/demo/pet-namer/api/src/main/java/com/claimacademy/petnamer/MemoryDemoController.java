package com.claimacademy.petnamer;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/memory")
public class MemoryDemoController {
    private static final String SYSTEM = " You are a playful pet-name assistant. Answer in at most 2 sentences";

    private final ChatClient forgetful;
    private final ChatClient remembering;
    private final SessionService sessions;

    public MemoryDemoController(ChatClient.Builder builder, SessionService sessions) {
        this.forgetful = builder.defaultSystem(SYSTEM).build();

        this.remembering = forgetful.mutate()
                .defaultAdvisors(SessionAdvisors.builder(sessions).build())
                .build();

        this.sessions = sessions;
    }

    @GetMapping("/forgetful")
    public String forgetful(@RequestParam String message){
        return forgetful.prompt()
                .user(message)
                .call()
                .content();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String sessionId, @RequestParam String message){
        return remembering.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }

    @GetMapping("/history")
    public List<String> history(@RequestParam String sessionId){
        return sessions.getMessages(sessionId).stream()
                .map(message -> message.getMessageType()+": "+ message.getText())
                .toList();
    }

}
