package com.claimacademy.taskmanager.ai;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class CachingAiClientTest {

    private final AiRequest request = new AiRequest("system", "Plan the offsite", 300);

    @Test
    void secondIdenticalRequestIsFreeAndNotCountedAsACall() {
        AtomicInteger realCalls = new AtomicInteger();
        UsageTracker tracker = new UsageTracker(0.10, 0.50);
        AiClient claude = r -> {
            realCalls.incrementAndGet();
            tracker.record(1000, 200);           // in the real app, UsageAdvisor does this
            return new AiAnswer("{}", "end_turn", 1000, 200);
        };
        AiClient client = new CachingAiClient(claude, tracker,
                10, Duration.ofMinutes(30), Clock.systemUTC());

        client.complete(request);
        client.complete(request);
        client.complete(new AiRequest("system", "Something else", 300));

        assertThat(realCalls.get()).isEqualTo(2);
        var report = tracker.report();
        assertThat(report.calls()).isEqualTo(2);
        assertThat(report.cacheHits()).isEqualTo(1);
        assertThat(report.inputTokens()).isEqualTo(2000);
    }

    @Test
    void expiredEntriesAreFetchedAgain() {
        AtomicInteger realCalls = new AtomicInteger();
        AiClient claude = r -> {
            realCalls.incrementAndGet();
            return new AiAnswer("x", "end_turn", 1, 1);
        };
        MutableClock clock = new MutableClock(Instant.parse("2026-11-27T10:00:00Z"));
        AiClient client = new CachingAiClient(claude, new UsageTracker(0, 0), 10, Duration.ofMinutes(30), clock);

        client.complete(request);
        clock.now = clock.now.plus(Duration.ofMinutes(31));
        client.complete(request);

        assertThat(realCalls.get()).isEqualTo(2);
    }

    @Test
    void costIsTokensTimesPricePerMillion() {
        UsageTracker tracker = new UsageTracker(0.10, 0.50);

        // 1,000,000 input tokens at $0.10 + 200,000 output tokens at $0.50 = $0.10 + $0.10
        assertThat(tracker.costOf(1_000_000, 200_000)).isEqualTo(0.20, org.assertj.core.data.Offset.offset(1e-9));
    }

    /** A clock we can move forward in tests. */
    static class MutableClock extends Clock {
        Instant now;

        MutableClock(Instant start) {
            this.now = start;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
