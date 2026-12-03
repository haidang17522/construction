package com.construction.config.cache;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.cache.CacheStatistics;
import org.springframework.data.redis.cache.CacheStatisticsCollector;
import org.springframework.data.redis.cache.RedisCacheWriter;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Slf4j
@RequiredArgsConstructor
public class NoExceptionRedisCacheWriter implements RedisCacheWriter {

    private final RedisCacheWriter delegate;

    @Override
    public void put(@NonNull String name, byte @NonNull [] key, byte @NonNull [] value, Duration ttl) {
        try {
            delegate.put(name, key, value, ttl);
        } catch (RuntimeException e) {
            log.warn("Redis down — skipping cache put. cache={}, error:{}", name, e.getMessage());
        }
    }

    @Override
    public @NonNull CompletableFuture<Void> store(@NonNull String name,  byte @NonNull [] key, byte @NonNull [] value, Duration ttl) {
        try {
            return delegate.store(name, key, value, ttl);
        } catch (RuntimeException e) {
            log.warn("Redis down — skipping cache store. cache={}, error:{}", name, e.getMessage());
            return CompletableFuture.completedFuture(null);
        }
    }

    @Override
    public @NonNull CompletableFuture<byte[]> retrieve(@NonNull String name, byte @NonNull [] key, Duration ttl) {
        try {
            return delegate.retrieve(name, key, ttl)
                    .exceptionally(ex -> {
                        if (ex.getCause() instanceof RedisConnectionFailureException
                            || ex.getCause() instanceof QueryTimeoutException) {
                            log.warn("Redis down — 1 skipping cache retrieve. cache={}, error:{}", name, ex.getMessage());
                        }
                        throw new CompletionException(ex);
                    });
        } catch (RuntimeException e) {
            log.warn("Redis down — 2 skipping cache retrieve. cache={}, error:{}", name, e.getMessage());
            return CompletableFuture.completedFuture(null);
        }
    }

    @Override
    public byte[] get(@NonNull String name, byte @NonNull [] key) {
        try {
            return delegate.get(name, key);
        } catch (RuntimeException e) {
            log.warn("Redis down — skipping cache get. cache={}, error:{}", name, e.getMessage());
            return null;
        }
    }


    @Override
    public byte[] putIfAbsent(@NonNull String name, byte @NonNull [] key, byte @NonNull [] value, Duration ttl) {
        try {
            return delegate.putIfAbsent(name, key, value, ttl);
        } catch (RuntimeException e) {
            log.warn("Redis down — skipping cache putIfAbsent. cache={}, error:{}", name, e.getMessage());
            return null;
        }
    }

    @Override
    public void evict(@NonNull String name, byte @NonNull [] key) {
        try {
            delegate.evict(name, key);
        } catch (RuntimeException e) {
            log.warn("Redis down — skipping cache evict. cache={}, error:{}", name, e.getMessage());
        }
    }

    @Override
    public void clear(@NonNull String name, byte @NonNull [] pattern) {
        try {
            delegate.clear(name, pattern);
        } catch (RuntimeException e) {
            log.warn("Redis down — skipping cache clear. cache={}, error:{}", name, e.getMessage());
        }
    }

    @Override
    public @NonNull CacheStatistics getCacheStatistics(@NonNull String cacheName) {
        return delegate.getCacheStatistics(cacheName);
    }

    @Override
    public void clearStatistics(@NonNull String name) {
        delegate.clearStatistics(name);
    }

    @Override
    public @NonNull RedisCacheWriter withStatisticsCollector(@NonNull CacheStatisticsCollector cacheStatisticsCollector) {
        return delegate.withStatisticsCollector(cacheStatisticsCollector);
    }
}
