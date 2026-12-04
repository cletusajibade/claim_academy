package com.claimacademy.taskmanager.ai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.http.StreamResponse;
import com.anthropic.errors.AnthropicIoException;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.errors.RateLimitException;
import com.anthropic.helpers.MessageAccumulator;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCountTokensParams;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.RawMessageStreamEvent;
import com.anthropic.models.messages.TextBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * The ONLY class that knows about the Anthropic SDK.
 * It turns SDK exceptions into our own AiException so controllers stay simple.
 * Friday: created in AiConfig (not @Component) because it is wrapped by the caching and usage layers.
 */
public class AnthropicAiClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(AnthropicAiClient.class);

    private final AnthropicClient client;
    private final String model;
    private final boolean configured;

    public AnthropicAiClient(String apiKey, String model, long timeoutSeconds) {
        this.configured = apiKey != null && !apiKey.isBlank();
        this.model = model;
        // One client for the whole app: it holds a connection pool. Retries 429/5xx twice by itself.
        this.client = AnthropicOkHttpClient.builder()
                .apiKey(configured ? apiKey : "not-set")
                .maxRetries(2)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .build();
        if (!configured) {
            log.warn("ANTHROPIC_API_KEY is not set: AI endpoints will answer 503.");
        }
    }

    @Override
    public AiAnswer complete(AiRequest request) {
        return call(() -> toAnswer(client.messages().create(params(request))));
    }

    /** Streaming: text arrives in small pieces ("deltas"); the accumulator rebuilds the full Message. */
    @Override
    public AiAnswer stream(AiRequest request, Consumer<String> onText) {
        return call(() -> {
            MessageAccumulator accumulator = MessageAccumulator.create();
            try (StreamResponse<RawMessageStreamEvent> stream =
                         client.messages().createStreaming(params(request))) {
                stream.stream()
                        .peek(accumulator::accumulate)
                        .flatMap(event -> event.contentBlockDelta().stream())
                        .flatMap(delta -> delta.delta().text().stream())
                        .forEach(textDelta -> onText.accept(textDelta.text()));
            }
            return toAnswer(accumulator.message());
        });
    }

    /** Exact count from the API (free to call, but it is still a network round trip). */
    @Override
    public long countInputTokens(AiRequest request) {
        if (!configured) {
            throw AiException.notConfigured();
        }
        MessageCountTokensParams params = MessageCountTokensParams.builder()
                .model(model)
                .system(request.system())
                .addUserMessage(request.userMessage())
                .build();
        return call(() -> new AiAnswer("", "count", client.messages().countTokens(params).inputTokens(), 0))
                .inputTokens();
    }

    private MessageCreateParams params(AiRequest request) {
        if (!configured) {
            throw AiException.notConfigured();
        }
        return MessageCreateParams.builder()
                .model(model)
                .maxTokens(request.maxTokens())
                .system(request.system())
                .addUserMessage(request.userMessage())
                .build();
    }

    private AiAnswer toAnswer(Message message) {
        // content can hold several blocks (e.g. "thinking" then "text"): keep only text
        String text = message.content().stream()
                .flatMap(block -> block.text().stream())
                .map(TextBlock::text)
                .collect(Collectors.joining());
        String stopReason = message.stopReason().map(Object::toString).orElse("unknown");
        long in = message.usage().inputTokens();
        long out = message.usage().outputTokens();
        log.info("Claude call: model={} in={} out={} stop={}", model, in, out, stopReason);
        return new AiAnswer(text, stopReason, in, out);
    }

    /** One place that turns every SDK failure into an AiException with a user-friendly message. */
    private AiAnswer call(Supplier<AiAnswer> work) {
        try {
            return work.get();
        } catch (RateLimitException e) {                 // 429 after the SDK's own 2 retries
            log.warn("Claude rate limit hit: {}", e.getMessage());
            throw AiException.busy(e);
        } catch (AnthropicServiceException e) {          // any other HTTP error from Anthropic
            log.error("Claude API error {}: {}", e.statusCode(), e.getMessage());
            if (e.statusCode() == 401 || e.statusCode() == 403) {
                throw AiException.notConfigured();       // bad key: the user can't fix that
            }
            throw AiException.unavailable(e);
        } catch (AnthropicIoException e) {               // network problem / timeout
            log.error("Could not reach Claude: {}", e.getMessage());
            throw AiException.unavailable(e);
        }
    }
}
