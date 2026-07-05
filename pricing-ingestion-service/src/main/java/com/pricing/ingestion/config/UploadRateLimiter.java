package com.pricing.ingestion.config;

import com.pricing.common.exception.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class UploadRateLimiter {

    private final int maxPerHour;
    private final Map<String, Deque<Instant>> uploadsByUser = new ConcurrentHashMap<>();

    public UploadRateLimiter(@Value("${pricing.upload.max-per-hour:10}") int maxPerHour) {
        this.maxPerHour = maxPerHour;
    }

    public void checkAllowed(String user) {
        String key = user != null ? user : "anonymous";
        Deque<Instant> window = uploadsByUser.computeIfAbsent(key, k -> new ArrayDeque<>());
        Instant cutoff = Instant.now().minusSeconds(3600);
        synchronized (window) {
            while (!window.isEmpty() && window.peekFirst().isBefore(cutoff)) {
                window.pollFirst();
            }
            if (window.size() >= maxPerHour) {
                throw new ValidationException("Upload rate limit exceeded: max " + maxPerHour + " uploads per hour");
            }
            window.addLast(Instant.now());
        }
    }
}
