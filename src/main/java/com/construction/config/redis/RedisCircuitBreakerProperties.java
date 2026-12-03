package com.construction.config.redis;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** Properties Config Circuit Breaker Redis (wrapper RedisConnectionFactory). */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.redis.circuit-breaker")
public class RedisCircuitBreakerProperties {

    /** false → không bọc RedisConnectionFactory, hành vi như trước khi có breaker. */
    private boolean enabled = true;

    /** Số lỗi hạ tầng (mất kết nối/timeout) liên tiếp để chuyển CLOSED → OPEN. */
    private int failureThreshold = 3;

    /** Thời gian giữ OPEN (bỏ qua Redis) trước khi cho 1 request probe thử lại. */
    private Duration openDuration = Duration.ofSeconds(60);
}
