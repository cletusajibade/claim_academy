package org.claimacademy.hellospringai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class HelloController {
    private final ChatClient chatClient;

    public HelloController(ChatClient.Builder builder){
        this.chatClient = builder
                .defaultSystem("You are a project manager, generate your answer in at most 5 short sentences")
                .build();
    }

    @GetMapping("/hello")
    public String hello(@RequestParam(defaultValue = "Say hello to the class") String message){
        return chatClient.prompt()
                .user(message)
                .call() //blocking process
                .content();
    }

    // Building a prompt template
    @GetMapping("/joke")
    public String joke (@RequestParam(defaultValue = "Java") String topic){
        return chatClient.prompt()
                .system("You are a comedian who only tells clean, short programming jokes.")
                .user(u->u.text("Tell me one joke about {topic}.").param("topic", topic))
                .call()
                .content();
    }

    //Streaming output
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam(defaultValue = "Explain dependency injection.") String message){
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }

    @GetMapping("/details")
    public Details details(@RequestParam(defaultValue = "List the SOLID principles") String message,
                           @RequestParam(defaultValue = "40") int maxTokens){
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
                result.getMetadata().getFinishReason(),
                result.getMetadata().getFinishReasonCategory().name()
        );
    }

    public record Details(String text, String model, Integer inputToken, Integer outputToken, String finishReason, String category){}
}
