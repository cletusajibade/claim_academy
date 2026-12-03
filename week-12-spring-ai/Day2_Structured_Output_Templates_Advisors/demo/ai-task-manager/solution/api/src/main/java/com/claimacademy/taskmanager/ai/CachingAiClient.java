package com.claimacademy.taskmanager.ai;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Decorator: the same request twice → the second answer comes from memory: no tokens, no wait.
 * Only for answers that are fine to reuse (suggestions for the same task). Streaming is not cached.
 *
 * Not the same as Anthropic's PROMPT caching (cache_control), which makes a repeated long
 * PREFIX cheaper on Anthropic's side. This cache skips the call completely.
 */
public class CachingAiClient implements AiClient {

    private final AiClient next;
    private final UsageTracker tracker;
    private final Duration ttl;
    private final Clock clock;
    private final Map<AiRequest, CacheEntry> cache;

    public CachingAiClient(AiClient next, UsageTracker tracker, int maxEntries, Duration ttl, Clock clock) {
        this.next = next;
        this.tracker = tracker;
        this.ttl = ttl;
        this.clock = clock;
        // LinkedHashMap in access order = a tiny LRU cache: the oldest entry is dropped when full
        this.cache = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<AiRequest, CacheEntry> eldest) {
                return size() > maxEntries;
            }
        };
    }

    @Override
    public AiAnswer complete(AiRequest request) {     // AiRequest is a record: equals/hashCode come free
        synchronized (cache) {
            CacheEntry hit = cache.get(request);
            if (hit != null && hit.expires().isAfter(clock.instant())) {
                tracker.recordCacheHit();
                return hit.answer();
            }
        }
        AiAnswer answer = next.complete(request);
        synchronized (cache) {
            cache.put(request, new CacheEntry(answer, clock.instant().plus(ttl)));
        }
        return answer;
    }

    @Override
    public AiAnswer stream(AiRequest request, Consumer<String> onText) {
        return next.stream(request, onText);
    }

    @Override
    public long countInputTokens(AiRequest request) {
        return next.countInputTokens(request);
    }

    private record CacheEntry(AiAnswer answer, Instant expires) {
    }
}
