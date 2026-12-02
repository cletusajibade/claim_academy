package com.claimacademy.taskmanager.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Counts every AI call and its tokens so we can see what the feature costs.
 * Prices are per MILLION tokens and come from configuration: check the current
 * pricing page for the model you use and update application.properties.
 */
@Component
public class UsageTracker {

    private final AtomicLong calls = new AtomicLong();
    private final AtomicLong cacheHits = new AtomicLong();
    private final AtomicLong inputTokens = new AtomicLong();
    private final AtomicLong outputTokens = new AtomicLong();
    private final double inputPricePerMillion;
    private final double outputPricePerMillion;

    public UsageTracker(@Value("${app.ai.price.input-per-million:0.10}") double inputPricePerMillion,
                        @Value("${app.ai.price.output-per-million:0.50}") double outputPricePerMillion) {
        this.inputPricePerMillion = inputPricePerMillion;
        this.outputPricePerMillion = outputPricePerMillion;
    }

    /** Called by UsageAdvisor after every real model call. */
    public void record(long input, long output) {
        calls.incrementAndGet();
        inputTokens.addAndGet(input);
        outputTokens.addAndGet(output);
    }

    public void recordCacheHit() {
        cacheHits.incrementAndGet();
    }

    /** cost = input tokens × input price + output tokens × output price (prices per 1,000,000 tokens) */
    public double costOf(long input, long output) {
        return input * inputPricePerMillion / 1_000_000 + output * outputPricePerMillion / 1_000_000;
    }

    public UsageReport report() {
        long in = inputTokens.get();
        long out = outputTokens.get();
        return new UsageReport(calls.get(), cacheHits.get(), in, out, costOf(in, out));
    }

    public record UsageReport(long calls, long cacheHits, long inputTokens, long outputTokens,
                              double estimatedCostUsd) {
    }
}
