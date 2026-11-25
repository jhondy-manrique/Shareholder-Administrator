package com.clinicamedicalduarte.sociospro.auth.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginRateLimitService {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private static final int MAX_GLOBAL_ATTEMPTS = 100;
    private static final int MAX_USER_ATTEMPTS = 5;
    private static final Duration BLOCK_DURATION = Duration.ofMinutes(15);

    public boolean tryConsumeGlobal(String clientIp) {
        String key = "IP:" + clientIp;
        Bucket bucket = this.buckets.computeIfAbsent(key, k -> createNewBucket(MAX_GLOBAL_ATTEMPTS));
        return bucket.tryConsume(1);
    }


    public boolean isUserBlocked(String clientIp, String email) {
        String key = "USER" + ":" + clientIp + ":" + email;
        Bucket bucket = this.buckets.computeIfAbsent(key, k -> createNewBucket(MAX_USER_ATTEMPTS));
        return bucket.getAvailableTokens() <= 0;
    }

    public void recordUserFailure(String clientIp, String email) {
        String key = "USER" + ":" + clientIp + ":" + email;
        Bucket bucket = this.buckets.computeIfAbsent(key, k -> createNewBucket(MAX_USER_ATTEMPTS));
        bucket.tryConsume(1);
    }

    public void resetUserAttempts(String clientIp, String email) {
        String key = "USER" + ":" + clientIp + ":" + email;
        this.buckets.remove(key);
    }

    private Bucket createNewBucket(int maxAttempts) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(maxAttempts)
                .refillIntervally(maxAttempts, BLOCK_DURATION)
                .build();

        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}