package com.claimacademy.taskmanager.safety;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * OUR rate limit, in front of Claude's: at most N AI calls per client per minute.
 * Protects the bill (every call costs money) and keeps us under Anthropic's own limits.
 * Fixed one-minute windows, in memory: fine for one server; use Redis or a gateway for many.
 */
@Component
public class AiRateLimiter {

    private final int maxPerMinute;
    private final Clock clock;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Autowired // two constructors: tell Spring which one to use
    public AiRateLimiter(@Value("${app.ai.max-calls-per-minute:5}") int maxPerMinute) {
        this(maxPerMinute, Clock.systemUTC());
    }

    AiRateLimiter(int maxPerMinute, Clock clock) {
        this.maxPerMinute = maxPerMinute;
        this.clock = clock;
    }

    /** @return 0 if the call is allowed, otherwise the number of seconds to wait. */
    public long tryAcquire(String clientId) {
        long minute = clock.millis() / 60_000;
        Window window = windows.compute(clientId, (id, w) ->
                w == null || w.minute() != minute ? new Window(minute, 1) : new Window(minute, w.count() + 1));
        if (window.count() <= maxPerMinute) {
            return 0;
        }
        long secondsLeft = 60 - (clock.millis() / 1000) % 60;
        return Math.max(1, secondsLeft);
    }

    private record Window(long minute, int count) {
    }
}
