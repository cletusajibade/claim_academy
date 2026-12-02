package com.claimacademy.hello;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * Five small endpoints, one idea each. Try them in order from requests.http.
 */
@RestController
public class HelloController {

    private final ChatClient chatClient;

    // ① Spring Boot gives us a ChatClient.Builder that is already connected to Claude.
    //    We add defaults that apply to EVERY call made with this client, then build it once.
    public HelloController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are a friendly tutor for Java students. Answer in at most 3 sentences.")
                .build();
    }

    // ② The simplest call: one user message in, text out.
    //    GET /hello?message=What is Spring Boot?
    @GetMapping("/hello")
    public String hello(@RequestParam(defaultValue = "Say hello to the class!") String message) {
        return chatClient.prompt()
                .user(message)          // the user's text
                .call()                 // send it and WAIT for the whole answer
                .content();             // just the text of the answer
    }

    // ③ A prompt TEMPLATE: {topic} is filled in by .param(...). The system message here
    //    replaces the default one for this call only.
    //    GET /joke?topic=Java
    @GetMapping("/joke")
    public String joke(@RequestParam(defaultValue = "Java") String topic) {
        return chatClient.prompt()
                .system("You are a comedian who only tells clean, short programming jokes.")
                .user(u -> u.text("Tell me one joke about {topic}.").param("topic", topic))
                .call()
                .content();
    }

    // ④ Streaming: .stream() instead of .call(). Words arrive as Claude writes them.
    //    Spring MVC sends each piece of the Flux to the browser as a Server-Sent Event.
    //    GET /stream?message=Explain dependency injection
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam(defaultValue = "Explain dependency injection") String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }

    // ⑤ More than text: .chatResponse() gives the metadata — model, tokens, why it stopped.
    //    .options(...) changes settings for this ONE call (here: a tiny answer limit).
    //    GET /details?message=List the SOLID principles&maxTokens=40
    @GetMapping("/details")
    public Details details(@RequestParam(defaultValue = "List the SOLID principles") String message,
                           @RequestParam(defaultValue = "40") int maxTokens) {
        ChatResponse response = chatClient.prompt()
                .user(message)
                .options(ChatOptions.builder().maxTokens(maxTokens))
                .call()
                .chatResponse();

        var result = response.getResult();
        var usage = response.getMetadata().getUsage();
        return new Details(
                result.getOutput().getText(),
                response.getMetadata().getModel(),
                usage.getPromptTokens(),
                usage.getCompletionTokens(),
                result.getMetadata().getFinishReason(),                    // e.g. "end_turn" or "max_tokens"
                result.getMetadata().getFinishReasonCategory().name());   // COMPLETED, TRUNCATED, ...
    }

    public record Details(String text, String model, Integer inputTokens, Integer outputTokens,
                          String finishReason, String category) {
    }
}
