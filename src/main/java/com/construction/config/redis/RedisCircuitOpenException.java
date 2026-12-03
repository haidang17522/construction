package com.construction.config.redis;

import org.springframework.data.redis.RedisConnectionFailureException;

/**
 * Ném khi mạch đang OPEN — request không chạm tới Redis.
 * Kế thừa RedisConnectionFailureException để các chỗ đang catch lỗi Redis vẫn fallback DB như cũ.
 */
public class RedisCircuitOpenException extends RedisConnectionFailureException {

    public RedisCircuitOpenException() {
        super("Redis circuit breaker OPEN — ignore Redis");
    }

    /** Bỏ stack trace: ném ở mọi request khi mạch OPEN nên cần rẻ và log gọn. */
    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
