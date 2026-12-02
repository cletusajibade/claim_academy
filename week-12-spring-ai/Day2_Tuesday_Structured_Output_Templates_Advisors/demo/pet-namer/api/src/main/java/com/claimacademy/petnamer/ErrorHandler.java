package com.claimacademy.petnamer;

import com.anthropic.errors.AnthropicException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** Every problem becomes {"message": "..."} — something the user can read and act on. */
@RestControllerAdvice
public class ErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);

    // 400 — bad input, Claude is never called
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> badInput(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }

    // 502 — Claude answered, but we couldn't use the answer
    @ExceptionHandler(AiAnswerException.class)
    public ResponseEntity<Map<String, String>> badAnswer(AiAnswerException e) {
        return ResponseEntity.status(502).body(Map.of("message", e.getMessage()));
    }

    // 503 — bad key, rate limit, network. Spring AI's Claude support is built on the
    // same Anthropic Java SDK, so its exceptions still arrive here unchanged.
    @ExceptionHandler(AnthropicException.class)
    public ResponseEntity<Map<String, String>> aiDown(AnthropicException e) {
        log.error("Claude error: {}", e.getMessage());               // details stay in the server log
        return ResponseEntity.status(503).body(Map.of("message", "The AI is not available right now. Please try again later."));
    }
}
