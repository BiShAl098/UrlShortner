package org.qalambit.urlshortner.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@RequiredArgsConstructor
@Service
public class TokenBlocklist {

    private final StringRedisTemplate redis;


    public void block(String jti, Instant expiresAt) {
        if (jti == null || expiresAt == null) return;
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if (ttl.isNegative() || ttl.isZero()) return;   // already expired, nothing to block
        redis.opsForValue().set("bl:"+jti , "1", ttl);
    }
    
    public boolean isBlocked(String jti) {
        if (jti == null) return false;
        try {
            return Boolean.TRUE.equals(redis.hasKey("bl:" + jti));
        } catch (DataAccessException e) {
            return false;
        }
    }

}
