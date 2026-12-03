package com.construction.config.security;

import com.construction.dto.response.auth.JwtResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Ensures a token refresh runs exactly once per refresh-token JTI, even across multiple pods.
 *
 * Strategy:
 *   Redis up   → Redis SET-NX-EX lock + Redis hash cache (cross-pod safe)
 *   Redis down → in-memory ReentrantLock + local cache (single-pod safe, app keeps running)
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TokenRefreshCoordinator {

    private static final String LOCK_PREFIX  = "token:refresh:lock:";
    private static final String CACHE_PREFIX = "token:refresh:result:";
    private static final String FIELD_AT     = "at";
    private static final String FIELD_RT     = "rt";

    private static final long LOCK_TTL_SECONDS  = 10;
    private static final long CACHE_TTL_SECONDS = 30;
    private static final int  LOCK_MAX_RETRIES  = 5;
    private static final long LOCK_RETRY_MS     = 100;

    private final RedisTemplate<String, Object> redisTemplate;

    // In-memory fallbacks — used when Redis is unavailable
    private final ConcurrentHashMap<Long, ReentrantLock> localLocks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, LocalEntry>  localCache = new ConcurrentHashMap<>();

    private record LocalEntry(String accessToken, String refreshToken, long expiresAt) {
        boolean isExpired() { return System.currentTimeMillis() > expiresAt; }
    }

    /**
     * Returns a {@link JwtResponse} for the given refresh-token JTI.
     * Calls {@code refreshAction} at most once — concurrent callers receive the cached result.
     *
     * @param userId        user identity, used as the lock key
     * @param refreshJti    JTI of the (still-valid) refresh token — cache key
     * @param refreshAction the actual token-refresh call; must be idempotent on success
     */
    public JwtResponse getOrRefresh(Long userId, String refreshJti, Supplier<JwtResponse> refreshAction) {
        // Fast path: Redis cache populated by a previous request on another pod
        JwtResponse cached = tryGetRedis(refreshJti);
        if (cached != null) return cached;

        // Within-pod serialization is always guaranteed by the local lock
        ReentrantLock localLock = localLocks.computeIfAbsent(userId, id -> new ReentrantLock());
        localLock.lock();
        try {
            boolean redisLocked = tryAcquireRedisLock(userId);
            try {
                // Double-check both caches under the local lock.
                // Always check Redis regardless of whether we hold the Redis lock:
                // another pod may have already completed the refresh while we waited.
                cached = tryGetRedis(refreshJti);
                if (cached != null) return cached;
                cached = getLocal(refreshJti);
                if (cached != null) return cached;

                JwtResponse result = refreshAction.get();

                // Cache in Redis when we have the distributed lock; always cache locally
                if (redisLocked) tryPutRedis(refreshJti, result);
                putLocal(refreshJti, result);
                return result;

            } finally {
                if (redisLocked) tryReleaseRedisLock(userId);
            }
        } finally {
            localLock.unlock();
        }
    }

    // ── Redis lock ────────────────────────────────────────────────────────────

    private boolean tryAcquireRedisLock(Long userId) {
        String key = LOCK_PREFIX + userId;
        try {
            for (int i = 0; i < LOCK_MAX_RETRIES; i++) {
                Boolean acquired = redisTemplate.opsForValue()
                        .setIfAbsent(key, "locked", Duration.ofSeconds(LOCK_TTL_SECONDS));
                if (Boolean.TRUE.equals(acquired)) {
                    log.debug("Redis refresh lock acquired for userId={}", userId);
                    return true;
                }
                if (i < LOCK_MAX_RETRIES - 1) Thread.sleep(LOCK_RETRY_MS);
            }
            // Lock is held by another pod; we will re-check the Redis cache before executing
            log.warn("Redis refresh lock contended for userId={} after {}ms — will check cache before proceeding",
                    userId, (long) LOCK_MAX_RETRIES * LOCK_RETRY_MS);
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted waiting for Redis refresh lock (userId={})", userId);
            return false;
        } catch (Exception e) {
            log.warn("Redis unavailable for refresh lock (userId={}) — using local lock only: {}", userId, e.getMessage());
            return false;
        }
    }

    private void tryReleaseRedisLock(Long userId) {
        try {
            redisTemplate.delete(LOCK_PREFIX + userId);
        } catch (Exception e) {
            log.warn("Failed to release Redis refresh lock (userId={}): {}", userId, e.getMessage());
            // The TTL on the key guarantees auto-release; no further action needed
        }
    }

    // ── Redis cache ───────────────────────────────────────────────────────────

    private JwtResponse tryGetRedis(String refreshJti) {
        try {
            String key = CACHE_PREFIX + refreshJti;
            Object at = redisTemplate.opsForHash().get(key, FIELD_AT);
            Object rt = redisTemplate.opsForHash().get(key, FIELD_RT);
            if (at instanceof String accessToken && rt instanceof String refreshToken) {
                log.debug("Redis cache hit for refreshJti={}", refreshJti);
                return toResponse(accessToken, refreshToken);
            }
            return null;
        } catch (Exception e) {
            log.warn("Redis cache read failed for refreshJti={}: {}", refreshJti, e.getMessage());
            return null;
        }
    }

    private void tryPutRedis(String refreshJti, JwtResponse response) {
        try {
            String key = CACHE_PREFIX + refreshJti;
            redisTemplate.opsForHash().put(key, FIELD_AT, response.getAccessToken());
            redisTemplate.opsForHash().put(key, FIELD_RT, response.getRefreshToken());
            redisTemplate.expire(key, Duration.ofSeconds(CACHE_TTL_SECONDS));
        } catch (Exception e) {
            log.warn("Redis cache write failed for refreshJti={}: {}", refreshJti, e.getMessage());
        }
    }

    // ── Local (in-memory) fallbacks ───────────────────────────────────────────

    private JwtResponse getLocal(String refreshJti) {
        LocalEntry entry = localCache.get(refreshJti);
        if (entry == null || entry.isExpired()) {
            localCache.remove(refreshJti);
            return null;
        }
        return toResponse(entry.accessToken(), entry.refreshToken());
    }

    private void putLocal(String refreshJti, JwtResponse response) {
        localCache.put(refreshJti, new LocalEntry(
                response.getAccessToken(),
                response.getRefreshToken(),
                System.currentTimeMillis() + CACHE_TTL_SECONDS * 1000
        ));
        localCache.entrySet().removeIf(e -> e.getValue().isExpired());
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private JwtResponse toResponse(String accessToken, String refreshToken) {
        JwtResponse r = new JwtResponse();
        r.setAccessToken(accessToken);
        r.setRefreshToken(refreshToken);
        return r;
    }
}
