package com.claimacademy.taskmanager.ai;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Cost visibility: how much have we used, and how much would a prompt cost before we send it? */
@RestController
@RequestMapping("/api/ai")
public class AiUsageController {

    private final UsageTracker tracker;
    private final AiClient ai;

    public AiUsageController(UsageTracker tracker, AiClient ai) {
        this.tracker = tracker;
        this.ai = ai;
    }

    @GetMapping("/usage")
    public UsageTracker.UsageReport usage() {
        return tracker.report();
    }

    /** Count tokens for a system prompt + message, and estimate the input cost. */
    @PostMapping("/count-tokens")
    public TokenCount countTokens(@Valid @RequestBody CountRequest request) {
        AiRequest aiRequest = new AiRequest(request.system() == null ? "" : request.system(), request.text(), 1);
        long exact = ai.countInputTokens(aiRequest);
        long rough = Math.max(1, (aiRequest.system().length() + request.text().length()) / 4);
        return new TokenCount(exact, rough, tracker.costOf(exact, 0));
    }

    public record CountRequest(
            String system,
            @NotBlank(message = "text is required") @Size(max = 20_000) String text) {
    }

    public record TokenCount(long inputTokens, long roughEstimate, double inputCostUsd) {
    }
}
