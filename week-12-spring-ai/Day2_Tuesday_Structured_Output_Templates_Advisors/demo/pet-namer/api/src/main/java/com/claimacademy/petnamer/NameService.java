package com.claimacademy.petnamer;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;

import java.util.List;

@Service
public class NameService {

    static final int COUNT = 3;

    private final ChatClient chatClient;
    private final Resource userTemplate;

    // ① PROMPTS LIVE IN FILES NOW (src/main/resources/prompts). Change wording without touching Java.
    //    ADVISORS wrap every call: SimpleLoggerAdvisor logs it, TokenLoggerAdvisor counts its tokens.
    public NameService(ChatClient.Builder builder,
                       @Value("classpath:/prompts/pet-namer-system.st") Resource systemPrompt,
                       @Value("classpath:/prompts/pet-names.st") Resource userTemplate) {
        this.chatClient = builder
                .defaultSystem(systemPrompt)
                .defaultAdvisors(new SimpleLoggerAdvisor(), new TokenLoggerAdvisor())
                .build();
        this.userTemplate = userTemplate;
    }

    public NameResponse suggestNames(String description) {
        NameResponse response;
        try {
            // ② STRUCTURED OUTPUT: .entity(NameResponse.class) instead of .content().
            //    Spring AI adds "answer as JSON with this schema" to the prompt and turns the
            //    JSON into our record. No indexOf('{'), no readValue: Monday's parsing code is gone.
            response = chatClient.prompt()
                    .user(u -> u.text(userTemplate)                  // ③ TEMPLATE: {count} and {description}
                            .param("count", COUNT)
                            .param("description", description))
                    .options(ChatOptions.builder().maxTokens(400))
                    .call()
                    .entity(NameResponse.class);
        } catch (JacksonException e) {                               // the model's JSON did not fit the record
            throw new AiAnswerException("The AI's answer was garbled. Please try again.");
        }

        // ④ STILL VALIDATE: structured output guarantees the SHAPE, not that the content is good
        return validate(response);
    }

    NameResponse validate(NameResponse response) {
        List<NameResponse.PetName> good = response == null || response.names() == null ? List.of()
                : response.names().stream()
                .filter(n -> n.name() != null && !n.name().isBlank() && n.name().length() <= 20)
                .limit(COUNT)
                .toList();
        if (good.size() < COUNT) {
            throw new AiAnswerException("The AI only came up with " + good.size() + " good names. Please try again.");
        }
        return new NameResponse(good);
    }
}
