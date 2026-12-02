package com.claimacademy.taskmanager.safety;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class AiRateLimiterTest {

    @Test
    void allowsNCallsPerMinuteThenAsksToWait() {
        Clock at10s = Clock.fixed(Instant.parse("2026-11-26T10:00:10Z"), ZoneOffset.UTC);
        AiRateLimiter limiter = new AiRateLimiter(2, at10s);

        assertThat(limiter.tryAcquire("ana")).isZero();
        assertThat(limiter.tryAcquire("ana")).isZero();
        assertThat(limiter.tryAcquire("ana")).isEqualTo(50);   // wait until 10:01:00
        assertThat(limiter.tryAcquire("ben")).isZero();        // each client has its own count
    }

    @Test
    void newMinuteStartsANewWindow() {
        AiRateLimiter first = new AiRateLimiter(1, Clock.fixed(Instant.parse("2026-11-26T10:00:59Z"), ZoneOffset.UTC));
        assertThat(first.tryAcquire("ana")).isZero();
        assertThat(first.tryAcquire("ana")).isPositive();
    }
}
