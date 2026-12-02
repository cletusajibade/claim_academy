package com.claimacademy.taskmanager.support;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import reactor.core.publisher.Flux;

import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Plays Claude in tests: answers with the text you set, and remembers every prompt it was sent.
 * Everything above the model (ChatClient, advisors, tools, memory, our services) runs for real.
 *
 * Wednesday: it can also ASK FOR A TOOL, like Claude does:
 *   model.callTool("createTask", "{\"title\": \"Buy milk\"}");   // first model call → tool request
 *   model.reply("Done! I created it.");                           // next model call → final text
 */
public class FakeChatModel implements ChatModel {

    private final List<Prompt> prompts = new CopyOnWriteArrayList<>();
    private final Deque<ChatResponse> script = new ConcurrentLinkedDeque<>();
    private volatile String reply = "";
    private volatile RuntimeException failure;

    public void reply(String text) {
        this.reply = text;
        this.failure = null;
    }

    public void callTool(String toolName, String argumentsJson) {
        var toolCall = new AssistantMessage.ToolCall("call_" + (script.size() + 1), "function", toolName, argumentsJson);
        var message = AssistantMessage.builder().content("").toolCalls(List.of(toolCall)).build();
        var metadata = ChatGenerationMetadata.builder().finishReason("tool_use").build();
        script.add(new ChatResponse(List.of(new Generation(message, metadata))));
    }

    public void fail(RuntimeException e) {
        this.failure = e;
    }

    public List<Prompt> prompts() {
        return prompts;
    }

    public Prompt lastPrompt() {
        return prompts.get(prompts.size() - 1);
    }

    /** The names of the tools Spring AI offered the model in this prompt. */
    public static List<String> toolNames(Prompt prompt) {
        if (prompt.getOptions() instanceof ToolCallingChatOptions options && options.getToolCallbacks() != null) {
            return options.getToolCallbacks().stream().map(t -> t.getToolDefinition().name()).toList();
        }
        return List.of();
    }

    public void reset() {
        prompts.clear();
        script.clear();
        reply("");
    }

    /** Like a real tool-capable model: Spring AI attaches tool definitions to these options. */
    @Override
    public ChatOptions getOptions() {
        return ToolCallingChatOptions.builder().build();
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        prompts.add(prompt);
        if (failure != null) {
            throw failure;
        }
        ChatResponse scripted = script.poll();
        if (scripted != null) {
            return scripted;
        }
        var metadata = ChatGenerationMetadata.builder().finishReason("end_turn").build();
        return new ChatResponse(List.of(new Generation(new AssistantMessage(reply), metadata)));
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        return Flux.just(call(prompt));
    }
}
