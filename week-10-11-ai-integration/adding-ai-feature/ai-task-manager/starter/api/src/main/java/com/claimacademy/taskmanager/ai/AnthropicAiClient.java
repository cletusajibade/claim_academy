package com.claimacademy.taskmanager.ai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.errors.AnthropicIoException;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.errors.RateLimitException;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.TextBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * The ONLY class that knows about the Anthropic SDK.
 * It turns SDK exceptions into our own AiException so controllers stay simple.
 */
@Component
public class AnthropicAiClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(AnthropicAiClient.class);

    private final AnthropicClient client;
    private final String model;
    private final boolean configured;

    public AnthropicAiClient(@Value("${app.ai.api-key}") String apiKey,
                             @Value("${app.ai.model}") String model,
                             @Value("${app.ai.timeout-seconds}") long timeoutSeconds) {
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
        if (!configured) {
            throw AiException.notConfigured();
        }
        MessageCreateParams params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(request.maxTokens())
                .system(request.system())
                .addUserMessage(request.userMessage())
                .build();
        try {
            // TODO B — call Claude and turn the Message into an AiAnswer:
            //   1. Message message = client.messages().create(params);
            Message message = client.messages().create(params);
            //   2. join the TEXT blocks: message.content().stream()
            //          .flatMap(block -> block.text().stream()).map(TextBlock::text)...
            String text = message.content().stream()
                    .flatMap(block->block.text().stream())
                    .map(TextBlock::text)
                    .collect(Collectors.joining());
            //   3. stopReason: message.stopReason().map(Object::toString).orElse("unknown")
            String stopReason = message.stopReason().map(Objects::toString).orElse("Unknown");
            //   4. log the token counts, then
            //      return new AiAnswer(text, stopReason, inputTokens, outputTokens);
            log.info("Claude Call: model={} in={} out={} stop={}", model, message.usage().inputTokens(), message.usage().outputTokens(), stopReason);
            return new AiAnswer(text, stopReason, message.usage().inputTokens(),message.usage().outputTokens());
            //throw new UnsupportedOperationException("TODO B: call Claude");
        } catch (RateLimitException e) {                 // 429 after the SDK's own retries
            throw AiException.busy(e);
        } catch (AnthropicServiceException e) {          // any other HTTP error from Anthropic
            log.error("Claude API error {}: {}", e.statusCode(), e.getMessage());
            if (e.statusCode() == 401 || e.statusCode() == 403) {
                throw AiException.notConfigured();       // bad key: the user can't fix that
            }
            throw AiException.unavailable(e);
        } catch (AnthropicIoException e) {               // network problem / timeout
            throw AiException.unavailable(e);
        }
    }
}
