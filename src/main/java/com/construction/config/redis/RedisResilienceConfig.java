package com.construction.config.redis;

import io.lettuce.core.ClientOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopInfrastructureBean;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.data.redis.autoconfigure.LettuceClientOptionsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;

/** Config Circuit Breaker Redis (wrapper RedisConnectionFactory). */
@Configuration
@EnableConfigurationProperties(RedisCircuitBreakerProperties.class)
public class RedisResilienceConfig {

    private static final String PROPERTY_PREFIX = "app.redis.circuit-breaker";

    /** Một breaker dùng chung cả service: mọi kết nối Redis chia sẻ cùng trạng thái mạch. */
    @Bean
    public RedisCircuitBreaker redisCircuitBreaker(RedisCircuitBreakerProperties properties) {
        return new RedisCircuitBreaker(properties);
    }

    /**
     * static: BeanPostProcessor phải được tạo trước bean thường.
     */
    @Bean
    public static BeanPostProcessor redisConnectionFactoryCircuitBreakerPostProcessor(
            ObjectProvider<RedisCircuitBreakerProperties> properties,
            ObjectProvider<RedisCircuitBreaker> breaker) {
        return new RedisConnectionFactoryPostProcessor(properties, breaker);
    }

    /**
     * Mất kết nối → Lettuce từ chối lệnh ngay thay vì xếp hàng chờ command-timeout.
     */
    @Bean
    @ConditionalOnProperty(prefix = PROPERTY_PREFIX, name = "enabled", matchIfMissing = true)
    public LettuceClientOptionsBuilderCustomizer redisRejectCommandsWhenDisconnectedCustomizer() {
        return builder -> builder.disconnectedBehavior(ClientOptions.DisconnectedBehavior.REJECT_COMMANDS);
    }

    /** Bọc RedisConnectionFactory bằng proxy. */
    @Slf4j
    @RequiredArgsConstructor
    static class RedisConnectionFactoryPostProcessor implements BeanPostProcessor, AopInfrastructureBean {

        private final ObjectProvider<RedisCircuitBreakerProperties> properties;
        private final ObjectProvider<RedisCircuitBreaker> breaker;

        @Override
        public Object postProcessAfterInitialization(Object bean, String beanName) {
            // Chỉ bọc RedisConnectionFactory, và không bọc lại bean đã là proxy
            if (!(bean instanceof RedisConnectionFactory) || AopUtils.isAopProxy(bean)) {
                return bean;
            }
            RedisCircuitBreakerProperties props = properties.getIfAvailable();
            if (props == null || !props.isEnabled()) {
                return bean;
            }
            ProxyFactory proxyFactory = new ProxyFactory(bean);
            // CGLIB (proxy theo class): giữ kiểu LettuceConnectionFactory cho code kiểm tra instanceof
            proxyFactory.setProxyTargetClass(true);
            proxyFactory.addAdvice(new RedisConnectionFactoryInterceptor(breaker.getObject()));
            log.info(">>> RedisConnectionFactoryPostProcessor: bọc circuit breaker cho bean '{}' (threshold={}, open={})",
                    beanName, props.getFailureThreshold(), props.getOpenDuration());
            return proxyFactory.getProxy(bean.getClass().getClassLoader());
        }
    }
}
