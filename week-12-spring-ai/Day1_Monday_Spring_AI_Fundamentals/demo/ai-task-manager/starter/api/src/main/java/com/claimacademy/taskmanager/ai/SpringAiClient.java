package com.claimacademy.taskmanager.ai;

import com.anthropic.errors.AnthropicIoException;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.errors.RateLimitException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.FinishReasonCategory;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Week 12: replaces Week 11's AnthropicAiClient. Same AiClient interface, so the services,
 * the caching and usage layers, the controllers and the tests do not change.
 *
 * Before: ~150 lines of SDK code (client builder, MessageCreateParams, TextBlocks, MessageAccumulator).
 * Now:    ChatClient does the request/response work; we only translate to and from our records.
 */
public class SpringAiClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(SpringAiClient.class);

    private final ChatClient chatClient;

    public SpringAiClient(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /** Non-streaming: .call() waits for the whole answer. */
    @Override
    public AiAnswer complete(AiRequest request) {
        return translateErrors(() -> {
            // >> TODO 3: send the prompt with .call(), get the ChatResponse,
            //    and return toAnswer(textOf(response), response)
            throw new UnsupportedOperationException("TODO 3");
        });
    }

    /**
     * Streaming: .stream() gives a Flux of small ChatResponses. We pass each piece of text on
     * as it arrives, and keep the last chunk: it carries the finish reason and the token usage.
     */
    @Override
    public AiAnswer stream(AiRequest request, Consumer<String> onText) {
        return translateErrors(() -> {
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
        });
    }

    // countInputTokens(): Spring AI has no "count tokens" call, so the interface's default
    // (characters / 4) is used. Good enough for a cost ESTIMATE; the real numbers come back
    // in every response's usage metadata and are recorded by UsageTrackingAiClient.

    private ChatClient.ChatClientRequestSpec prompt(AiRequest request) {
        // >> TODO 2: start a prompt on chatClient with the request's system text and user message,
        //    and set the answer limit with .options(ChatOptions.builder().maxTokens(...))
        throw new UnsupportedOperationException("TODO 2");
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
        log.info("Claude call via Spring AI: in={} out={} stop={}", in, out, stopReason);
        return new AiAnswer(text, stopReason, in, out);
    }

    /**
     * Spring AI's Claude support is built on the Anthropic Java SDK, so failures still arrive
     * as SDK exceptions. Same mapping as Week 11, in one place.
     */
    private AiAnswer translateErrors(Supplier<AiAnswer> work) {
        try {
            return work.get();
        } catch (RateLimitException e) {                 // 429 after the SDK's own retries
            log.warn("Claude rate limit hit: {}", e.getMessage());
            throw AiException.busy(e);
        } catch (AnthropicServiceException e) {          // any other HTTP error from Anthropic
            log.error("Claude API error {}: {}", e.statusCode(), e.getMessage());
            if (e.statusCode() == 401 || e.statusCode() == 403) {
                throw AiException.notConfigured();       // missing or bad key
            }
            throw AiException.unavailable(e);
        } catch (AnthropicIoException e) {               // network problem / timeout
            log.error("Could not reach Claude: {}", e.getMessage());
            throw AiException.unavailable(e);
        }
    }
}
