package com.claimacademy.taskmanager.improve;

import com.claimacademy.taskmanager.ai.AiException;
import jakarta.annotation.PreDestroy;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api/tasks/improve")
public class ImproveController {

    private static final Logger log = LoggerFactory.getLogger(ImproveController.class);

    private final ImproveService improveService;
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public ImproveController(ImproveService improveService) {
        this.improveService = improveService;
    }

    /** Non-streaming: the browser waits, then gets {original, improved, redacted}. */
    @PostMapping
    public ImproveResponse improve(@Valid @RequestBody ImproveRequest request) {
        return improveService.improve(request);
    }

    /**
     * Streaming with Server-Sent Events. The browser receives:
     *   event: delta  data: {"text": "Book a"}     (many times)
     *   event: done   data: {original, improved, redacted}   (validated result)
     *   event: error  data: {"message": "..."}     (if anything fails)
     */
    @PostMapping("/stream")
    public SseEmitter improveStream(@Valid @RequestBody ImproveRequest request) {
        SseEmitter emitter = new SseEmitter(60_000L);   // ms before Spring gives up on the stream
        executor.execute(() -> {                        // free the request thread while Claude writes
            try {
                ImproveResponse result = improveService.improveStreaming(request,
                        text -> send(emitter, "delta", Map.of("text", text)));
                send(emitter, "done", result);
                emitter.complete();
            } catch (AiException e) {
                send(emitter, "error", Map.of("message", e.getMessage()));
                emitter.complete();
            } catch (RuntimeException e) {
                log.error("Streaming failed", e);
                emitter.completeWithError(e);
            }
        });
        return emitter;
    }

    private static void send(SseEmitter emitter, String event, Object data) {
        try {
            emitter.send(SseEmitter.event().name(event).data(data));
        } catch (IOException e) {
            throw new IllegalStateException("Browser disconnected", e); // user closed the tab
        }
    }

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }
}
