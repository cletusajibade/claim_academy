package com.claimacademy.taskmanager.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.FinishReasonCategory;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;

import java.util.function.Consumer;

/**
 * Our AiClient on top of Spring AI's ChatClient.
 * Tuesday: error translation and usage tracking moved OUT of here into advisors on the shared
 * ChatClient (see AiConfig), so this class only translates to and from our records.
 */
public class SpringAiClient implements AiClient {

    private final ChatClient chatClient;

    public SpringAiClient(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /** Non-streaming: .call() waits for the whole answer. */
    @Override
    public AiAnswer complete(AiRequest request) {
        ChatResponse response = prompt(request).call().chatResponse();
        return toAnswer(textOf(response), response);
    }

    /**
     * Streaming: .stream() gives a Flux of small ChatResponses. We pass each piece of text on
     * as it arrives, and keep the last chunk: it carries the finish reason and the token usage.
     */
    @Override
    public AiAnswer stream(AiRequest request, Consumer<String> onText) {
        StringBuilder fullText = new StringBuilder();
        ChatResponse[] last = new ChatResponse[1];
        prompt(request).stream().chatResponse()
                .doOnNext(chunk -> {
                    String piece = textOf(chunk);
                    if (!piece.isEmpty()) {
                        fullText.append(piece);
                        onText.accept(piece);
                    }
                    last[0] = chunk;
                })
                .blockLast();        // we are already on a background thread (see ImproveController)
        return toAnswer(fullText.toString(), last[0]);
    }

    // countInputTokens(): Spring AI has no "count tokens" call, so the interface's default
    // (characters / 4) is used. Good enough for a cost ESTIMATE; the real numbers come back
    // in every response's usage metadata and are recorded by UsageAdvisor.

    private ChatClient.ChatClientRequestSpec prompt(AiRequest request) {
        return chatClient.prompt()
                .system(request.system())
                .user(request.userMessage())
                .options(ChatOptions.builder().maxTokens((int) request.maxTokens()));
    }

    private static String textOf(ChatResponse response) {
        if (response == null || response.getResult() == null) {
            return "";
        }
        String text = response.getResult().getOutput().getText();
        return text == null ? "" : text;
    }

    /** Spring AI's metadata → our AiAnswer record (the rest of the app only knows AiAnswer). */
    private AiAnswer toAnswer(String text, ChatResponse response) {
        String stopReason = "unknown";
        long in = 0;
        long out = 0;
        if (response != null) {
            Generation result = response.getResult();
            if (result != null) {
                // Our AiAnswer.truncated() checks for "max_tokens", so map Spring AI's category to it
                stopReason = result.getMetadata().getFinishReasonCategory() == FinishReasonCategory.TRUNCATED
                        ? "max_tokens"
                        : String.valueOf(result.getMetadata().getFinishReason());
            }
            Usage usage = response.getMetadata().getUsage();
            in = usage.getPromptTokens() == null ? 0 : usage.getPromptTokens();
            out = usage.getCompletionTokens() == null ? 0 : usage.getCompletionTokens();
        }
        return new AiAnswer(text, stopReason, in, out);
    }
}
