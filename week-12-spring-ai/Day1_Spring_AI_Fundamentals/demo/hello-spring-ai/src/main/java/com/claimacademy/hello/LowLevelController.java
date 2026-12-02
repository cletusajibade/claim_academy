package com.claimacademy.hello;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * The layer UNDER ChatClient: ChatModel. Spring AI has one ChatModel per provider
 * (AnthropicChatModel here). You rarely need it, but it shows what ChatClient builds on:
 * a Prompt (list of messages + options) goes in, a ChatResponse comes out.
 */
@RestController
public class LowLevelController {

    private final ChatModel chatModel;

    public LowLevelController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    // GET /low-level?message=What is a JVM?
    @GetMapping("/low-level")
    public String lowLevel(@RequestParam(defaultValue = "What is a JVM?") String message) {
        return chatModel.call(new Prompt(message))
                .getResult()
                .getOutput()
                .getText();
    }
}
