package com.construction.config.redis;

import lombok.RequiredArgsConstructor;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.data.redis.connection.RedisConnection;

import java.util.Set;

/**
 * Guard Circuit Breaker {@code RedisConnectionFactory.getConnection()/getClusterConnection()}
 * apply for RedisTemplate, @Cacheable (async), health check.
 */
@RequiredArgsConstructor
class RedisConnectionFactoryInterceptor implements MethodInterceptor {

    /** Điểm lấy kết nối đồng bộ: RedisTemplate, RedisCacheWriter (đọc), health check đều đi qua đây. */
    private static final Set<String> GUARDED_METHODS = Set.of("getConnection", "getClusterConnection");

    /** RedisCacheWriter (Spring Data Redis 4) ghi cache bất đồng bộ qua kết nối reactive. */
    private static final Set<String> REACTIVE_METHODS = Set.of("getReactiveConnection", "getReactiveClusterConnection");

    private final RedisCircuitBreaker breaker;

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        // Chỉ chặn các method lấy kết nối (không tham số); method khác (afterPropertiesSet, destroy...) đi thẳng
        String methodName = invocation.getMethod().getName();
        if (invocation.getMethod().getParameterCount() != 0) {
            return invocation.proceed();
        }
        if (REACTIVE_METHODS.contains(methodName)) {
            return invokeReactive(invocation);
        }
        if (!GUARDED_METHODS.contains(methodName)) {
            return invocation.proceed();
        }

        // Mạch OPEN/HALF_OPEN → fail ngay, không tốn connect/command timeout
        RedisCircuitBreaker.Permission permission = breaker.tryAcquire();
        if (permission == RedisCircuitBreaker.Permission.REJECTED) {
            throw new RedisCircuitOpenException();
        }
        boolean probe = permission == RedisCircuitBreaker.Permission.PROBE;

        // Lỗi ngay khi lấy kết nối (connect/pool) cũng tính vào breaker
        RedisConnection connection;
        try {
            connection = (RedisConnection) invocation.proceed();
        } catch (Throwable ex) {
            if (probe) {
                breaker.probeFailed(ex);
            } else {
                breaker.onFailure(ex);
            }
            throw ex;
        }

        if (probe) {
            probe(connection);
        }
        // Bọc connection để ghi nhận thành công/lỗi của từng lệnh
        return RedisCommandInterceptor.proxy(connection, breaker);
    }

    /**
     * Kết nối reactive chỉ được cấp khi mạch CLOSED và không nhận quyền probe
     * (probe luôn đi đường đồng bộ). Chỉ đếm lỗi connect, không theo dõi từng lệnh reactive.
     */
    private Object invokeReactive(MethodInvocation invocation) throws Throwable {
        if (breaker.getState() != RedisCircuitBreaker.State.CLOSED) {
            throw new RedisCircuitOpenException();
        }
        try {
            return invocation.proceed();
        } catch (Throwable ex) {
            breaker.onFailure(ex);
            throw ex;
        }
    }

    /**
     * PING đồng bộ ngay trong lần gọi của thread nhận PROBE → HALF_OPEN luôn kết thúc
     * (CLOSED hoặc OPEN), không bị treo nếu request đó không gửi lệnh nào.
     */
    private void probe(RedisConnection connection) {
        try {
            connection.ping();
            breaker.probeSucceeded();
        } catch (Throwable ex) {
            breaker.probeFailed(ex);
            closeQuietly(connection);
            throw ex;
        }
    }

    private static void closeQuietly(RedisConnection connection) {
        try {
            connection.close();
        } catch (RuntimeException ignored) {
            // probe đã lỗi, lỗi đóng kết nối không cần xử lý thêm
        }
    }
}
