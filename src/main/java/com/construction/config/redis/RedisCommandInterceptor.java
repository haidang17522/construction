package com.construction.config.redis;

import lombok.RequiredArgsConstructor;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.aop.framework.ProxyFactory;

import java.lang.reflect.Method;
import java.util.Set;

/**
 * Ghi nhận kết quả từng lệnh trên RedisConnection (và các sub-command {@code xxxCommands()})
 * vào circuit breaker. Template/cache writer gọi {@code connection.stringCommands()...} trực tiếp
 * nên sub-command cũng phải được bọc.
 */
@RequiredArgsConstructor
class RedisCommandInterceptor implements MethodInterceptor {

    /** Nhận diện accessor sub-command: stringCommands(), hashCommands(), keyCommands()... */
    private static final String COMMANDS_SUFFIX = "Commands";

    /** Method không đi qua network — không được tính là "Redis alive" để khỏi reset bộ đếm lỗi sai. */
    private static final Set<String> LOCAL_METHODS = Set.of(
            "close", "isClosed", "getNativeConnection", "isQueueing", "isPipelined", "openPipeline",
            "isSubscribed", "getSubscription", "getSentinelConnection", "toString", "hashCode", "equals");

    private final RedisCircuitBreaker breaker;

    /** Bọc connection/sub-command bằng JDK proxy theo mọi interface của target. */
    static <T> T proxy(T target, RedisCircuitBreaker breaker) {
        ProxyFactory proxyFactory = new ProxyFactory(target);
        proxyFactory.addAdvice(new RedisCommandInterceptor(breaker));
        @SuppressWarnings("unchecked")
        T proxy = (T) proxyFactory.getProxy();
        return proxy;
    }

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        Method method = invocation.getMethod();
        Object result;
        try {
            result = invocation.proceed();
        } catch (Throwable ex) {
            // Breaker tự lọc: chỉ lỗi hạ tầng mới được đếm; exception gốc vẫn ném ra cho caller
            breaker.onFailure(ex);
            throw ex;
        }
        // Accessor sub-command: bọc tiếp, bản thân nó không phải 1 lệnh Redis
        if (isCommandsAccessor(method)) {
            return result == null ? null : proxy(result, breaker);
        }
        // Lệnh có I/O thành công → Redis còn sống, reset bộ đếm lỗi
        if (!LOCAL_METHODS.contains(method.getName())) {
            breaker.onSuccess();
        }
        return result;
    }

    /** Method không tham số, trả về interface tên *Commands (vd RedisStringCommands). */
    private static boolean isCommandsAccessor(Method method) {
        Class<?> returnType = method.getReturnType();
        return method.getParameterCount() == 0
                && returnType.isInterface()
                && returnType.getSimpleName().endsWith(COMMANDS_SUFFIX);
    }
}
