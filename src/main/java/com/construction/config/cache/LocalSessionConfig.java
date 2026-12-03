package com.construction.config.cache;

import com.construction.config.PrefixedStringRedisSerializer;
import com.construction.config.properties.CacheProperties;
import com.construction.utils.ProfileUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableCaching
public class LocalSessionConfig implements CachingConfigurer {
    private final ProfileUtils profileUtils;
    private final CacheProperties cacheProperties;

    private GenericJacksonJsonRedisSerializer buildValueSerializer() {
        return GenericJacksonJsonRedisSerializer.builder()
                .enableUnsafeDefaultTyping()
                .build();
    }

    /**
     * RedisTemplate (dùng cho custom logic)
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        GenericJacksonJsonRedisSerializer valueSerializer = buildValueSerializer();

        RedisSerializer<String> keySerializer =
                new PrefixedStringRedisSerializer(profileUtils.getMainProfile());

        template.setKeySerializer(keySerializer);
        template.setValueSerializer(valueSerializer);
        template.setHashKeySerializer(keySerializer);
        template.setHashValueSerializer(valueSerializer);

        template.afterPropertiesSet();
        return template;
    }

    /**
     * CacheManager (dùng cho @Cacheable)
     */
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        Long defaultCacheTtl = cacheProperties.getTtl().getOrDefault("default", 15L);

        GenericJacksonJsonRedisSerializer serializer = buildValueSerializer();

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(defaultCacheTtl)).serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new PrefixedStringRedisSerializer(profileUtils.getMainProfile())))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(serializer));

        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();

        cacheProperties.getTtl().remove("default");
        cacheProperties.getTtl().forEach(
                (cacheName, ttl) -> {
                    if (ttl > 0) {
                        cacheConfigs.put(
                                cacheName, defaultConfig.entryTtl(Duration.ofMinutes(ttl))
                        );
                    } else {
                        cacheConfigs.put(
                                cacheName, defaultConfig.entryTtl(Duration.ofMinutes(defaultCacheTtl))
                        );
                    }
                }
        );

        RedisCacheWriter cacheWriter = RedisCacheWriter.nonLockingRedisCacheWriter(factory);
        RedisCacheWriter noExceptionWriter = new NoExceptionRedisCacheWriter(cacheWriter);

        return RedisCacheManager.builder(factory)
                .cacheWriter(noExceptionWriter)
                .transactionAware()
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }
}
