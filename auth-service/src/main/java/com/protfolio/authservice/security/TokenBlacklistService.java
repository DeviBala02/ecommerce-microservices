package com.protfolio.authservice.security;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class TokenBlacklistService {
    private static final String BLACKLIST_PREFIX = "blacklist:";

    private final StringRedisTemplate redisTemplate;
    private final Set<String> inMemoryBlacklist = ConcurrentHashMap.newKeySet();

    public void blacklist(String token, long remainingValidityMs) {
        if (token == null || token.isBlank() || remainingValidityMs <= 0) {
            return;
        }

        String key = BLACKLIST_PREFIX + token;

        try {
            redisTemplate.opsForValue().set(
                    key,
                    "revoked",
                    Duration.ofMillis(remainingValidityMs)
            );
        } catch (RuntimeException ex) {
            inMemoryBlacklist.add(key);
        }
    }

    public boolean isBlacklisted(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        String key = BLACKLIST_PREFIX + token;
        if (inMemoryBlacklist.contains(key)) {
            return true;
        }

        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (RuntimeException ex) {
            return inMemoryBlacklist.contains(key);
        }
    }

}
