package com.construction.config.redis;

import com.construction.utils.TraceUtil;
import io.lettuce.core.RedisCommandExecutionException;
import io.lettuce.core.RedisCommandInterruptedException;
import io.lettuce.core.RedisException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.PoolException;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongSupplier;

/**
 * Circuit breaker 3 trạng thái cho Redis: CLOSED → OPEN → HALF_OPEN.
 *
 * <p>Lock-free (CAS): hết thời gian mở, chỉ đúng 1 thread nhận quyền PROBE, các thread khác
 * bị từ chối ngay cho tới khi probe kết thúc — tránh cả loạt request cùng chờ timeout.
 * Chỉ lỗi hạ tầng (mất kết nối, timeout, pool) mới được đếm; lỗi lệnh/serialize thì không.
 */
@Slf4j
public class RedisCircuitBreaker {

    /** CLOSED: dùng Redis bình thường · OPEN: bỏ qua Redis · HALF_OPEN: đang có 1 probe thử lại. */
    public enum State { CLOSED, OPEN, HALF_OPEN }

    /** ALLOWED: được gọi Redis · PROBE: được gọi để thử (chỉ 1 thread) · REJECTED: không gọi, fallback. */
    public enum Permission { ALLOWED, PROBE, REJECTED }

    /** Snapshot bất biến để CAS state + thời điểm mở cùng lúc. */
    private record Snapshot(State state, long openedAt) {
    }

    private static final Snapshot CLOSED_SNAPSHOT = new Snapshot(State.CLOSED, 0L);

    private final int failureThreshold;
    private final long openDurationMs;
    /** Nguồn thời gian (epoch millis) — inject được để test. */
    private final LongSupplier clock;

    private final AtomicReference<Snapshot> snapshot = new AtomicReference<>(CLOSED_SNAPSHOT);

    /** Số lỗi hạ tầng liên tiếp khi CLOSED; reset khi có lệnh thành công hoặc khi mở mạch. */
    private final AtomicInteger consecutiveFailures = new AtomicInteger();

    public RedisCircuitBreaker(RedisCircuitBreakerProperties properties) {
        this(properties.getFailureThreshold(), properties.getOpenDuration().toMillis(), System::currentTimeMillis);
    }

    /** Dùng cho test: truyền clock giả để điều khiển thời gian. */
    RedisCircuitBreaker(int failureThreshold, long openDurationMs, LongSupplier clock) {
        this.failureThreshold = Math.max(1, failureThreshold);
        this.openDurationMs = Math.max(0L, openDurationMs);
        this.clock = clock;
    }

    /** Trạng thái hiện tại — không đổi trạng thái (khác tryAcquire). */
    public State getState() {
        return snapshot.get().state();
    }

    /** Xin quyền gọi Redis. OPEN hết hạn → chỉ thread CAS được PROBE. */
    public Permission tryAcquire() {
        Snapshot current = snapshot.get();
        return switch (current.state()) {
            case CLOSED -> Permission.ALLOWED;
            case HALF_OPEN -> Permission.REJECTED;
            case OPEN -> {
                // Chưa hết thời gian mở → vẫn bỏ qua Redis
                if (clock.getAsLong() - current.openedAt() < openDurationMs) {
                    yield Permission.REJECTED;
                }
                // Hết hạn: nhiều thread cùng CAS OPEN → HALF_OPEN, chỉ 1 thread thắng và được probe
                yield snapshot.compareAndSet(current, new Snapshot(State.HALF_OPEN, current.openedAt()))
                        ? Permission.PROBE
                        : Permission.REJECTED;
            }
        };
    }

    /** Lệnh Redis thành công → reset bộ đếm lỗi liên tiếp (không đổi trạng thái). */
    public void onSuccess() {
        // Đọc trước khi ghi: tránh ghi biến volatile ở mọi lệnh trên hot path
        if (consecutiveFailures.get() != 0) {
            consecutiveFailures.set(0);
        }
    }

    /** Lệnh Redis lỗi. Chỉ đếm lỗi hạ tầng; đủ ngưỡng khi đang CLOSED → mở mạch. */
    public void onFailure(Throwable ex) {
        if (!isRedisUnavailable(ex) || getState() != State.CLOSED) {
            return;
        }
        if (consecutiveFailures.incrementAndGet() < failureThreshold) {
            return;
        }
        // Chỉ thread thắng CAS mở mạch và ghi log, tránh log trùng khi nhiều lỗi đồng thời
        Snapshot current = snapshot.get();
        if (current.state() == State.CLOSED
                && snapshot.compareAndSet(current, new Snapshot(State.OPEN, clock.getAsLong()))) {
            consecutiveFailures.set(0);
            log.warn("[{}]>>> RedisCircuitBreaker.onFailure(): {} lỗi liên tiếp — OPEN, bỏ qua Redis {}ms: {}",
                    TraceUtil.getRequestId(), failureThreshold, openDurationMs, ex.getMessage());
        }
    }

    /** Probe (PING) thành công → CLOSED, dùng Redis trở lại. */
    public void probeSucceeded() {
        Snapshot current = snapshot.get();
        if (current.state() == State.HALF_OPEN && snapshot.compareAndSet(current, CLOSED_SNAPSHOT)) {
            consecutiveFailures.set(0);
            log.info("[{}]>>> RedisCircuitBreaker.probeSucceeded(): Redis đã sống lại — CLOSED",
                    TraceUtil.getRequestId());
        }
    }

    /** Probe lỗi → OPEN lại, thời gian mở tính lại từ lúc này. */
    public void probeFailed(Throwable ex) {
        Snapshot current = snapshot.get();
        if (current.state() == State.HALF_OPEN
                && snapshot.compareAndSet(current, new Snapshot(State.OPEN, clock.getAsLong()))) {
            log.warn("[{}]>>> RedisCircuitBreaker.probeFailed(): probe lỗi — OPEN thêm {}ms: {}",
                    TraceUtil.getRequestId(), openDurationMs, ex.getMessage());
        }
    }

    /** Lỗi do Redis không khả dụng (khác lỗi lệnh phía server/serialize). */
    static boolean isRedisUnavailable(Throwable ex) {
        if (ex instanceof RedisConnectionFailureException
                || ex instanceof QueryTimeoutException
                || ex instanceof PoolException) {
            return true;
        }
        // Lettuce REJECT_COMMANDS ("Currently not connected") được dịch thành RedisSystemException
        Throwable lettuce = ex instanceof RedisSystemException ? ex.getCause() : ex;
        return lettuce instanceof RedisException
                && !(lettuce instanceof RedisCommandExecutionException)
                && !(lettuce instanceof RedisCommandInterruptedException);
    }
}
